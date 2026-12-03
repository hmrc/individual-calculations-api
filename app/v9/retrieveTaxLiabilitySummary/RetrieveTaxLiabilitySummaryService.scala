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

import api.controllers.RequestContext
import api.models.errors.*
import api.services.{BaseService, ServiceOutcome}
import cats.implicits.*
import v9.retrieveTaxLiabilitySummary.model.request.RetrieveTaxLiabilitySummaryRequestData
import v9.retrieveTaxLiabilitySummary.model.response.RetrieveTaxLiabilitySummaryResponse

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class RetrieveTaxLiabilitySummaryService @Inject() (connector: RetrieveTaxLiabilitySummaryConnector) extends BaseService {

  def retrieveTaxLiabilitySummary(request: RetrieveTaxLiabilitySummaryRequestData)(implicit
      ctx: RequestContext,
      ec: ExecutionContext): Future[ServiceOutcome[RetrieveTaxLiabilitySummaryResponse]] =
    connector.retrieveTaxLiabilitySummary(request).map(_.leftMap(mapDownstreamErrors(downstreamErrorMap)))

  private val downstreamErrorMap: Map[String, MtdError] = Map(
    "INVALID_TAXABLE_ENTITY_ID"      -> NinoFormatError,
    "INVALID_TAX_YEAR"               -> TaxYearFormatError,
    "INVALID_CALCULATION_ID"         -> CalculationIdFormatError,
    "INVALID_CORRELATION_ID"         -> InternalError,
    "UNMATCHED_STUB_ERROR"           -> RuleIncorrectGovTestScenarioError,
    "NOT_FOUND"                      -> NotFoundError,
    "CALCULATION_TYPE_NOT_SUPPORTED" -> RuleCalculationTypeNotSupportedError,
    "UNSUPPORTED_DATA"               -> RuleTaxYearNotSupportedError.dateRangeMsg,
    "TAX_YEAR_NOT_SUPPORTED"         -> RuleTaxYearNotSupportedError
  )

}
