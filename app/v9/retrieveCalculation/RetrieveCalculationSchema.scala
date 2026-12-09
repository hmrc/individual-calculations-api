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

package v9.retrieveCalculation

import api.controllers.validators.resolvers.ResolveDetailedTaxYear
import api.models.domain.TaxYear
import api.models.errors.MtdError
import api.schema.DownstreamReadable
import cats.data.Validated
import play.api.libs.json.Reads
import v9.retrieveCalculation.models.response.*

import scala.math.Ordered.orderingToOrdered

sealed trait RetrieveCalculationSchema extends DownstreamReadable[RetrieveCalculationResponse]

object RetrieveCalculationSchema {

  case object Def1 extends RetrieveCalculationSchema {
    type DownstreamResp = Def1_RetrieveCalculationResponse
    val connectorReads: Reads[DownstreamResp] = Def1_RetrieveCalculationResponse.reads
  }

  case object Def2 extends RetrieveCalculationSchema {
    type DownstreamResp = Def2_RetrieveCalculationResponse
    val connectorReads: Reads[DownstreamResp] = Def2_RetrieveCalculationResponse.reads
  }

  case object Def3 extends RetrieveCalculationSchema {
    type DownstreamResp = Def3_RetrieveCalculationResponse
    val connectorReads: Reads[DownstreamResp] = Def3_RetrieveCalculationResponse.reads
  }

  case object Def4 extends RetrieveCalculationSchema {
    type DownstreamResp = Def4_RetrieveCalculationResponse
    val connectorReads: Reads[DownstreamResp] = Def4_RetrieveCalculationResponse.reads
  }

  case object Def5 extends RetrieveCalculationSchema {
    type DownstreamResp = Def5_RetrieveCalculationResponse
    val connectorReads: Reads[DownstreamResp] = Def5_RetrieveCalculationResponse.reads
  }

  def schemaFor(taxYearString: String): Validated[Seq[MtdError], RetrieveCalculationSchema] =
    ResolveDetailedTaxYear(minimumTaxYear = TaxYear.fromMtd("2017-18")).apply(taxYearString) map schemaFor

  def schemaFor(taxYear: TaxYear): RetrieveCalculationSchema = {
    if (taxYear <= TaxYear.starting(2023)) Def1
    else if (taxYear == TaxYear.starting(2024)) Def2
    else if (taxYear == TaxYear.starting(2025)) Def3
    else if (taxYear == TaxYear.starting(2026)) Def4
    else Def5
  }

}
