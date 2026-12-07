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

import api.controllers.{ControllerBaseSpec, ControllerTestRunner}
import api.models.domain.{CalculationId, TaxYear}
import api.models.errors.*
import api.models.outcomes.ResponseWrapper
import play.api.Configuration
import play.api.mvc.Result
import v9.retrieveTaxLiabilitySummary.def2.Def2_RetrieveTaxLiabilitySummaryFixtures.{def2Model, def2MtdJson}
import v9.retrieveTaxLiabilitySummary.model.request.RetrieveTaxLiabilitySummaryRequestData
import v9.retrieveTaxLiabilitySummary.schema.RetrieveTaxLiabilitySummarySchema

import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.Future

class RetrieveTaxLiabilitySummaryControllerSpec
    extends ControllerBaseSpec
    with ControllerTestRunner
    with MockRetrieveTaxLiabilitySummaryService
    with MockRetrieveTaxLiabilitySummaryValidatorFactory {

  private val taxYear       = "2027-28"
  private val calculationId = "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c"

  private val requestData: RetrieveTaxLiabilitySummaryRequestData =
    RetrieveTaxLiabilitySummaryRequestData(parsedNino, TaxYear.fromMtd(taxYear), CalculationId(calculationId), RetrieveTaxLiabilitySummarySchema.Def2)

  "RetrieveTaxLiabilitySummaryController" should {
    "return OK status" when {
      "the request received is valid" in new Test {
        willUseValidator(returningSuccess(requestData))

        MockRetrieveTaxLiabilitySummaryService
          .retrieveTaxLiabilitySummary(requestData)
          .returns(Future.successful(Right(ResponseWrapper(correlationId, def2Model))))

        runOkTest(expectedStatus = OK, maybeExpectedResponseBody = Some(def2MtdJson))
      }
    }

    "return the error as per spec" when {
      "the parser validation fails" in new Test {
        willUseValidator(returning(NinoFormatError))

        runErrorTest(NinoFormatError)
      }

      "the service returns an error" in new Test {
        willUseValidator(returningSuccess(requestData))

        MockRetrieveTaxLiabilitySummaryService
          .retrieveTaxLiabilitySummary(requestData)
          .returns(Future.successful(Left(ErrorWrapper(correlationId, NotFoundError))))

        runErrorTest(NotFoundError)
      }
    }
  }

  private trait Test extends ControllerTest {

    val controller: RetrieveTaxLiabilitySummaryController = new RetrieveTaxLiabilitySummaryController(
      authService = mockEnrolmentsAuthService,
      lookupService = mockMtdIdLookupService,
      service = mockRetrieveTaxLiabilitySummaryService,
      validatorFactory = mockRetrieveTaxLiabilitySummaryValidatorFactory,
      cc = cc,
      idGenerator = mockIdGenerator
    )

    MockedAppConfig.featureSwitchConfig.anyNumberOfTimes() returns Configuration(
      "supporting-agents-access-control.enabled" -> true
    )

    MockedAppConfig.endpointAllowsSupportingAgents(controller.endpointName).anyNumberOfTimes() returns false

    protected def callController(): Future[Result] = controller.retrieveTaxLiabilitySummary(validNino, taxYear, calculationId)(fakeRequest)

  }

}
