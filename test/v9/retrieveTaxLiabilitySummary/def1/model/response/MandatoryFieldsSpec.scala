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

package v9.retrieveTaxLiabilitySummary.def1.model.response

import api.models.utils.JsonErrorValidators
import api.utils.UnitSpec
import play.api.libs.json.Json
import v9.retrieveTaxLiabilitySummary.def1.model.response.messages.Message
import v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.annuityAndRoyaltyPayments.AnnuityAndRoyaltyPayments
import v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.capitalGainsTax.{
  BusinessAssetDisposalAndInvestorsRelief,
  CgtTaxBand,
  CgtTaxBands
}
import v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.incomeTax.*
import v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.nics.{Class2Nics, Class4Nics, Nic4Band}
import v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.studentLoanRepayments.StudentLoanRepayment

class MandatoryFieldsSpec extends UnitSpec with JsonErrorValidators {

  "Message" when {
    "Message" when { testMandatoryJsonFields[Message](Json.obj("id" -> "C22202", "text" -> "message")) }
  }

  "Income tax bands" when {
    "TaxBand" when { testMandatoryJsonFields[TaxBand](Json.obj("name" -> "BRT", "rate" -> 20, "income" -> 100, "taxAmount" -> 20)) }
    "TaxBands" when { testMandatoryJsonFields[TaxBands](Json.obj("taxBands" -> Json.arr())) }
  }

  "Capital gains" when {
    "BusinessAssetDisposalAndInvestorsRelief" when {
      testMandatoryJsonFields[BusinessAssetDisposalAndInvestorsRelief](Json.obj("taxableGains" -> 100, "rate" -> 10, "taxAmount" -> 10))
    }
    "CgtTaxBand" when { testMandatoryJsonFields[CgtTaxBand](Json.obj("name" -> "lowerRate", "rate" -> 10, "income" -> 100, "taxAmount" -> 10)) }
    "CgtTaxBands" when { testMandatoryJsonFields[CgtTaxBands](Json.obj("cgtTaxBands" -> Json.arr())) }
  }

  "Nested tax adjustments" when {
    "GiftAid" when { testMandatoryJsonFields[GiftAid](Json.obj("incomeTaxDueOnGiftAidPayments" -> 20, "rate" -> 20, "grossGiftAidPayments" -> 100)) }
    "MarriageAllowanceTransferDetails" when {
      testMandatoryJsonFields[MarriageAllowanceTransferDetails](Json.obj("amount" -> 100, "rate" -> 20, "marriageAllowanceRelief" -> 20))
    }
    "PensionSavingsTaxCharges" when {
      testMandatoryJsonFields[PensionSavingsTaxCharges](
        Json.obj("totalPensionSavingsCharges" -> 100, "totalTaxPaid" -> 20, "grossPensionCharges" -> 120))
    }
    "ReliefForFinanceCosts" when {
      testMandatoryJsonFields[ReliefForFinanceCosts](Json.obj("amount" -> 100, "rate" -> 20, "totalResidentialFinanceCostsRelief" -> 20))
    }
    "ReliefForLoanInterestFromInvestments" when {
      testMandatoryJsonFields[ReliefForLoanInterestFromInvestments](
        Json.obj("amount" -> 100, "rate" -> 20, "loanInterestFromInvestmentsRelief" -> 20))
    }
    "StatePensionLumpSum" when {
      testMandatoryJsonFields[StatePensionLumpSum](Json.obj("amount" -> 100, "rate" -> 20, "statePensionLumpSumCharges" -> 20))
    }
  }

  "National insurance" when {
    "Class2Nics" when { testMandatoryJsonFields[Class2Nics](Json.obj("totalClass2NicsDue" -> 100)) }
    "Class4Nics" when { testMandatoryJsonFields[Class4Nics](Json.obj("totalClass4NicsDue" -> 100, "nic4Bands" -> Json.arr())) }
    "Nic4Band" when { testMandatoryJsonFields[Nic4Band](Json.obj("rate" -> 20, "income" -> 100, "amount" -> 20)) }
  }

  "Student loan repayments" when {
    "StudentLoanRepayment" when { testMandatoryJsonFields[StudentLoanRepayment](Json.obj("planType" -> "01", "amount" -> 100)) }
  }

  "Annuity and royalty payments" when {
    "AnnuityAndRoyaltyPayments" when {
      testMandatoryJsonFields[AnnuityAndRoyaltyPayments](Json.obj("amount" -> 100, "rate" -> 20, "taxDueOnAnnuityAndRoyaltyPayments" -> 20))
    }
  }

}
