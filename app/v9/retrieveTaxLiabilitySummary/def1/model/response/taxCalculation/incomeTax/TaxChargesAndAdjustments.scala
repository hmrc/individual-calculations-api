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

package v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.incomeTax

import play.api.libs.functional.syntax.*
import play.api.libs.json.*

case class TaxChargesAndAdjustments(giftAid: Option[GiftAid],
                                    basicRateDifferenceTaxCharge: Option[BigDecimal],
                                    pensionSavingsTaxCharges: Option[PensionSavingsTaxCharges],
                                    statePensionLumpSum: Option[StatePensionLumpSum],
                                    highIncomeChildBenefitCharge: Option[BigDecimal],
                                    winterFuelPaymentCharge: Option[BigDecimal],
                                    underpaidTaxForEarlierYears: Option[BigDecimal])

object TaxChargesAndAdjustments {

  implicit val writes: OWrites[TaxChargesAndAdjustments] = Json.writes[TaxChargesAndAdjustments]

  val empty: TaxChargesAndAdjustments = TaxChargesAndAdjustments(None, None, None, None, None, None, None)

  implicit val reads: Reads[TaxChargesAndAdjustments] = (
    (JsPath \ "giftAid").readNullable[GiftAid] and
      (JsPath \ "basicRateDifferenceTaxCharged").readNullable[BigDecimal] and
      (JsPath \ "pensionSavingsTaxCharges").readNullable[PensionSavingsTaxCharges] and
      (JsPath \ "statePensionLumpSum").readNullable[StatePensionLumpSum] and
      (JsPath \ "highIncomeChildBenefitCharge").readNullable[BigDecimal] and
      (JsPath \ "winterFuelPayments").readNullable[BigDecimal] and
      (JsPath \ "underpaidTaxForEarlierYears").readNullable[BigDecimal]
  )(TaxChargesAndAdjustments.apply)

}
