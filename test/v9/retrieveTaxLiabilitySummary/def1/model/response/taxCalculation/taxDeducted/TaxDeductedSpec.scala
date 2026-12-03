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

package v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.taxDeducted

import api.utils.UnitSpec
import play.api.libs.json.*

class TaxDeductedSpec extends UnitSpec {

  private val model = TaxDeducted(
    payeTax = Some(PayeTax(Some(BigDecimal("100.5")), Some(20), Some(BigDecimal("80.5")))),
    stateBenefits = None,
    cisAndTradingIncome = None,
    partnerships = None,
    ukLandAndProperty = None,
    foreignIncome = Some(15),
    interestReceivedFromUkBanksAndBuildingSocieties = None,
    voidIsas = Some(5),
    otherIncome = Some(7),
    underpaidTaxIncludedInLaterTaxCode = Some(3),
    totalTaxDeducted = Some(200)
  )

  private val downstreamJson = Json.parse("""{
        |  "taxDeductedFromAllEmploymentsAndUkPensionsAndStateBenefits": 100.5,
        |  "saUnderpaymentsCodedOut": 20,
        |  "balanceOfPayeTax": 80.5,
        |  "specialWithholdingTaxOrUkTaxPaid": 15,
        |  "voidISAs": 5,
        |  "taxPaidOther": 7,
        |  "underpaidTaxAdjustedInLaterTaxYear": 3,
        |  "totalTaxDeducted": 200
        |}""".stripMargin)

  private val mtdJson = Json.parse("""{
        |  "payeTax": {"fromAllEmploymentsUkPensionsAndStateBenefits": 100.5, "saUnderpaymentsCodedOut": 20, "balanceOfPayeTax": 80.5},
        |  "foreignIncome": 15,
        |  "voidIsas": 5,
        |  "otherIncome": 7,
        |  "underpaidTaxIncludedInLaterTaxCode": 3,
        |  "totalTaxDeducted": 200
        |}""".stripMargin)

  "TaxDeducted" must {
    "read the flattened downstream fields into the model" in {
      TaxDeducted.reads.reads(downstreamJson).get.shouldBe(model)
    }

    "write the model to the public structure" in {
      Json.toJson(model).shouldBe(mtdJson)
    }

    "map flattened downstream fields into the public structure, renaming where needed" in {
      Json.toJson(TaxDeducted.reads.reads(downstreamJson).get).shouldBe(mtdJson)
    }

    "produce an empty model when no fields are returned downstream" in {
      TaxDeducted.reads.reads(Json.obj()).get.shouldBe(TaxDeducted.empty)
    }

    "omit empty PAYE tax while retaining other deductions" in {
      TaxDeducted.reads
        .reads(Json.obj("totalTaxDeducted" -> 5))
        .get
        .shouldBe(
          TaxDeducted.empty.copy(totalTaxDeducted = Some(5))
        )
    }

    "retain a zero PAYE amount and reject an invalid amount" in {
      TaxDeducted.reads
        .reads(Json.obj("balanceOfPayeTax" -> 0))
        .get
        .shouldBe(
          TaxDeducted.empty.copy(payeTax = Some(PayeTax.empty.copy(balanceOfPayeTax = Some(0))))
        )
      TaxDeducted.reads.reads(Json.obj("balanceOfPayeTax" -> "invalid")).isError.shouldBe(true)
    }
  }

}
