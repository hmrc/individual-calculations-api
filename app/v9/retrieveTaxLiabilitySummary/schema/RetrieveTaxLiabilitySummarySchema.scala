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

import api.models.domain.TaxYear
import api.schema.DownstreamReadable
import play.api.libs.json.Reads
import v9.retrieveTaxLiabilitySummary.model.response.*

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

  def schemaFor(taxYear: TaxYear): RetrieveTaxLiabilitySummarySchema =
    if (taxYear <= TaxYear.starting(2026)) Def1 else Def2

}
