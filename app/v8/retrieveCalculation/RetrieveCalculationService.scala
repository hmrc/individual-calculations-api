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

import api.controllers.RequestContext
import api.models.errors.*
import api.models.outcomes.ResponseWrapper
import api.services.{BaseService, ServiceOutcome}
import cats.implicits.*
import v8.retrieveCalculation.models.request.RetrieveCalculationRequestData
import v8.retrieveCalculation.models.response.*

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class RetrieveCalculationService @Inject() (connector: RetrieveCalculationConnector) extends BaseService {

  def retrieveCalculation(request: RetrieveCalculationRequestData)(implicit
      ctx: RequestContext,
      ec: ExecutionContext): Future[ServiceOutcome[RetrieveCalculationResponse]] =
    connector.retrieveCalculation(request).map(_.leftMap(mapDownstreamErrors(downstreamErrorMap)).flatMap(validateCalculationReason))

  private def validateCalculationReason(wrapper: ResponseWrapper[RetrieveCalculationResponse]): ServiceOutcome[RetrieveCalculationResponse] = {
    val isUnsupportedCalculationReason: Boolean = wrapper.responseData match {
      case def3: Def3_RetrieveCalculationResponse if def3.metadata.calculationReason.isEmpty => true
      case def4: Def4_RetrieveCalculationResponse if def4.metadata.calculationReason.isEmpty => true
      case _                                                                                 => false
    }

    if (isUnsupportedCalculationReason) {
      logger.warn(
        s"[RetrieveCalculationService][validateCalculationReason] Unsupported calculationReason for correlationId: ${wrapper.correlationId}")
      Left(ErrorWrapper(wrapper.correlationId, InternalError.forUnsupportedCalculationReason))
    } else {
      Right(wrapper)
    }
  }

  private val downstreamErrorMap: Map[String, MtdError] = {
    val errors: Map[String, MtdError] = Map(
      "INVALID_TAXABLE_ENTITY_ID" -> NinoFormatError,
      "INVALID_CALCULATION_ID"    -> CalculationIdFormatError,
      "INVALID_CORRELATIONID"     -> InternalError,
      "INVALID_CONSUMERID"        -> InternalError,
      "NO_DATA_FOUND"             -> NotFoundError,
      "SERVER_ERROR"              -> InternalError,
      "SERVICE_UNAVAILABLE"       -> InternalError,
      "UNMATCHED_STUB_ERROR"      -> RuleIncorrectGovTestScenarioError
    )

    val extraTysErrors: Map[String, MtdError] = Map(
      "INVALID_TAX_YEAR"       -> TaxYearFormatError,
      "INVALID_CORRELATION_ID" -> InternalError,
      "INVALID_CONSUMER_ID"    -> InternalError,
      "NOT_FOUND"              -> NotFoundError,
      "TAX_YEAR_NOT_SUPPORTED" -> RuleTaxYearNotSupportedError
    )

    errors ++ extraTysErrors
  }

}
