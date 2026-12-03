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

package v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation

import play.api.libs.json.*
import v9.retrieveTaxLiabilitySummary.model.response.JsonUtils
import v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.allowancesAndDeductions.AllowancesAndDeductions
import v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.annuityAndRoyaltyPayments.AnnuityAndRoyaltyPayments
import v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.capitalGainsTax.CapitalGainsTax
import v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.incomeReceived.IncomeReceived
import v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.incomeTax.IncomeTax
import v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.nics.Nics
import v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.studentLoanRepayments.StudentLoanRepayment
import v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.taxAndNicsCharged.TaxAndNicsCharged
import v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.taxDeducted.TaxDeducted

case class TaxCalculation(incomeReceived: IncomeReceived,
                          allowancesAndDeductions: AllowancesAndDeductions,
                          totalTaxableIncomeDue: BigInt,
                          incomeTax: IncomeTax,
                          nics: Option[Nics],
                          studentLoanRepayments: Option[Seq[StudentLoanRepayment]],
                          annuityAndRoyaltyPayments: Option[AnnuityAndRoyaltyPayments],
                          taxAndNicsCharged: Option[TaxAndNicsCharged],
                          taxDeducted: Option[TaxDeducted],
                          incomeTaxOverpaid: Option[BigDecimal],
                          incomeTaxAndClass2NicsDue: Option[BigDecimal],
                          incomeTaxAndClass4NicsDue: Option[BigDecimal],
                          incomeTaxClass2AndClass4NicsDue: Option[BigDecimal],
                          totalIncomeTaxDue: Option[BigDecimal],
                          capitalGainsTax: Option[CapitalGainsTax],
                          incomeTaxCgtAndClass2NicsDue: Option[BigDecimal],
                          incomeTaxCgtAndClass4NicsDue: Option[BigDecimal],
                          incomeTaxCgtClass2AndClass4NicsDue: Option[BigDecimal],
                          incomeTaxAndCgtDue: Option[BigDecimal],
                          taxAlreadyRefundedInTheYear: Option[BigDecimal],
                          totalTaxOverpaid: Option[BigDecimal],
                          totalTaxAndNicsDue: Option[BigDecimal],
                          totalTaxDue: Option[BigDecimal])

object TaxCalculation extends JsonUtils {

  implicit val writes: OWrites[TaxCalculation] = Json.writes[TaxCalculation]

  implicit val reads: Reads[TaxCalculation] =
    for {
      incomeReceived                     <- IncomeReceived.reads
      allowancesAndDeductions            <- AllowancesAndDeductions.reads
      totalTaxableIncomeDue              <- (JsPath \ "totalTaxableIncomeDue").read[BigInt]
      incomeTax                          <- IncomeTax.reads
      nics                               <- (JsPath \ "nics").readNullable[Nics]
      studentLoanRepayments              <- (JsPath \ "studentLoanRepayments").readNullable[Seq[StudentLoanRepayment]]
      annuityAndRoyaltyPayments          <- (JsPath \ "annuityAndRoyaltyPayments").readNullable[AnnuityAndRoyaltyPayments]
      taxAndNicsCharged                  <- JsPath.readNullable[TaxAndNicsCharged].mapEmptyModelToNone(TaxAndNicsCharged.empty)
      taxDeducted                        <- JsPath.readNullable[TaxDeducted].mapEmptyModelToNone(TaxDeducted.empty)
      incomeTaxOverpaid                  <- (JsPath \ "incomeTaxOverPaid").readNullable[BigDecimal]
      incomeTaxAndClass2NicsDue          <- (JsPath \ "incomeTaxAndClass2NicsDue").readNullable[BigDecimal]
      incomeTaxAndClass4NicsDue          <- (JsPath \ "incomeTaxAndClass4NicsDue").readNullable[BigDecimal]
      incomeTaxClass2AndClass4NicsDue    <- (JsPath \ "incomeTaxAndClass2NicsAndClass4NicsDue").readNullable[BigDecimal]
      totalIncomeTaxDue                  <- (JsPath \ "totalIncomeTaxDue").readNullable[BigDecimal]
      capitalGainsTax                    <- JsPath.readNullable[CapitalGainsTax].mapEmptyModelToNone(CapitalGainsTax.empty)
      incomeTaxCgtAndClass2NicsDue       <- (JsPath \ "incomeTaxAndNics2AndCgtDue").readNullable[BigDecimal]
      incomeTaxCgtAndClass4NicsDue       <- (JsPath \ "incomeTaxAndNics4AndCgtDue").readNullable[BigDecimal]
      incomeTaxCgtClass2AndClass4NicsDue <- (JsPath \ "incomeTaxAndNics2AndNics4AndCgtDue").readNullable[BigDecimal]
      incomeTaxAndCgtDue                 <- (JsPath \ "incomeTaxAndCgtDue").readNullable[BigDecimal]
      taxAlreadyRefundedInTheYear        <- (JsPath \ "taxAlreadyRefundedInTheYear").readNullable[BigDecimal]
      totalTaxOverpaid                   <- (JsPath \ "taxOverpaid").readNullable[BigDecimal]
      totalTaxAndNicsDue                 <- (JsPath \ "totalTaxAndNationalInsuranceContributionsDue").readNullable[BigDecimal]
      totalTaxDue                        <- (JsPath \ "totalTaxDue").readNullable[BigDecimal]
    } yield TaxCalculation(
      incomeReceived = incomeReceived,
      allowancesAndDeductions = allowancesAndDeductions,
      totalTaxableIncomeDue = totalTaxableIncomeDue,
      incomeTax = incomeTax,
      nics = nics,
      studentLoanRepayments = studentLoanRepayments,
      annuityAndRoyaltyPayments = annuityAndRoyaltyPayments,
      taxAndNicsCharged = taxAndNicsCharged,
      taxDeducted = taxDeducted,
      incomeTaxOverpaid = incomeTaxOverpaid,
      incomeTaxAndClass2NicsDue = incomeTaxAndClass2NicsDue,
      incomeTaxAndClass4NicsDue = incomeTaxAndClass4NicsDue,
      incomeTaxClass2AndClass4NicsDue = incomeTaxClass2AndClass4NicsDue,
      totalIncomeTaxDue = totalIncomeTaxDue,
      capitalGainsTax = capitalGainsTax,
      incomeTaxCgtAndClass2NicsDue = incomeTaxCgtAndClass2NicsDue,
      incomeTaxCgtAndClass4NicsDue = incomeTaxCgtAndClass4NicsDue,
      incomeTaxCgtClass2AndClass4NicsDue = incomeTaxCgtClass2AndClass4NicsDue,
      incomeTaxAndCgtDue = incomeTaxAndCgtDue,
      taxAlreadyRefundedInTheYear = taxAlreadyRefundedInTheYear,
      totalTaxOverpaid = totalTaxOverpaid,
      totalTaxAndNicsDue = totalTaxAndNicsDue,
      totalTaxDue = totalTaxDue
    )

}
