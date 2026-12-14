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

package api.controllers

import api.config.MockAppConfig
import api.models.auth.UserDetails
import api.models.errors.*
import api.services.{EnrolmentsAuthService, MockEnrolmentsAuthService, MockMtdIdLookupService, MtdIdLookupService}
import api.utils.IdGenerator
import play.api.Configuration
import play.api.libs.json.{JsObject, Json}
import play.api.mvc.{Action, AnyContent, AnyContentAsJson, Result}
import play.api.test.FakeRequest
import uk.gov.hmrc.auth.core.Enrolment
import uk.gov.hmrc.auth.core.authorise.Predicate
import uk.gov.hmrc.http.HeaderCarrier

import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.{Future, Promise}

class AuthorisedControllerSpec extends ControllerBaseSpec with MockAppConfig {

  private val nino          = "AA123456A"
  private val mtdId         = "X123567890"
  private val correlationId = "request-correlation-id"

  private def checkHeaders(result: Future[Result]): Unit = {
    header("X-CorrelationId", result) shouldBe Some(correlationId)
    header("X-Content-Type-Options", result) shouldBe Some("nosniff")
  }

  "Calling an action" when {

    "a correlation ID is already attached" should {
      "preserve it in lookup errors" in new Test {
        MockedMtdIdLookupService.lookup(nino) returns Future.successful(Left(NinoFormatError))
        val request = fakeGetRequest.addAttr(RequestContext.CorrelationIdKey, "existing-id")
        val result  = controller.action(nino)(request)
        header("X-CorrelationId", result) shouldBe Some("existing-id")
      }

      "pass it to the authorised action" in new Test {
        MockedMtdIdLookupService.lookup(nino) returns Future.successful(Right(mtdId))
        MockedEnrolmentsAuthService.authoriseUser()
        val request = fakeGetRequest.addAttr(RequestContext.CorrelationIdKey, "existing-id")
        val result  = controller.correlationIdAction(nino)(request)
        header("X-CorrelationId", result) shouldBe Some("existing-id")
      }
    }

    "no correlation ID is attached" should {
      "attach a generated ID to the authorised action" in new Test {
        MockedMtdIdLookupService.lookup(nino) returns Future.successful(Right(mtdId))
        MockedEnrolmentsAuthService.authoriseUser()
        val result = controller.correlationIdAction(nino)(fakeGetRequest)
        header("X-CorrelationId", result) shouldBe Some(correlationId)
      }
    }

    "the user is authorised" should {
      "return a 200" in new Test {
        MockedMtdIdLookupService
          .lookup(nino)
          .returns(Future.successful(Right(mtdId)))

        MockedEnrolmentsAuthService.authoriseUser()

        val result: Future[Result] = controller.action(nino)(fakeGetRequest)
        status(result) shouldBe OK
      }
    }

    "the Primary Agent is authorised and supporting agents aren't allowed for this endpoint" should {
      "return a 200" in new Test {
        override def endpointAllowsSupportingAgents: Boolean = false

        MockedMtdIdLookupService.lookup(nino) returns Future.successful(Right(mtdId))

        MockedEnrolmentsAuthService
          .authoriseAgent(mtdId)
          .returns(Future.successful(Right(UserDetails(mtdId, "Agent", Some("arn")))))

        val result: Future[Result] = controller.action(nino)(fakeGetRequest)
        status(result) shouldBe OK
      }
    }

    "the supporting agent is authorised" should {
      "return a 200" in new Test {
        MockedMtdIdLookupService.lookup(nino) returns Future.successful(Right(mtdId))

        MockedEnrolmentsAuthService
          .authoriseAgent(mtdId, supportingAgentAccessAllowed = true)
          .returns(Future.successful(Right(UserDetails(mtdId, "Agent", Some("arn")))))

        val result: Future[Result] = controller.action(nino)(fakeGetRequest)
        status(result) shouldBe OK
      }
    }

    "the supporting agent is not authorised" should {
      "return a 403" in new Test {
        MockedMtdIdLookupService.lookup(nino) returns Future.successful(Right(mtdId))

        MockedEnrolmentsAuthService
          .authoriseAgent(mtdId, supportingAgentAccessAllowed = true)
          .returns(Future.successful(Left(ClientOrAgentNotAuthorisedError)))

        val result: Future[Result] = controller.action(nino)(fakeGetRequest)
        status(result) shouldBe FORBIDDEN
        checkHeaders(result)
      }
    }

    "the EnrolmentsAuthService returns an error" should {
      "return that error with its status code" in new Test {
        MockedMtdIdLookupService.lookup(nino) returns Future.successful(Right(mtdId))

        MockedEnrolmentsAuthService
          .authoriseAgent(mtdId, supportingAgentAccessAllowed = true)
          .returns(Future.successful(Left(BadRequestError)))

        val result: Future[Result] = controller.action(nino)(fakeGetRequest)
        status(result) shouldBe BadRequestError.httpStatus
        contentAsJson(result) shouldBe BadRequestError.asJson
        checkHeaders(result)
      }
    }

    "the MtdIdLookupService returns an error" should {
      "return that error with its status code" in new Test {
        MockedMtdIdLookupService.lookup(nino) returns Future.successful(Left(BadRequestError))

        val result: Future[Result] = controller.action(nino)(fakeGetRequest)
        status(result) shouldBe BadRequestError.httpStatus
        contentAsJson(result) shouldBe BadRequestError.asJson
        checkHeaders(result)
      }
    }

    "the nino is invalid" should {
      "return a 400" in new Test {
        MockedMtdIdLookupService
          .lookup(nino)
          .returns(Future.successful(Left(NinoFormatError)))

        val result: Future[Result] = controller.action(nino)(fakeGetRequest)
        status(result) shouldBe BAD_REQUEST
        checkHeaders(result)
      }
    }

    "the nino is valid but invalid bearer token" should {
      "return a 401" in new Test {
        MockedMtdIdLookupService
          .lookup(nino)
          .returns(Future.successful(Left(InvalidBearerTokenError)))

        val result: Future[Result] = controller.action(nino)(fakeGetRequest)
        status(result) shouldBe UNAUTHORIZED
        checkHeaders(result)
      }
    }

  }

  "authorisation checks fail when retrieving the MTD ID" should {
    "return a 403" in new Test {
      MockedMtdIdLookupService
        .lookup(nino)
        .returns(Future.successful(Left(ClientOrAgentNotAuthorisedError)))

      val result: Future[Result] = controller.action(nino)(fakeGetRequest)
      status(result) shouldBe FORBIDDEN
      checkHeaders(result)
    }
  }

  "an error occurs retrieving the MTD ID" should {
    "return a 500" in new Test {
      MockedMtdIdLookupService
        .lookup(nino)
        .returns(Future.successful(Left(InternalError)))

      val result: Future[Result] = controller.action(nino)(fakeGetRequest)
      status(result) shouldBe INTERNAL_SERVER_ERROR
      checkHeaders(result)
    }
  }

  "constructing the HeaderCarrier" should {
    "remove Content-Type header when request has no body" in new Test {
      val capturedHeaders: Promise[HeaderCarrier] = Promise[HeaderCarrier]()

      MockedMtdIdLookupService
        .lookup(nino)
        .onCall { case (_, hc: HeaderCarrier, _) =>
          capturedHeaders.success(hc)
          Future.successful(Right(mtdId))
        }

      MockedEnrolmentsAuthService.authoriseUser()

      val fakeRequestWithoutBody: FakeRequest[AnyContent] =
        fakeGetRequest
          .withMethod("POST")
          .withHeaders("Content-Type" -> "application/x-www-form-urlencoded")

      val result: Future[Result] = controller.action(nino)(fakeRequestWithoutBody)
      status(result) shouldBe OK

      val capturedHc: HeaderCarrier = await(capturedHeaders.future)

      capturedHc.otherHeaders.map(_._1.toLowerCase) should not contain "content-type"
      capturedHc.otherHeaders.find(_._1.equalsIgnoreCase("Content-Type")).map(_._2) shouldBe None
      capturedHc.extraHeaders should contain("CorrelationId" -> correlationId)
    }

    "keep Content-Type header when request has a body" in new Test {
      val capturedHeaders: Promise[HeaderCarrier] = Promise[HeaderCarrier]()

      MockedMtdIdLookupService
        .lookup(nino)
        .onCall { case (_, hc: HeaderCarrier, _) =>
          capturedHeaders.success(hc)
          Future.successful(Right(mtdId))
        }

      MockedEnrolmentsAuthService.authoriseUser()

      val fakeRequestWithBody: FakeRequest[AnyContentAsJson] =
        fakeGetRequest
          .withMethod("POST")
          .withHeaders("Content-Type" -> "application/json")
          .withJsonBody(Json.obj("key" -> "value"))

      val result: Future[Result] = controller.action(nino)(fakeRequestWithBody)
      status(result) shouldBe OK

      val capturedHc: HeaderCarrier = await(capturedHeaders.future)

      capturedHc.otherHeaders.map(_._1.toLowerCase) should contain("content-type")
      capturedHc.otherHeaders.find(_._1.equalsIgnoreCase("Content-Type")).map(_._2) shouldBe Some("application/json")
    }
  }

  trait Test extends MockEnrolmentsAuthService with MockMtdIdLookupService {
    val hc: HeaderCarrier = HeaderCarrier()

    class TestController extends AuthorisedController(cc) {
      val endpointName = "test-endpoint"

      override val idGenerator: IdGenerator = new IdGenerator {
        override def generateCorrelationId: String = correlationId
      }

      override val authService: EnrolmentsAuthService = mockEnrolmentsAuthService
      override val lookupService: MtdIdLookupService  = mockMtdIdLookupService

      def action(nino: String): Action[AnyContent] = authorisedAction(nino).async {
        Future.successful(Ok(JsObject.empty))
      }

      def correlationIdAction(nino: String): Action[AnyContent] = authorisedAction(nino).async { request =>
        Future.successful(Ok.withHeaders("X-CorrelationId" -> request.attrs(RequestContext.CorrelationIdKey)))
      }

    }

    lazy val controller = new TestController()

    protected def supportingAgentsfeatureEnabled: Boolean = true

    protected def endpointAllowsSupportingAgents: Boolean = true

    MockedAppConfig.featureSwitchConfig.anyNumberOfTimes() returns Configuration(
      "supporting-agents-access-control.enabled" -> supportingAgentsfeatureEnabled
    )

    MockedAppConfig
      .endpointAllowsSupportingAgents(controller.endpointName)
      .anyNumberOfTimes() returns endpointAllowsSupportingAgents

    protected final val primaryAgentPredicate: Predicate = Enrolment("HMRC-MTD-IT")
      .withIdentifier("MTDITID", mtdId)
      .withDelegatedAuthRule("mtd-it-auth")

    protected final val supportingAgentPredicate: Predicate = Enrolment("HMRC-MTD-IT-SUPP")
      .withIdentifier("MTDITID", mtdId)
      .withDelegatedAuthRule("mtd-it-auth-supp")

  }

}
