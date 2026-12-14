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

import api.config.{AppConfig, ConfigFeatureSwitches}
import api.controllers.RequestContext.CorrelationIdKey
import api.controllers.ResultHeaders.withStandardApiHeaders
import api.models.auth.UserDetails
import api.models.errors.MtdError
import api.services.{EnrolmentsAuthService, MtdIdLookupService}
import api.utils.{IdGenerator, Logging}
import play.api.mvc.*
import uk.gov.hmrc.http.HeaderCarrier
import uk.gov.hmrc.play.bootstrap.backend.controller.BackendController

import scala.concurrent.{ExecutionContext, Future}

case class UserRequest[A](userDetails: UserDetails, request: Request[A]) extends WrappedRequest[A](request)

abstract class AuthorisedController(
    cc: ControllerComponents
)(implicit appConfig: AppConfig, ec: ExecutionContext)
    extends BackendController(cc)
    with Logging {

  val authService: EnrolmentsAuthService
  val lookupService: MtdIdLookupService
  val idGenerator: IdGenerator

  val endpointName: String

  lazy val supportingAgentsAccessControlEnabled: Boolean = ConfigFeatureSwitches().supportingAgentsAccessControlEnabled

  lazy private val endpointAllowsSupportingAgents: Boolean = {
    supportingAgentsAccessControlEnabled &&
    appConfig.endpointAllowsSupportingAgents(endpointName)
  }

  def authorisedAction(nino: String): ActionBuilder[UserRequest, AnyContent] = new ActionBuilder[UserRequest, AnyContent] {

    override def parser: BodyParser[AnyContent] = cc.parsers.defaultBodyParser

    override protected def executionContext: ExecutionContext = cc.executionContext

    def invokeBlockWithAuthCheck[A](
        mtdId: String,
        request: Request[A],
        block: UserRequest[A] => Future[Result]
    )(implicit headerCarrier: HeaderCarrier, correlationId: String): Future[Result] = {

      authService.authorised(mtdId, endpointAllowsSupportingAgents).flatMap[Result] {
        case Right(userDetails) =>
          block(UserRequest(userDetails, request))
        case Left(mtdError) =>
          errorResponse(mtdError)
      }
    }

    override def invokeBlock[A](request: Request[A], block: UserRequest[A] => Future[Result]): Future[Result] = {
      implicit val correlationId: String = RequestContext.correlationIdFrom(request, idGenerator)
      val requestWithCorrelationId       = request.addAttr(CorrelationIdKey, correlationId)

      // Temporary workaround: prevent incorrect Content-Type values from being propagated downstream for requests
      // without a body until auth-client is updated to override them with application/json via setHeader.
      val initialHc: HeaderCarrier = hc(request).withExtraHeaders("CorrelationId" -> correlationId)

      implicit val headerCarrier: HeaderCarrier =
        if (request.hasBody) {
          initialHc
        } else {
          initialHc.copy(
            otherHeaders = initialHc.otherHeaders.filterNot(_._1.equalsIgnoreCase("Content-Type"))
          )
        }

      lookupService.lookup(nino).flatMap[Result] {
        case Right(mtdId) =>
          invokeBlockWithAuthCheck(mtdId, requestWithCorrelationId, block)
        case Left(mtdError) =>
          errorResponse(mtdError)
      }
    }

    private def errorResponse(mtdError: MtdError)(implicit correlationId: String): Future[Result] = {
      logger.warn(
        s"[AuthorisedController][$endpointName] Authorisation or MTD ID lookup failed with status ${mtdError.httpStatus}, correlationId: $correlationId")
      Future.successful(Status(mtdError.httpStatus)(mtdError.asJson).withStandardApiHeaders(correlationId))
    }

  }

}
