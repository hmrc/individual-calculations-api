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

import api.models.domain.TaxYear
import api.models.errors.*
import api.services.{AuthStub, DownstreamStub, MtdIdLookupStub}
import api.support.IntegrationBaseSpec
import com.github.tomakehurst.wiremock.stubbing.StubMapping
import play.api.http.HeaderNames.ACCEPT
import play.api.http.Status.*
import play.api.libs.json.{JsValue, Json}
import play.api.libs.ws.{WSRequest, WSResponse}
import play.api.test.Helpers.AUTHORIZATION

abstract class RetrieveTaxLiabilitySummaryControllerISpecBase extends IntegrationBaseSpec {

  def exampleTaxYear: String
  def downstreamResponse: JsValue
  def mtdResponse: JsValue

  "Calling the 'Retrieve Tax Liability Summary' endpoint" should {
    "return a 200 status code" when {
      "a valid request is made" in new Test {
        override def setupStubs(): StubMapping = {
          MtdIdLookupStub.ninoFound(nino)
          AuthStub.authorised()

          DownstreamStub.onSuccess(DownstreamStub.GET, downstreamUri, OK, downstreamResponse)
        }

        val response: WSResponse = await(request().get())
        response.status shouldBe OK
        response.json shouldBe mtdResponse
        response.header("Content-Type") shouldBe Some("application/json")
        response.header("X-CorrelationId").nonEmpty shouldBe true
      }
    }

    "return error according to spec" when {
      "validation error" when {
        def validationErrorTest(requestNino: String,
                                requestTaxYear: String,
                                requestCalculationId: String,
                                expectedStatus: Int,
                                expectedBody: MtdError): Unit =
          s"validation fails with ${expectedBody.code} error" in new Test {
            override val nino: String          = requestNino
            override val taxYear: String       = requestTaxYear
            override val calculationId: String = requestCalculationId

            override def setupStubs(): StubMapping = {
              MtdIdLookupStub.ninoFound(nino)
              AuthStub.authorised()
            }

            val response: WSResponse = await(request().get())
            response.status shouldBe expectedStatus
            response.json shouldBe Json.toJson(expectedBody)
            response.header("Content-Type") shouldBe Some("application/json")
          }

        val validCalculationId = "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c"

        val input = List(
          ("AA1123A", exampleTaxYear, validCalculationId, BAD_REQUEST, NinoFormatError),
          ("AA123456A", "2026", validCalculationId, BAD_REQUEST, TaxYearFormatError),
          ("AA123456A", "2026-28", validCalculationId, BAD_REQUEST, RuleTaxYearRangeInvalidError),
          ("AA123456A", "2025-26", validCalculationId, BAD_REQUEST, RuleTaxYearNotSupportedError),
          ("AA123456A", exampleTaxYear, "not-a-calc-id", BAD_REQUEST, CalculationIdFormatError)
        )

        input.foreach(validationErrorTest.tupled)
      }

      "downstream service error" when {
        def serviceErrorTest(downstreamStatus: Int, downstreamCode: String, expectedStatus: Int, expectedBody: MtdError): Unit =
          s"downstream returns a code $downstreamCode error and status $downstreamStatus" in new Test {
            override def setupStubs(): StubMapping = {
              MtdIdLookupStub.ninoFound(nino)
              AuthStub.authorised()

              DownstreamStub.onError(DownstreamStub.GET, downstreamUri, downstreamStatus, errorBody(downstreamCode))
            }

            val response: WSResponse = await(request().get())
            response.status shouldBe expectedStatus
            response.json shouldBe Json.toJson(expectedBody)
            response.header("Content-Type") shouldBe Some("application/json")
          }

        val errors = List(
          (BAD_REQUEST, "INVALID_TAXABLE_ENTITY_ID", BAD_REQUEST, NinoFormatError),
          (BAD_REQUEST, "INVALID_TAX_YEAR", BAD_REQUEST, TaxYearFormatError),
          (BAD_REQUEST, "INVALID_CALCULATION_ID", BAD_REQUEST, CalculationIdFormatError),
          (BAD_REQUEST, "INVALID_CORRELATION_ID", INTERNAL_SERVER_ERROR, InternalError),
          (NOT_FOUND, "NOT_FOUND", NOT_FOUND, NotFoundError),
          (UNPROCESSABLE_ENTITY, "CALCULATION_TYPE_NOT_SUPPORTED", BAD_REQUEST, RuleCalculationTypeNotSupportedError),
          (UNPROCESSABLE_ENTITY, "UNSUPPORTED_DATA", BAD_REQUEST, RuleTaxYearNotSupportedError.dateRangeMsg),
          (UNPROCESSABLE_ENTITY, "TAX_YEAR_NOT_SUPPORTED", BAD_REQUEST, RuleTaxYearNotSupportedError)
        )

        errors.foreach(serviceErrorTest.tupled)
      }
    }
  }

  private trait Test {
    val nino: String          = "AA123456A"
    val taxYear: String       = exampleTaxYear
    val calculationId: String = "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c"

    def downstreamUri: String =
      s"/itsa/income-tax/v1/${TaxYear.fromMtd(taxYear).asTysDownstream}/tax-liability-summary/$nino/$calculationId"

    def setupStubs(): StubMapping

    def request(): WSRequest = {
      AuthStub.resetAll()
      setupStubs()

      buildRequest(s"/$nino/self-assessment/$taxYear/$calculationId/tax-liability-summary")
        .withHttpHeaders(
          (ACCEPT, "application/vnd.hmrc.9.0+json"),
          (AUTHORIZATION, "******")
        )
    }

    def errorBody(code: String): String =
      s"""
         |{
         |  "origin": "HIP",
         |  "response": {
         |    "failures": [
         |      {
         |        "type": "$code",
         |        "reason": "downstream message"
         |      }
         |    ]
         |  }
         |}
       """.stripMargin

  }

}
