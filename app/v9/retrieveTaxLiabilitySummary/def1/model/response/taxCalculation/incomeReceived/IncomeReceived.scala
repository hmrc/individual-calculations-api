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

package v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.incomeReceived

import play.api.libs.functional.syntax.*
import play.api.libs.json.*
import v9.retrieveTaxLiabilitySummary.model.response.JsonUtils

case class IncomeReceived(employments: Option[Employments],
                          shareSchemes: Option[BigDecimal],
                          profitFromSelfEmployment: Option[BigInt],
                          profitFromPartnerships: Option[BigDecimal],
                          interestFromPartnerships: Option[BigDecimal],
                          dividendsFromPartnerships: Option[BigDecimal],
                          profitFromUkLandAndProperty: Option[BigInt],
                          foreignProperty: Option[BigInt],
                          foreignIncome: Option[BigDecimal],
                          dividendsFromForeignCompanies: Option[BigInt],
                          foreignSavings: Option[BigInt],
                          foreignGainsOnLifeInsurancePoliciesWithTaxPaid: Option[BigInt],
                          interestFromUkBanksBuildingSocietiesAndSecurities: Option[BigInt],
                          dividendsFromUkCompanies: Option[BigInt],
                          ukPensionsAndStateBenefits: Option[BigDecimal],
                          gainsOnLifeInsurancePolicies: Option[BigInt],
                          gainsOnLifeInsurancePoliciesWithTaxPaid: Option[BigInt],
                          otherIncome: Option[BigDecimal],
                          redundancyLumpSumsAndCompensation: Option[BigDecimal],
                          totalIncomeReceived: BigInt)

object IncomeReceived extends JsonUtils {

  implicit val writes: OWrites[IncomeReceived] = Json.writes[IncomeReceived]

  implicit val reads: Reads[IncomeReceived] = (
    JsPath.readNullable[Employments].mapEmptyModelToNone(Employments.empty) and
      (JsPath \ "shareSchemes").readNullable[BigDecimal] and
      (JsPath \ "selfEmploymentProfit").readNullable[BigInt] and
      (JsPath \ "profitFromPartnerships").readNullable[BigDecimal] and
      (JsPath \ "interestFromPartnerships").readNullable[BigDecimal] and
      (JsPath \ "dividendsFromPartnerships").readNullable[BigDecimal] and
      (JsPath \ "ukLandAndPropertyProfit").readNullable[BigInt] and
      (JsPath \ "foreignProperty").readNullable[BigInt] and
      (JsPath \ "foreignIncome").readNullable[BigDecimal] and
      (JsPath \ "dividendsFromForeignCompanies").readNullable[BigInt] and
      (JsPath \ "foreignSavings").readNullable[BigInt] and
      (JsPath \ "foreignGainsOnLifePoliciesAsTaxPaid").readNullable[BigInt] and
      (JsPath \ "interestFromUKBanks").readNullable[BigInt] and
      (JsPath \ "dividendsFromUKCompanies").readNullable[BigInt] and
      (JsPath \ "ukPensionsAndStateBenefits").readNullable[BigDecimal] and
      (JsPath \ "gainsOnLifeInsurancePolicies").readNullable[BigInt] and
      (JsPath \ "gainsOnLifeInsurancePoliciesAsTaxPaid").readNullable[BigInt] and
      (JsPath \ "otherIncome").readNullable[BigDecimal] and
      (JsPath \ "redundancyLumpSumsAndCompensation").readNullable[BigDecimal] and
      (JsPath \ "totalIncomeReceived").read[BigInt]
  )(IncomeReceived.apply)

}
