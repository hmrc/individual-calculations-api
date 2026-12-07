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

package v9.retrieveTaxLiabilitySummary.def2.model.response.metadata

import api.models.domain.{TaxYear, Timestamp}
import common.TaxYearFormats
import play.api.libs.functional.syntax.*
import play.api.libs.json.*

case class Metadata(calculationId: String,
                    taxYear: TaxYear,
                    calculationReason: CalculationReason,
                    calculationTimestamp: Timestamp,
                    calculationType: CalculationType,
                    taxRegime: TaxRegime,
                    uniqueTaxpayerReference: String)

object Metadata {

  implicit val taxYearFormat: Format[TaxYear] = TaxYearFormats.downstreamIntToMtdFormat

  implicit val writes: OWrites[Metadata] = Json.writes[Metadata]

  implicit val reads: Reads[Metadata] = (
    (JsPath \ "calculationId").read[String] and
      (JsPath \ "taxYear").read[TaxYear] and
      (JsPath \ "calculationReason").read[CalculationReason] and
      (JsPath \ "calculationTimestamp").read[Timestamp] and
      (JsPath \ "calculationType").read[CalculationType] and
      (JsPath \ "taxRegime").read[TaxRegime] and
      (JsPath \ "uniqueTaxpayerReference").read[String]
  )(Metadata.apply)

}
