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

package v9.retrieveTaxLiabilitySummary.schema

import api.controllers.validators.resolvers.ResolveTaxYear
import api.models.domain.TaxYear
import api.models.errors.{MtdError, RuleTaxYearNotSupportedError}
import api.schema.DownstreamReadable
import cats.data.Validated
import cats.data.Validated.{Invalid, Valid}
import play.api.libs.json.Reads
import v9.retrieveTaxLiabilitySummary.model.response.*

import java.time.Clock
import scala.math.Ordered.orderingToOrdered

sealed trait RetrieveTaxLiabilitySummarySchema extends DownstreamReadable[RetrieveTaxLiabilitySummaryResponse]

object RetrieveTaxLiabilitySummarySchema {

  case object Def1 extends RetrieveTaxLiabilitySummarySchema {
    type DownstreamResp = Def1_RetrieveTaxLiabilitySummaryResponse
    val connectorReads: Reads[DownstreamResp] = Def1_RetrieveTaxLiabilitySummaryResponse.reads
  }

  case object Def2 extends RetrieveTaxLiabilitySummarySchema {
    type DownstreamResp = Def2_RetrieveTaxLiabilitySummaryResponse
    val connectorReads: Reads[DownstreamResp] = Def2_RetrieveTaxLiabilitySummaryResponse.reads
  }

  private val minimumTaxYear: TaxYear = TaxYear.fromMtd("2026-27")

  def schemaFor(taxYear: String)(implicit clock: Clock = Clock.systemUTC): Validated[Seq[MtdError], (TaxYear, RetrieveTaxLiabilitySummarySchema)] =
    ResolveTaxYear(taxYear).andThen { year =>
      schemaFor(year).map(schema => (year, schema))
    }

  def schemaFor(taxYear: TaxYear)(implicit clock: Clock): Validated[Seq[MtdError], RetrieveTaxLiabilitySummarySchema] = {
    val earliestAllowedTaxYear: TaxYear = TaxYear.ending(TaxYear.currentTaxYear.year - 4)

    if (taxYear < minimumTaxYear) Invalid(List(RuleTaxYearNotSupportedError))
    else if (taxYear < earliestAllowedTaxYear) Invalid(List(RuleTaxYearNotSupportedError.dateRangeMsg))
    else Valid(if (taxYear == minimumTaxYear) Def1 else Def2)
  }

}
