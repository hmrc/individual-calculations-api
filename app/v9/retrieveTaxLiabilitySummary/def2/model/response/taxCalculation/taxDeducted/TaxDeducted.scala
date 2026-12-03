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

package v9.retrieveTaxLiabilitySummary.def2.model.response.taxCalculation.taxDeducted

import play.api.libs.functional.syntax.*
import play.api.libs.json.*
import v9.retrieveTaxLiabilitySummary.model.response.JsonUtils

case class TaxDeducted(payeTax: Option[PayeTax],
                       stateBenefits: Option[BigDecimal],
                       cisAndTradingIncome: Option[BigDecimal],
                       partnerships: Option[BigDecimal],
                       ukLandAndProperty: Option[BigDecimal],
                       foreignIncome: Option[BigDecimal],
                       interestReceivedFromUkBanksAndBuildingSocieties: Option[BigDecimal],
                       voidIsas: Option[BigDecimal],
                       otherIncome: Option[BigDecimal],
                       underpaidTaxIncludedInLaterTaxCode: Option[BigDecimal],
                       totalTaxDeducted: Option[BigDecimal])

object TaxDeducted extends JsonUtils {

  implicit val writes: OWrites[TaxDeducted] = Json.writes[TaxDeducted]

  val empty: TaxDeducted = TaxDeducted(None, None, None, None, None, None, None, None, None, None, None)

  implicit val reads: Reads[TaxDeducted] = (
    JsPath.readNullable[PayeTax].mapEmptyModelToNone(PayeTax.empty) and
      (JsPath \ "stateBenefits").readNullable[BigDecimal] and
      (JsPath \ "cisAndTradingIncome").readNullable[BigDecimal] and
      (JsPath \ "partnerships").readNullable[BigDecimal] and
      (JsPath \ "ukLandAndProperty").readNullable[BigDecimal] and
      (JsPath \ "specialWithholdingTaxOrUkTaxPaid").readNullable[BigDecimal] and
      (JsPath \ "interestReceivedFromUkBanksAndBuildingSocieties").readNullable[BigDecimal] and
      (JsPath \ "voidISAs").readNullable[BigDecimal] and
      (JsPath \ "taxPaidOther").readNullable[BigDecimal] and
      (JsPath \ "underpaidTaxAdjustedInLaterTaxYear").readNullable[BigDecimal] and
      (JsPath \ "totalTaxDeducted").readNullable[BigDecimal]
  )(TaxDeducted.apply)

}
