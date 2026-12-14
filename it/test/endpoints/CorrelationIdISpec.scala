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

import api.controllers.RequestContext
import api.models.domain.TaxYear
import api.services.{AuditStub, AuthStub, DownstreamStub, MtdIdLookupStub, ServiceOutcome}
import api.support.IntegrationBaseSpec
import com.github.tomakehurst.wiremock.client.WireMock.{equalTo, getRequestedFor, urlPathEqualTo, verify}
import org.scalatest.Assertion
import play.api.inject.bind
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.http.HeaderNames.{ACCEPT, AUTHORIZATION, CONTENT_TYPE}
import play.api.http.Status.*
import play.api.libs.ws.DefaultBodyWritables.writeableOf_String
import play.api.libs.ws.WSResponse
import play.api.{Application, Environment, Mode}
import v9.retrieveCalculation.{RetrieveCalculationConnector, RetrieveCalculationService}
import v9.retrieveCalculation.def5.model.Def5_CalculationFixture
import v9.retrieveCalculation.models.request.RetrieveCalculationRequestData
import v9.retrieveCalculation.models.response.RetrieveCalculationResponse

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class FailingRetrieveCalculationService @Inject() (connector: RetrieveCalculationConnector) extends RetrieveCalculationService(connector) {

  override def retrieveCalculation(request: RetrieveCalculationRequestData)(implicit
      ctx: RequestContext,
      ec: ExecutionContext): Future[ServiceOutcome[RetrieveCalculationResponse]] =
    super.retrieveCalculation(request).flatMap(_ => Future.failed(new RuntimeException("failure after downstream call")))

}

class CorrelationIdISpec extends IntegrationBaseSpec with Def5_CalculationFixture {

  override implicit lazy val app: Application = new GuiceApplicationBuilder()
    .in(Environment.simple(mode = Mode.Dev))
    .configure(servicesConfig ++ Map("api.8.0.endpoints.enabled" -> false))
    .overrides(bind[RetrieveCalculationService].to[FailingRetrieveCalculationService])
    .build()

  private val nino          = "ZG903729C"
  private val taxYear       = "2027-28"
  private val calculationId = "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c"
  private val uri           = s"/$nino/self-assessment/$taxYear/$calculationId"
  private val version       = "application/vnd.hmrc.9.0+json"

  private def checkHeaders(response: WSResponse): Assertion = {
    val correlationId = response.header("X-CorrelationId").getOrElse(fail("Missing X-CorrelationId"))
    correlationId should not be empty
    response.header("X-Content-Type-Options") shouldBe Some("nosniff")
  }

  "API errors" should {
    "include standard headers for missing and invalid Accept headers" in {
      val requests = Seq(
        buildRequest(uri),
        buildRequest(uri).withHttpHeaders(ACCEPT -> "application/json")
      )
      for (request <- requests) {
        val response = await(request.get())
        response.status shouldBe NOT_ACCEPTABLE
        checkHeaders(response)
      }
    }

    "include standard headers for unsupported and disabled versions" in {
      for (accept <- Seq("application/vnd.hmrc.0.0+json", "application/vnd.hmrc.8.0+json")) {
        val response = await(buildRequest(uri).withHttpHeaders(ACCEPT -> accept).get())
        response.status shouldBe NOT_FOUND
        checkHeaders(response)
      }
    }

    "include standard headers for an invalid route" in {
      AuditStub.audit()
      val response = await(buildRequest("/no/such/route/exists/at/all").withHttpHeaders(ACCEPT -> version).get())
      response.status shouldBe NOT_FOUND
      checkHeaders(response)
    }

    "include standard headers for malformed JSON" in {
      AuditStub.audit()
      val response = await(
        buildRequest(s"/$nino/provisional-figures/$taxYear")
          .withHttpHeaders(ACCEPT -> version, CONTENT_TYPE -> "application/json")
          .put("{"))
      response.status shouldBe BAD_REQUEST
      checkHeaders(response)
    }

    "preserve the downstream correlation ID when an exception escapes the service" in {
      val backendUrl = s"/itsa/income-tax/v1/${TaxYear.fromMtd(taxYear).asTysDownstream}/view/calculations/liability/$nino/$calculationId"
      AuditStub.audit()
      MtdIdLookupStub.ninoFound(nino)
      AuthStub.authorised()
      DownstreamStub.onSuccess(DownstreamStub.GET, backendUrl, Map.empty, OK, calculationDownstreamJson)

      val response = await(buildRequest(uri).withHttpHeaders(ACCEPT -> version, AUTHORIZATION -> "******").get())
      response.status shouldBe INTERNAL_SERVER_ERROR
      checkHeaders(response)
      val correlationId = response.header("X-CorrelationId").getOrElse(fail("Missing X-CorrelationId"))
      verify(getRequestedFor(urlPathEqualTo(backendUrl)).withHeader("CorrelationId", equalTo(correlationId)))
    }
  }

}
