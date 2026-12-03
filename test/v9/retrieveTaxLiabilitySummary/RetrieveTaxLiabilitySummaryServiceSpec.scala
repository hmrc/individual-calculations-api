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

package v9.retrieveTaxLiabilitySummary

import api.models.domain.{CalculationId, Nino, TaxYear}
import api.models.errors.*
import api.models.outcomes.ResponseWrapper
import api.services.ServiceSpec
import v9.retrieveTaxLiabilitySummary.def1.Def1_RetrieveTaxLiabilitySummaryFixtures.def1Model
import v9.retrieveTaxLiabilitySummary.model.request.RetrieveTaxLiabilitySummaryRequestData
import v9.retrieveTaxLiabilitySummary.model.response.Def1_RetrieveTaxLiabilitySummaryResponse
import v9.retrieveTaxLiabilitySummary.schema.RetrieveTaxLiabilitySummarySchema

import scala.concurrent.Future

class RetrieveTaxLiabilitySummaryServiceSpec extends ServiceSpec {

  private val request: RetrieveTaxLiabilitySummaryRequestData =
    RetrieveTaxLiabilitySummaryRequestData(
      Nino("AA123456A"),
      TaxYear.fromMtd("2026-27"),
      CalculationId("f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c"),
      RetrieveTaxLiabilitySummarySchema.Def1
    )

  "RetrieveTaxLiabilitySummaryService" should {
    "return a success response" when {
      "the connector call is successful" in new Test {
        val outcome: Right[Nothing, ResponseWrapper[Def1_RetrieveTaxLiabilitySummaryResponse]] =
          Right(ResponseWrapper(correlationId, def1Model))

        MockRetrieveTaxLiabilitySummaryConnector.retrieveTaxLiabilitySummary(request).returns(Future.successful(outcome))

        await(service.retrieveTaxLiabilitySummary(request)) shouldBe outcome
      }
    }

    "map errors according to spec" when {
      def serviceError(downstreamErrorCode: String, error: MtdError): Unit =
        s"a $downstreamErrorCode error is returned from the service" in new Test {
          MockRetrieveTaxLiabilitySummaryConnector
            .retrieveTaxLiabilitySummary(request)
            .returns(Future.successful(Left(ResponseWrapper(correlationId, DownstreamErrors.single(DownstreamErrorCode(downstreamErrorCode))))))

          await(service.retrieveTaxLiabilitySummary(request)) shouldBe Left(ErrorWrapper(correlationId, error))
        }

      val errors = List(
        "INVALID_TAXABLE_ENTITY_ID"      -> NinoFormatError,
        "INVALID_TAX_YEAR"               -> TaxYearFormatError,
        "INVALID_CALCULATION_ID"         -> CalculationIdFormatError,
        "INVALID_CORRELATION_ID"         -> InternalError,
        "NOT_FOUND"                      -> NotFoundError,
        "CALCULATION_TYPE_NOT_SUPPORTED" -> RuleCalculationTypeNotSupportedError,
        "UNSUPPORTED_DATA"               -> RuleTaxYearNotSupportedError.dateRangeMsg,
        "TAX_YEAR_NOT_SUPPORTED"         -> RuleTaxYearNotSupportedError,
        "UNMATCHED_STUB_ERROR"           -> RuleIncorrectGovTestScenarioError
      )

      errors.foreach(serviceError.tupled(_))
    }
  }

  private trait Test extends MockRetrieveTaxLiabilitySummaryConnector {
    val service: RetrieveTaxLiabilitySummaryService = new RetrieveTaxLiabilitySummaryService(mockConnector)
  }

}
