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

package v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.allowancesAndDeductions

import play.api.libs.functional.syntax.*
import play.api.libs.json.*

case class AllowancesAndDeductions(paymentsIntoRetirementAnnuityContract: Option[BigDecimal],
                                   incomeTaxRelief: Option[BigInt],
                                   capitalGainsLosses: Option[BigInt],
                                   tradeUnionDeathBenefitsPayments: Option[BigDecimal],
                                   postCessationTradeReceipts: Option[BigDecimal],
                                   qualifyingLoanInterestPayments: Option[BigDecimal],
                                   annuities: Option[BigDecimal],
                                   giftOfInvestmentsAndPropertyToCharity: Option[BigInt],
                                   personalAllowance: Option[BigInt],
                                   reducedPersonalAllowance: Option[BigInt],
                                   marriageAllowanceTransfer: Option[BigDecimal],
                                   totalAllowancesAndDeductions: BigInt)

object AllowancesAndDeductions {

  implicit val writes: OWrites[AllowancesAndDeductions] = Json.writes[AllowancesAndDeductions]

  implicit val reads: Reads[AllowancesAndDeductions] = (
    (JsPath \ "paymentsToRetirementAnnuityContract").readNullable[BigDecimal] and
      (JsPath \ "incomeTaxRelief").readNullable[BigInt] and
      (JsPath \ "capitalGainLosses").readNullable[BigInt] and
      (JsPath \ "tradeUnionDeathBenefitsPayments").readNullable[BigDecimal] and
      (JsPath \ "postCessationTradeReceipts").readNullable[BigDecimal] and
      (JsPath \ "qualifyingLoanInterestPayments").readNullable[BigDecimal] and
      (JsPath \ "annuities").readNullable[BigDecimal] and
      (JsPath \ "giftOfInvestmentsAndPropertyToCharity").readNullable[BigInt] and
      (JsPath \ "personalAllowance").readNullable[BigInt] and
      (JsPath \ "reducedPersonalAllowance").readNullable[BigInt] and
      (JsPath \ "marriageAllowanceTransfer").readNullable[BigDecimal] and
      (JsPath \ "totalAllowancesAndDeductions").read[BigInt]
  )(AllowancesAndDeductions.apply)

}
