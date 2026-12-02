/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package v8.retrieveCalculation

import api.models.domain.{CalculationId, Nino, TaxYear}
import api.models.errors.*
import api.models.outcomes.ResponseWrapper
import api.services.ServiceSpec
import v8.retrieveCalculation.def1.model.Def1_CalculationFixture
import v8.retrieveCalculation.def2.model.Def2_CalculationFixture
import v8.retrieveCalculation.def3.model.Def3_CalculationFixture
import v8.retrieveCalculation.def4.model.Def4_CalculationFixture
import v8.retrieveCalculation.models.request.*
import v8.retrieveCalculation.models.response.*

import scala.concurrent.Future

class RetrieveCalculationServiceSpec extends ServiceSpec with Def1_CalculationFixture {

  private val nino: Nino                   = Nino("ZG903729C")
  private val calculationId: CalculationId = CalculationId("someCalcId")

  private val def1Request: RetrieveCalculationRequestData =
    Def1_RetrieveCalculationRequestData(nino, TaxYear.fromMtd("2019-20"), calculationId)

  private val def2Request: RetrieveCalculationRequestData =
    Def2_RetrieveCalculationRequestData(nino, TaxYear.fromMtd("2024-25"), calculationId)

  private val def3Request: RetrieveCalculationRequestData =
    Def3_RetrieveCalculationRequestData(nino, TaxYear.fromMtd("2025-26"), calculationId)

  private val def4Request: RetrieveCalculationRequestData =
    Def4_RetrieveCalculationRequestData(nino, TaxYear.fromMtd("2026-27"), calculationId)

  private val def1ValidResponse: Def1_RetrieveCalculationResponse = minimalCalculationResponse

  private val def2ValidResponse: Def2_RetrieveCalculationResponse =
    new Def2_CalculationFixture {}.calculationDownstreamJson.as[Def2_RetrieveCalculationResponse]

  private val def3ValidResponse: Def3_RetrieveCalculationResponse =
    new Def3_CalculationFixture {}.calculationDownstreamJson.as[Def3_RetrieveCalculationResponse]

  private val def4ValidResponse: Def4_RetrieveCalculationResponse =
    new Def4_CalculationFixture {}.calculationDownstreamJson.as[Def4_RetrieveCalculationResponse]

  private val def3UnsupportedReasonResponse: Def3_RetrieveCalculationResponse =
    def3ValidResponse.copy(metadata = def3ValidResponse.metadata.copy(calculationReason = None))

  private val def4UnsupportedReasonResponse: Def4_RetrieveCalculationResponse =
    def4ValidResponse.copy(metadata = def4ValidResponse.metadata.copy(calculationReason = None))

  private val validCases: Seq[(String, RetrieveCalculationRequestData, RetrieveCalculationResponse)] = Seq(
    ("Def1", def1Request, def1ValidResponse),
    ("Def2", def2Request, def2ValidResponse),
    ("Def3", def3Request, def3ValidResponse),
    ("Def4", def4Request, def4ValidResponse)
  )

  private val unsupportedCalculationReasonCases: Seq[(String, RetrieveCalculationRequestData, RetrieveCalculationResponse)] = Seq(
    ("Def3", def3Request, def3UnsupportedReasonResponse),
    ("Def4", def4Request, def4UnsupportedReasonResponse)
  )

  private trait Test extends MockRetrieveCalculationConnector {
    val service: RetrieveCalculationService = new RetrieveCalculationService(mockConnector)
  }

  "RetrieveCalculationService" when {
    "retrieveCalculation" should {
      "return a valid response" when {
        validCases.foreach { (schemaName, request, validResponse) =>
          s"the $schemaName schema is used" in new Test {
            MockRetrieveCalculationConnector
              .retrieveCalculation(request)
              .returns(Future.successful(Right(ResponseWrapper(correlationId, validResponse))))

            await(service.retrieveCalculation(request)).shouldBe(Right(ResponseWrapper(correlationId, validResponse)))
          }
        }
      }

      "return error response" when {
        unsupportedCalculationReasonCases.foreach { (schemaName, request, unsupportedResponse) =>
          s"the $schemaName schema is used and an unsupported calculationReason is returned" in new Test {
            MockRetrieveCalculationConnector
              .retrieveCalculation(request)
              .returns(Future.successful(Right(ResponseWrapper(correlationId, unsupportedResponse))))

            await(service.retrieveCalculation(request)).shouldBe(
              Left(ErrorWrapper(correlationId, InternalError.forUnsupportedCalculationReason))
            )
          }
        }

        def serviceError(downstreamErrorCode: String, error: MtdError): Unit =
          s"a $downstreamErrorCode error is returned from the service" in new Test {
            MockRetrieveCalculationConnector
              .retrieveCalculation(def4Request)
              .returns(Future.successful(Left(ResponseWrapper(correlationId, DownstreamErrors.single(DownstreamErrorCode(downstreamErrorCode))))))

            await(service.retrieveCalculation(def4Request)).shouldBe(Left(ErrorWrapper(correlationId, error)))
          }

        val errors: Seq[(String, MtdError)] = Seq(
          ("INVALID_TAXABLE_ENTITY_ID", NinoFormatError),
          ("INVALID_CALCULATION_ID", CalculationIdFormatError),
          ("INVALID_CORRELATIONID", InternalError),
          ("INVALID_CONSUMERID", InternalError),
          ("NO_DATA_FOUND", NotFoundError),
          ("SERVER_ERROR", InternalError),
          ("SERVICE_UNAVAILABLE", InternalError),
          ("UNMATCHED_STUB_ERROR", RuleIncorrectGovTestScenarioError)
        )

        val extraTysErrors: Seq[(String, MtdError)] = Seq(
          ("INVALID_TAX_YEAR", TaxYearFormatError),
          ("INVALID_CORRELATION_ID", InternalError),
          ("INVALID_CONSUMER_ID", InternalError),
          ("NOT_FOUND", NotFoundError),
          ("TAX_YEAR_NOT_SUPPORTED", RuleTaxYearNotSupportedError)
        )

        (errors ++ extraTysErrors).foreach(serviceError.tupled)
      }
    }
  }

}
