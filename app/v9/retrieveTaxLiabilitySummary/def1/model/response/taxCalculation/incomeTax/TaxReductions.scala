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

case class TaxReductions(deficiencyRelief: Option[BigDecimal],
                         topSlicingRelief: Option[BigDecimal],
                         ventureCapitalTrustRelief: Option[BigDecimal],
                         enterpriseInvestmentSchemeRelief: Option[BigDecimal],
                         seedEnterpriseInvestmentSchemeRelief: Option[BigDecimal],
                         communityInvestmentTaxRelief: Option[BigDecimal],
                         maintenanceAndAlimonyPaid: Option[BigDecimal],
                         marriageAllowanceTransferDetails: Option[MarriageAllowanceTransferDetails],
                         reliefForFinanceCosts: Option[ReliefForFinanceCosts],
                         reliefForLoanInterestFromInvestments: Option[ReliefForLoanInterestFromInvestments],
                         basicRateDifferenceTaxReduction: Option[BigDecimal],
                         foreignTaxCreditRelief: Option[BigDecimal],
                         reliefClaimedOnQualifyingDistribution: Option[BigDecimal],
                         notionalTaxFromGainsOnLifePolicies: Option[BigDecimal],
                         incomeTaxDueAfterTaxReductions: Option[BigDecimal])

object TaxReductions {

  implicit val writes: OWrites[TaxReductions] = Json.writes[TaxReductions]

  val empty: TaxReductions = TaxReductions(None, None, None, None, None, None, None, None, None, None, None, None, None, None, None)

  implicit val reads: Reads[TaxReductions] = (
    (JsPath \ "deficiencyRelief").readNullable[BigDecimal] and
      (JsPath \ "topSlicingRelief").readNullable[BigDecimal] and
      (JsPath \ "ventureCapitalTrustRelief").readNullable[BigDecimal] and
      (JsPath \ "enterpriseInvestmentSchemeRelief").readNullable[BigDecimal] and
      (JsPath \ "seedEnterpriseInvestmentSchemeRelief").readNullable[BigDecimal] and
      (JsPath \ "communityInvestmentTaxRelief").readNullable[BigDecimal] and
      (JsPath \ "maintenanceAndAlimonyPaid").readNullable[BigDecimal] and
      (JsPath \ "marriageAllowanceTransferDetails").readNullable[MarriageAllowanceTransferDetails] and
      (JsPath \ "reliefForFinanceCosts").readNullable[ReliefForFinanceCosts] and
      (JsPath \ "reliefForLoanInterestFromInvestments").readNullable[ReliefForLoanInterestFromInvestments] and
      (JsPath \ "basicRateDifferenceTaxReduction").readNullable[BigDecimal] and
      (JsPath \ "foreignTaxCreditRelief").readNullable[BigDecimal] and
      (JsPath \ "reliefClaimedOnQualifyingDistribution").readNullable[BigDecimal] and
      (JsPath \ "notionalTaxFromGainsOnLifePolicies").readNullable[BigDecimal] and
      (JsPath \ "incomeTaxDueAfterTaxDeductions").readNullable[BigDecimal]
  )(TaxReductions.apply)

}
