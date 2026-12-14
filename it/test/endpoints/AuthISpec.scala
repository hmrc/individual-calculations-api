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

package endpoints

import api.models.domain.TaxYear
import api.services.{AuditStub, AuthStub, DownstreamStub, MtdIdLookupStub}
import api.support.IntegrationBaseSpec
import com.github.tomakehurst.wiremock.stubbing.StubMapping
import com.github.tomakehurst.wiremock.client.WireMock.{equalTo, getRequestedFor, postRequestedFor, urlPathEqualTo, verify}
import org.scalatest.Assertion
import play.api.http.HeaderNames.ACCEPT
import play.api.http.Status
import play.api.http.Status.*
import play.api.libs.ws.{WSRequest, WSResponse}
import play.api.test.Helpers.AUTHORIZATION
import v9.retrieveCalculation.def5.model.Def5_CalculationFixture

class AuthISpec extends IntegrationBaseSpec with Def5_CalculationFixture {

  private def checkHeaders(response: WSResponse): Assertion = {
    val correlationId = response.header("X-CorrelationId").getOrElse(fail("Missing X-CorrelationId"))
    correlationId should not be empty
    response.header("X-Content-Type-Options") shouldBe Some("nosniff")
  }

  private trait Test {
    val nino: String  = "ZG903729C"
    val calculationId = "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c"

    def taxYear            = "2027-28"
    def downstreamTaxYear  = TaxYear.fromMtd(taxYear).asTysDownstream
    def uri: String        = s"/$nino/self-assessment/$taxYear/$calculationId"
    def backendUrl: String = s"/itsa/income-tax/v1/$downstreamTaxYear/view/calculations/liability/$nino/$calculationId"

    def setupStubs(): StubMapping

    def request(): WSRequest = {
      setupStubs()
      buildRequest(uri)
        .withHttpHeaders(
          (ACCEPT, "application/vnd.hmrc.9.0+json"),
          (AUTHORIZATION, "Bearer 123")
        )
    }

  }

  "Calling the sample endpoint" when {

    "the NINO cannot be converted to a MTD ID" should {

      "return 400 for an invalid NINO with standard headers" in new Test {
        override val nino: String              = "invalid"
        override def setupStubs(): StubMapping = AuditStub.audit()

        val response = await(request().get())
        response.status shouldBe BAD_REQUEST
        checkHeaders(response)
      }

      "return 401 for an invalid bearer token with standard headers" in new Test {
        override def setupStubs(): StubMapping = {
          AuditStub.audit()
          MtdIdLookupStub.error(nino, UNAUTHORIZED)
        }

        val response = await(request().get())
        response.status shouldBe UNAUTHORIZED
        checkHeaders(response)
      }

      "return 500" in new Test {
        override val nino: String = "ZG903729C"

        override def setupStubs(): StubMapping = {
          AuditStub.audit()
          MtdIdLookupStub.error(nino, 500)
        }

        val response: WSResponse = await(request().get())
        response.status shouldBe Status.INTERNAL_SERVER_ERROR
        checkHeaders(response)
        val correlationId = response.header("X-CorrelationId").getOrElse(fail("Missing X-CorrelationId"))
        verify(getRequestedFor(urlPathEqualTo(s"/mtd-identifier-lookup/nino/$nino")).withHeader("CorrelationId", equalTo(correlationId)))
      }
    }

    "an MTD ID is successfully retrieved from the NINO and the user is authorised" should {

      "return 200" in new Test {
        override def setupStubs(): StubMapping = {
          AuditStub.audit()
          AuthStub.authorised()
          MtdIdLookupStub.ninoFound(nino)
          DownstreamStub.onSuccess(DownstreamStub.GET, backendUrl, Map(), OK, calculationDownstreamJson)
        }

        val response: WSResponse = await(request().get())
        response.status shouldBe Status.OK
        checkHeaders(response)
        val correlationId = response.header("X-CorrelationId").getOrElse(fail("Missing X-CorrelationId"))
        verify(getRequestedFor(urlPathEqualTo(backendUrl)).withHeader("CorrelationId", equalTo(correlationId)))
        verify(getRequestedFor(urlPathEqualTo(s"/mtd-identifier-lookup/nino/$nino")).withHeader("CorrelationId", equalTo(correlationId)))
        verify(postRequestedFor(urlPathEqualTo("/auth/authorise")).withHeader("CorrelationId", equalTo(correlationId)))
      }
    }

    "an MTD ID is successfully retrieved from the NINO and the user is NOT logged in" should {

      "return 403" in new Test {
        override val nino: String = "ZG903729C"

        override def setupStubs(): StubMapping = {
          AuditStub.audit()
          MtdIdLookupStub.ninoFound(nino)
          AuthStub.unauthorisedNotLoggedIn()
        }

        val response: WSResponse = await(request().get())
        response.status shouldBe Status.FORBIDDEN
        checkHeaders(response)
      }
    }

    "an MTD ID is successfully retrieved from the NINO and the user is NOT authorised" should {

      "return 403" in new Test {
        override val nino: String = "ZG903729C"

        override def setupStubs(): StubMapping = {
          AuditStub.audit()
          MtdIdLookupStub.ninoFound(nino)
          AuthStub.unauthorisedOther()
        }

        val response: WSResponse = await(request().get())
        response.status shouldBe Status.FORBIDDEN
        checkHeaders(response)
      }
    }

  }

}
