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

package v9.retrieveTaxLiabilitySummary

import api.models.domain.{TaxYear, Timestamp}
import play.api.libs.json.*
import v9.retrieveTaxLiabilitySummary.def2.model.response.messages.{Message, Messages}
import v9.retrieveTaxLiabilitySummary.def2.model.response.metadata.{CalculationReason, CalculationType, Metadata, TaxRegime}
import v9.retrieveTaxLiabilitySummary.def2.model.response.taxCalculation.TaxCalculation
import v9.retrieveTaxLiabilitySummary.def2.model.response.taxCalculation.allowancesAndDeductions.AllowancesAndDeductions
import v9.retrieveTaxLiabilitySummary.def2.model.response.taxCalculation.annuityAndRoyaltyPayments.AnnuityAndRoyaltyPayments
import v9.retrieveTaxLiabilitySummary.def2.model.response.taxCalculation.capitalGainsTax.CapitalGainsTax
import v9.retrieveTaxLiabilitySummary.def2.model.response.taxCalculation.incomeReceived.IncomeReceived
import v9.retrieveTaxLiabilitySummary.def2.model.response.taxCalculation.incomeTax.*
import v9.retrieveTaxLiabilitySummary.def2.model.response.taxCalculation.nics.{Class2Nics, Nics}
import v9.retrieveTaxLiabilitySummary.def2.model.response.taxCalculation.studentLoanRepayments.{PlanType, StudentLoanRepayment}
import v9.retrieveTaxLiabilitySummary.def2.model.response.taxCalculation.taxAndNicsCharged.TaxAndNicsCharged
import v9.retrieveTaxLiabilitySummary.def2.model.response.taxCalculation.taxDeducted.TaxDeducted
import v9.retrieveTaxLiabilitySummary.model.response.{Def1_RetrieveTaxLiabilitySummaryResponse, Def2_RetrieveTaxLiabilitySummaryResponse}

object RetrieveTaxLiabilitySummaryFixtures {

  val downstreamJson: JsValue = Json.parse("""{
    |  "metadata": {
    |    "calculationId": "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c",
    |    "taxYear": 2027,
    |    "calculationReason": "customerRequest",
    |    "calculationTimestamp": "2027-05-14T09:35:15.094Z",
    |    "calculationType": "IF",
    |    "taxRegime": "UK",
    |    "uniqueTaxpayerReference": "1234567890"
    |  },
    |  "data": {
    |    "selfEmploymentProfit": 4000,
    |    "totalIncomeReceived": 17000,
    |    "totalAllowancesAndDeductions": 12570,
    |    "totalTaxableIncomeDue": 4430,
    |    "payPensionsProfit": {"taxBands": [{"name": "BRT", "rate": 20, "income": 4430, "taxAmount": 886}]},
    |    "property": {"taxBands": [{"name": "HRT", "rate": 40, "income": 100, "taxAmount": 40}]},
    |    "totalChargedTaxableIncome": 4430,
    |    "incomeTaxDueAfterAllowancesAndReliefs": 886,
    |    "deficiencyRelief": 10,
    |    "winterFuelPayments": 300,
    |    "nics": {"totalClass2AndClass4NicsDue": 50, "class2Nics": {"totalClass2NicsDue": 50}},
    |    "studentLoanRepayments": [{"planType": "01", "amount": 25.5}],
    |    "annuityAndRoyaltyPayments": {"amount": 100, "rate": 20, "taxDueOnAnnuityAndRoyaltyPayments": 20},
    |    "incomeTaxAndClass2NicsCharged": 936,
    |    "specialWithholdingTaxOrUkTaxPaid": 15,
    |    "incomeTaxOverPaid": 1,
    |    "incomeTaxAndNics2AndCgtDue": 2,
    |    "capitalGainsTax": 5,
    |    "taxOverpaid": 3,
    |    "totalTaxAndNationalInsuranceContributionsDue": 4,
    |    "totalTaxDue": 6
    |  },
    |  "messages": {"info": [{"id": "C22202", "text": "Some message"}]}
    |}""".stripMargin)

  val mtdJson: JsValue = Json.parse("""{
    |  "metadata": {
    |    "calculationId": "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c",
    |    "taxYear": "2026-27",
    |    "calculationReason": "customer-request",
    |    "calculationTimestamp": "2027-05-14T09:35:15.094Z",
    |    "calculationType": "intent-to-finalise",
    |    "taxRegime": "uk",
    |    "uniqueTaxpayerReference": "1234567890"
    |  },
    |  "taxCalculation": {
    |    "incomeReceived": {"profitFromSelfEmployment": 4000, "totalIncomeReceived": 17000},
    |    "allowancesAndDeductions": {"totalAllowancesAndDeductions": 12570},
    |    "totalTaxableIncomeDue": 4430,
    |    "incomeTax": {
    |      "payPensionsAndProfit": {"taxBands": [{"name": "basic-rate", "rate": 20, "income": 4430, "taxAmount": 886}]},
    |      "property": {"taxBands": [{"name": "higher-rate", "rate": 40, "income": 100, "taxAmount": 40}]},
    |      "totalChargedTaxableIncome": 4430,
    |      "incomeTaxDueAfterAllowancesAndReliefs": 886,
    |      "taxReductions": {"deficiencyRelief": 10},
    |      "taxChargesAndAdjustments": {"winterFuelPaymentCharge": 300}
    |    },
    |    "nics": {"totalClass2AndClass4NicsDue": 50, "class2Nics": {"totalClass2NicsDue": 50}},
    |    "studentLoanRepayments": [{"planType": "plan1", "amount": 25.5}],
    |    "annuityAndRoyaltyPayments": {"amount": 100, "rate": 20, "taxDueOnAnnuityAndRoyaltyPayments": 20},
    |    "taxAndNicsCharged": {"incomeTaxAndClass2NicsDue": 936},
    |    "taxDeducted": {"foreignIncome": 15},
    |    "incomeTaxOverpaid": 1,
    |    "capitalGainsTax": {"cgtAmount": 5},
    |    "incomeTaxCgtAndClass2NicsDue": 2,
    |    "totalTaxOverpaid": 3,
    |    "totalTaxAndNicsDue": 4,
    |    "totalTaxDue": 6
    |  },
    |  "messages": {"info": [{"id": "C22202", "text": "Some message"}]}
    |}""".stripMargin)

  val def1DownstreamJson: JsValue = downstreamJson.transform((__ \ "data" \ "property").json.prune).get
  val def2DownstreamJson: JsValue = downstreamJson.transform((__ \ "metadata" \ "taxYear").json.update(__.read[JsValue].map(_ => JsNumber(2028)))).get
  val def2MtdJson: JsValue        = mtdJson.transform((__ \ "metadata" \ "taxYear").json.update(__.read[JsValue].map(_ => JsString("2027-28")))).get
  val def1MtdJson: JsValue        = mtdJson.transform((__ \ "taxCalculation" \ "incomeTax" \ "property").json.prune).get

  private val metadata = Metadata(
    calculationId = "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c",
    taxYear = TaxYear.fromMtd("2026-27"),
    calculationReason = CalculationReason.`customer-request`,
    calculationTimestamp = Timestamp("2027-05-14T09:35:15.094Z"),
    calculationType = CalculationType.`intent-to-finalise`,
    taxRegime = TaxRegime.uk,
    uniqueTaxpayerReference = "1234567890"
  )

  private val incomeReceived = IncomeReceived(
    employments = None,
    shareSchemes = None,
    profitFromSelfEmployment = Some(4000),
    profitFromPartnerships = None,
    interestFromPartnerships = None,
    dividendsFromPartnerships = None,
    profitFromUkLandAndProperty = None,
    foreignProperty = None,
    foreignIncome = None,
    dividendsFromForeignCompanies = None,
    foreignSavings = None,
    foreignGainsOnLifeInsurancePoliciesWithTaxPaid = None,
    interestFromUkBanksBuildingSocietiesAndSecurities = None,
    dividendsFromUkCompanies = None,
    ukPensionsAndStateBenefits = None,
    gainsOnLifeInsurancePolicies = None,
    gainsOnLifeInsurancePoliciesWithTaxPaid = None,
    otherIncome = None,
    redundancyLumpSumsAndCompensation = None,
    totalIncomeReceived = 17000
  )

  private val allowancesAndDeductions = AllowancesAndDeductions(
    paymentsIntoRetirementAnnuityContract = None,
    incomeTaxRelief = None,
    capitalGainsLosses = None,
    tradeUnionDeathBenefitsPayments = None,
    postCessationTradeReceipts = None,
    qualifyingLoanInterestPayments = None,
    annuities = None,
    giftOfInvestmentsAndPropertyToCharity = None,
    personalAllowance = None,
    reducedPersonalAllowance = None,
    marriageAllowanceTransfer = None,
    totalAllowancesAndDeductions = 12570
  )

  private val incomeTax = IncomeTax(
    basicRateLimitExtension = None,
    payPensionsAndProfit = Some(TaxBands(Seq(TaxBand(TaxBandName.`basic-rate`, 20, 4430, 886)))),
    property = Some(TaxBands(Seq(TaxBand(TaxBandName.`higher-rate`, 40, 100, 40)))),
    savingsInterestFromBanksBuildingSocietiesAndSecurities = None,
    dividendsFromCompanies = None,
    redundancyLumpSumsAndCompensation = None,
    gainsOnLifeInsurancePoliciesWithTaxPaid = None,
    totalChargedTaxableIncome = 4430,
    incomeTaxDueAfterAllowancesAndReliefs = 886,
    totalTaxableTransitionProfit = None,
    taxDueOnTransitionProfit = None,
    totalIncomeTaxDueAfterAllowancesAndReliefs = None,
    taxReductions = Some(
      TaxReductions(
        deficiencyRelief = Some(10),
        topSlicingRelief = None,
        ventureCapitalTrustRelief = None,
        enterpriseInvestmentSchemeRelief = None,
        seedEnterpriseInvestmentSchemeRelief = None,
        communityInvestmentTaxRelief = None,
        maintenanceAndAlimonyPaid = None,
        marriageAllowanceTransferDetails = None,
        reliefForFinanceCosts = None,
        reliefForLoanInterestFromInvestments = None,
        basicRateDifferenceTaxReduction = None,
        foreignTaxCreditRelief = None,
        reliefClaimedOnQualifyingDistribution = None,
        notionalTaxFromGainsOnLifePolicies = None,
        incomeTaxDueAfterTaxReductions = None
      )),
    taxChargesAndAdjustments = Some(
      TaxChargesAndAdjustments(
        giftAid = None,
        basicRateDifferenceTaxCharge = None,
        pensionSavingsTaxCharges = None,
        statePensionLumpSum = None,
        highIncomeChildBenefitCharge = None,
        winterFuelPaymentCharge = Some(300),
        underpaidTaxForEarlierYears = None
      )),
    incomeTaxLiability = None
  )

  private val taxCalculation = TaxCalculation(
    incomeReceived = incomeReceived,
    allowancesAndDeductions = allowancesAndDeductions,
    totalTaxableIncomeDue = 4430,
    incomeTax = incomeTax,
    nics = Some(Nics(Some(50), None, Some(Class2Nics(50)))),
    studentLoanRepayments = Some(Seq(StudentLoanRepayment(PlanType.plan1, BigDecimal("25.5")))),
    annuityAndRoyaltyPayments = Some(AnnuityAndRoyaltyPayments(100, 20, 20)),
    taxAndNicsCharged = Some(TaxAndNicsCharged(Some(936), None, None, None)),
    taxDeducted = Some(
      TaxDeducted(
        payeTax = None,
        stateBenefits = None,
        cisAndTradingIncome = None,
        partnerships = None,
        ukLandAndProperty = None,
        foreignIncome = Some(15),
        interestReceivedFromUkBanksAndBuildingSocieties = None,
        voidIsas = None,
        otherIncome = None,
        underpaidTaxIncludedInLaterTaxCode = None,
        totalTaxDeducted = None
      )),
    incomeTaxOverpaid = Some(1),
    incomeTaxAndClass2NicsDue = None,
    incomeTaxAndClass4NicsDue = None,
    incomeTaxClass2AndClass4NicsDue = None,
    totalIncomeTaxDue = None,
    capitalGainsTax = Some(
      CapitalGainsTax(
        businessAssetDisposalAndInvestorsRelief = None,
        residentialProperty = None,
        otherGains = None,
        taxableCapitalGains = None,
        cgtAmount = Some(5),
        cgtAdjustment = None,
        cgtDue = None,
        foreignTaxCreditReliefOnCapitalGains = None,
        cgtLiability = None,
        taxOnCapitalGainsAlreadyPaid = None,
        totalCgtDue = None,
        cgtOverpaid = None
      )),
    incomeTaxCgtAndClass2NicsDue = Some(2),
    incomeTaxCgtAndClass4NicsDue = None,
    incomeTaxCgtClass2AndClass4NicsDue = None,
    incomeTaxAndCgtDue = None,
    taxAlreadyRefundedInTheYear = None,
    totalTaxOverpaid = Some(3),
    totalTaxAndNicsDue = Some(4),
    totalTaxDue = Some(6)
  )

  private val messages = Some(Messages(Some(Seq(Message("C22202", "Some message")))))

  val def1Model: Def1_RetrieveTaxLiabilitySummaryResponse =
    v9.retrieveTaxLiabilitySummary.def1.Def1ModelFixture.def1Model

  val def2Model: Def2_RetrieveTaxLiabilitySummaryResponse =
    Def2_RetrieveTaxLiabilitySummaryResponse(metadata.copy(taxYear = TaxYear.fromMtd("2027-28")), Some(taxCalculation), messages)

}
