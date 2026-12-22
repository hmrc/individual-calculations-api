/*
 * Copyright 2023 HM Revenue & Customs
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

package api.utils

import api.controllers.RequestContext
import api.controllers.ResultHeaders.withStandardApiHeaders
import api.models.errors.*
import api.routing.Versions
import play.api.*
import play.api.http.Status.*
import play.api.mvc.*
import play.api.mvc.Results.*
import uk.gov.hmrc.auth.core.AuthorisationException
import uk.gov.hmrc.http.*
import uk.gov.hmrc.play.audit.http.connector.AuditConnector
import uk.gov.hmrc.play.bootstrap.backend.http.JsonErrorHandler
import uk.gov.hmrc.play.bootstrap.config.HttpAuditEvent
import uk.gov.hmrc.play.http.HeaderCarrierConverter

import javax.inject.*
import scala.concurrent.*

@Singleton
class ErrorHandler @Inject() (
    config: Configuration,
    auditConnector: AuditConnector,
    httpAuditEvent: HttpAuditEvent,
    idGenerator: IdGenerator
)(implicit ec: ExecutionContext)
    extends JsonErrorHandler(auditConnector, httpAuditEvent, config) {

  import httpAuditEvent.dataEvent

  private val logger: Logger = Logger(this.getClass)

  override def onClientError(request: RequestHeader, statusCode: Int, message: String): Future[Result] = {

    implicit val headerCarrier: HeaderCarrier = HeaderCarrierConverter.fromRequestAndSession(request, request.session)
    val correlationId                         = RequestContext.correlationIdFrom(request, idGenerator)

    logger.warn(
      message = s"[ErrorHandler][onClientError] error in version " +
        s"${versionIfSpecified(request)}, " +
        s"for (${request.method}) [${request.uri}] with status: " +
        s" $statusCode and message: $message, correlationId: $correlationId")

    val response: Result = statusCode match {

      case BAD_REQUEST =>
        auditConnector.sendEvent(dataEvent("ServerValidationError", "Request bad format exception", request))
        BadRequest(BadRequestError.asJson)

      case NOT_FOUND =>
        auditConnector.sendEvent(dataEvent("ResourceNotFound", "Resource Endpoint Not Found", request))
        NotFound(NotFoundError.asJson)

      case _ =>
        val errorCode = statusCode match {
          case UNAUTHORIZED           => ClientOrAgentNotAuthorisedError.withStatus401
          case METHOD_NOT_ALLOWED     => InvalidHttpMethodError
          case UNSUPPORTED_MEDIA_TYPE => InvalidBodyTypeError
          case _                      => MtdError("INVALID_REQUEST", message, BAD_REQUEST)
        }
        auditConnector.sendEvent(
          dataEvent(
            eventType = "ClientError",
            transactionName = s"A client error occurred, status: ${errorCode.httpStatus}",
            request = request,
            detail = Map.empty
          )
        )

        Status(errorCode.httpStatus)(errorCode.asJson)
    }
    Future.successful(response.withStandardApiHeaders(correlationId))
  }

  private def versionIfSpecified(request: RequestHeader): String = Versions.getFromRequest(request).map(_.name).getOrElse("<unspecified>")

  override def onServerError(request: RequestHeader, ex: Throwable): Future[Result] = {
    implicit val headerCarrier: HeaderCarrier = HeaderCarrierConverter.fromRequestAndSession(request, request.session)
    val correlationId                         = RequestContext.correlationIdFrom(request, idGenerator)

    logger.warn(
      message = s"[ErrorHandler][onServerError] Internal server error in version " +
        s"${versionIfSpecified(request)}, " +
        s"for (${request.method}) [${request.uri}], correlationId: $correlationId -> ",
      ex
    )

    val NGINX_TIMEOUT                = 499
    val timeoutStatusCodes: Set[Int] = Set(NGINX_TIMEOUT, GATEWAY_TIMEOUT)

    val (errorCode, eventType) = ex match {
      case _: NotFoundException                                                  => (NotFoundError, "ResourceNotFound")
      case _: AuthorisationException                                             => (ClientOrAgentNotAuthorisedError.withStatus401, "ClientError")
      case _: JsValidationException                                              => (BadRequestError, "ServerValidationError")
      case _: GatewayTimeoutException                                            => (GatewayTimeoutError, "ServerTimeoutError")
      case e: HttpException                                                      => (BadRequestError, "ServerValidationError")
      case e: UpstreamErrorResponse if timeoutStatusCodes.contains(e.statusCode) => (GatewayTimeoutError, "ServerTimeoutError")
      case e: UpstreamErrorResponse if UpstreamErrorResponse.Upstream4xxResponse.unapply(e).isDefined =>
        (BadRequestError, "ServerValidationError")
      case e: UpstreamErrorResponse if UpstreamErrorResponse.Upstream5xxResponse.unapply(e).isDefined =>
        (InternalError, "ServerInternalError")
      case _ => (InternalError, "ServerInternalError")
    }

    auditConnector.sendEvent(
      dataEvent(
        eventType = eventType,
        transactionName = "Unexpected error",
        request = request,
        detail = Map("transactionFailureReason" -> ex.getMessage)
      )
    )

    Future.successful(Status(errorCode.httpStatus)(errorCode.asJson).withStandardApiHeaders(correlationId))
  }

}
