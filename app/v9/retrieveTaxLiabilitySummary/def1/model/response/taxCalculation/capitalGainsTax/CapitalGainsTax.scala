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

package v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.capitalGainsTax

import play.api.libs.functional.syntax.*
import play.api.libs.json.*

case class CapitalGainsTax(businessAssetDisposalAndInvestorsRelief: Option[BusinessAssetDisposalAndInvestorsRelief],
                           residentialProperty: Option[CgtTaxBands],
                           otherGains: Option[CgtTaxBands],
                           taxableCapitalGains: Option[BigDecimal],
                           cgtAmount: Option[BigDecimal],
                           cgtAdjustment: Option[BigDecimal],
                           cgtDue: Option[BigDecimal],
                           foreignTaxCreditReliefOnCapitalGains: Option[BigDecimal],
                           cgtLiability: Option[BigDecimal],
                           taxOnCapitalGainsAlreadyPaid: Option[BigDecimal],
                           totalCgtDue: Option[BigDecimal],
                           cgtOverpaid: Option[BigDecimal])

object CapitalGainsTax {

  implicit val writes: OWrites[CapitalGainsTax] = Json.writes[CapitalGainsTax]

  val empty: CapitalGainsTax = CapitalGainsTax(None, None, None, None, None, None, None, None, None, None, None, None)

  implicit val reads: Reads[CapitalGainsTax] = (
    (JsPath \ "businessAssetsDisposalAndInvestorsRelief").readNullable[BusinessAssetDisposalAndInvestorsRelief] and
      (JsPath \ "residentialProperty").readNullable[CgtTaxBands] and
      (JsPath \ "otherGains").readNullable[CgtTaxBands] and
      (JsPath \ "taxableCapitalGains").readNullable[BigDecimal] and
      (JsPath \ "capitalGainsTax").readNullable[BigDecimal] and
      (JsPath \ "capitalGainsTaxAdjustment").readNullable[BigDecimal] and
      (JsPath \ "capitalGainsTaxDue").readNullable[BigDecimal] and
      (JsPath \ "foreignTaxCreditReliefOnCapitalGains").readNullable[BigDecimal] and
      (JsPath \ "capitalGainsTaxLiability").readNullable[BigDecimal] and
      (JsPath \ "taxOnCapitalGainsAlreadyPaid").readNullable[BigDecimal] and
      (JsPath \ "totalCapitalGainsTaxDue").readNullable[BigDecimal] and
      (JsPath \ "capitalGainsTaxOverpaid").readNullable[BigDecimal]
  )(CapitalGainsTax.apply)

}
