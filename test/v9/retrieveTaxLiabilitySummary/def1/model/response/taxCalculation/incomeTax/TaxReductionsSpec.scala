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

import api.utils.UnitSpec
import play.api.libs.json.*

class TaxReductionsSpec extends UnitSpec {

  private val marriageAllowance  = """{"amount": 1260, "rate": 20, "marriageAllowanceRelief": 252}"""
  private val loanInterestRelief = """{"amount": 100, "rate": 20, "loanInterestFromInvestmentsRelief": 20}"""

  private val model = TaxReductions(
    deficiencyRelief = Some(BigDecimal("10.25")),
    topSlicingRelief = None,
    ventureCapitalTrustRelief = None,
    enterpriseInvestmentSchemeRelief = None,
    seedEnterpriseInvestmentSchemeRelief = None,
    communityInvestmentTaxRelief = None,
    maintenanceAndAlimonyPaid = None,
    marriageAllowanceTransferDetails = Some(MarriageAllowanceTransferDetails(1260, 20, 252)),
    reliefForFinanceCosts = None,
    reliefForLoanInterestFromInvestments = Some(ReliefForLoanInterestFromInvestments(100, 20, 20)),
    basicRateDifferenceTaxReduction = None,
    foreignTaxCreditRelief = None,
    reliefClaimedOnQualifyingDistribution = None,
    notionalTaxFromGainsOnLifePolicies = None,
    incomeTaxDueAfterTaxReductions = Some(BigDecimal("900.50"))
  )

  private val downstreamJson = Json.parse(s"""{
        |  "deficiencyRelief": 10.25,
        |  "marriageAllowanceTransferDetails": $marriageAllowance,
        |  "reliefForLoanInterestFromInvestments": $loanInterestRelief,
        |  "incomeTaxDueAfterTaxDeductions": 900.50
        |}""".stripMargin)

  private val mtdJson = Json.parse(s"""{
        |  "deficiencyRelief": 10.25,
        |  "marriageAllowanceTransferDetails": $marriageAllowance,
        |  "reliefForLoanInterestFromInvestments": $loanInterestRelief,
        |  "incomeTaxDueAfterTaxReductions": 900.50
        |}""".stripMargin)

  "TaxReductions" must {
    "read the flattened downstream fields into the model" in {
      TaxReductions.reads.reads(downstreamJson).get.shouldBe(model)
    }

    "write the model to the public structure" in {
      Json.toJson(model).shouldBe(mtdJson)
    }

    "map flattened downstream fields into the public structure, renaming where needed" in {
      Json.toJson(TaxReductions.reads.reads(downstreamJson).get).shouldBe(mtdJson)
    }

    "produce an empty model when no tax reduction fields are returned downstream" in {
      TaxReductions.reads.reads(Json.obj()).get.shouldBe(TaxReductions.empty)
    }
  }

}
