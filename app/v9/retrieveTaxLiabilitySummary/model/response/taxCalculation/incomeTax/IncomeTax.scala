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

package v9.retrieveTaxLiabilitySummary.model.response.taxCalculation.incomeTax

import play.api.libs.functional.syntax.*
import play.api.libs.json.*

case class IncomeTax(basicRateLimitExtension: Option[BasicRateLimitExtension],
                     payPensionsAndProfit: Option[TaxBands],
                     property: Option[TaxBands],
                     savingsInterestFromBanksBuildingSocietiesAndSecurities: Option[TaxBands],
                     dividendsFromCompanies: Option[TaxBands],
                     redundancyLumpSumsAndCompensation: Option[TaxBands],
                     gainsOnLifeInsurancePoliciesWithTaxPaid: Option[TaxBands],
                     totalChargedTaxableIncome: BigInt,
                     incomeTaxDueAfterAllowancesAndReliefs: BigDecimal,
                     totalTaxableTransitionProfit: Option[BigInt],
                     taxDueOnTransitionProfit: Option[BigDecimal],
                     totalIncomeTaxDueAfterAllowancesAndReliefs: Option[BigDecimal],
                     taxReductions: Option[TaxReductions],
                     taxChargesAndAdjustments: Option[TaxChargesAndAdjustments],
                     incomeTaxLiability: Option[BigDecimal])

sealed trait PropertyIncomeTax

object PropertyIncomeTax {
  case object Read   extends PropertyIncomeTax
  case object Ignore extends PropertyIncomeTax
}

object IncomeTax {

  implicit val writes: OWrites[IncomeTax] = Json.writes[IncomeTax]

  // 'property' is only returned downstream from tax year 2027-28 onwards
  def reads(property: PropertyIncomeTax): Reads[IncomeTax] = (
    BasicRateLimitExtension.optionalReads and
      (JsPath \ "payPensionsProfit").readNullable[TaxBands] and
      (property match {
        case PropertyIncomeTax.Read   => (JsPath \ "property").readNullable[TaxBands]
        case PropertyIncomeTax.Ignore => Reads.pure(Option.empty[TaxBands])
      }) and
      (JsPath \ "savingsAndGains").readNullable[TaxBands] and
      (JsPath \ "dividends").readNullable[TaxBands] and
      (JsPath \ "redundancyAndLumpSumsAndCompensation").readNullable[TaxBands] and
      (JsPath \ "gainsOnLifePolicies").readNullable[TaxBands] and
      (JsPath \ "totalChargedTaxableIncome").read[BigInt] and
      (JsPath \ "incomeTaxDueAfterAllowancesAndReliefs").read[BigDecimal] and
      (JsPath \ "totalTaxableTransitionProfit").readNullable[BigInt] and
      (JsPath \ "taxDueOnTransitionProfit").readNullable[BigDecimal] and
      (JsPath \ "totalIncomeTaxDueAfterAllowancesAndReliefs").readNullable[BigDecimal] and
      TaxReductions.optionalReads and
      TaxChargesAndAdjustments.optionalReads and
      (JsPath \ "incomeTaxLiability").readNullable[BigDecimal]
  )(IncomeTax.apply)

}
