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

package v9.retrieveTaxLiabilitySummary.def2.model.response.taxCalculation.incomeTax

import api.utils.UnitSpec
import play.api.libs.json.*

class TaxChargesAndAdjustmentsSpec extends UnitSpec {

  private val giftAid             = """{"incomeTaxDueOnGiftAidPayments": 50.5, "rate": 20, "grossGiftAidPayments": 250}"""
  private val statePensionLumpSum = """{"amount": 1000, "rate": 20, "statePensionLumpSumCharges": 200}"""

  private val model = TaxChargesAndAdjustments(
    giftAid = Some(GiftAid(BigDecimal("50.5"), 20, 250)),
    basicRateDifferenceTaxCharge = Some(BigDecimal("12.5")),
    pensionSavingsTaxCharges = None,
    statePensionLumpSum = Some(StatePensionLumpSum(1000, 20, 200)),
    highIncomeChildBenefitCharge = None,
    winterFuelPaymentCharge = Some(300),
    underpaidTaxForEarlierYears = None
  )

  private val downstreamJson = Json.parse(s"""{
        |  "giftAid": $giftAid,
        |  "basicRateDifferenceTaxCharged": 12.5,
        |  "statePensionLumpSum": $statePensionLumpSum,
        |  "winterFuelPayments": 300
        |}""".stripMargin)

  private val mtdJson = Json.parse(s"""{
        |  "giftAid": $giftAid,
        |  "basicRateDifferenceTaxCharge": 12.5,
        |  "statePensionLumpSum": $statePensionLumpSum,
        |  "winterFuelPaymentCharge": 300
        |}""".stripMargin)

  "TaxChargesAndAdjustments" must {
    "read the flattened downstream fields into the model" in {
      TaxChargesAndAdjustments.reads.reads(downstreamJson).get.shouldBe(model)
    }

    "write the model to the public structure" in {
      Json.toJson(model).shouldBe(mtdJson)
    }

    "map flattened downstream fields into the public structure, renaming where needed" in {
      Json.toJson(TaxChargesAndAdjustments.reads.reads(downstreamJson).get).shouldBe(mtdJson)
    }

    "produce an empty model when no charge fields are returned downstream" in {
      TaxChargesAndAdjustments.reads.reads(Json.obj()).get.shouldBe(TaxChargesAndAdjustments.empty)
    }
  }

}
