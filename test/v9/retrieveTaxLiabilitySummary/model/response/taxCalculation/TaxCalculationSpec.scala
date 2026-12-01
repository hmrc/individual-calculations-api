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

package v9.retrieveTaxLiabilitySummary.model.response.taxCalculation

import api.utils.UnitSpec
import play.api.libs.json.*
import v9.retrieveTaxLiabilitySummary.model.response.taxCalculation.incomeTax.PropertyIncomeTax

class TaxCalculationSpec extends UnitSpec {

  private val requiredData = Json.obj(
    "totalIncomeReceived"                   -> 0,
    "totalAllowancesAndDeductions"          -> 0,
    "totalTaxableIncomeDue"                 -> 0,
    "totalChargedTaxableIncome"             -> 0,
    "incomeTaxDueAfterAllowancesAndReliefs" -> 0
  )

  private val reads = TaxCalculation.reads(PropertyIncomeTax.Read)

  "TaxCalculation" must {
    "omit optional fields and groups when absent downstream" in {
      val result = reads.reads(requiredData).get

      result.nics.shouldBe(None)
      result.taxAndNicsCharged.shouldBe(None)
      result.taxDeducted.shouldBe(None)
      result.capitalGainsTax.shouldBe(None)
      result.totalTaxDue.shouldBe(None)
    }

    Seq(
      "totalIncomeReceived",
      "totalAllowancesAndDeductions",
      "totalTaxableIncomeDue",
      "totalChargedTaxableIncome",
      "incomeTaxDueAfterAllowancesAndReliefs"
    ).foreach { field =>
      s"reject a missing required field $field" in {
        reads.reads(requiredData - field).isError.shouldBe(true)
      }
    }

    "retain a zero value in an optional flattened group" in {
      val result = reads.reads(requiredData + ("capitalGainsTax" -> JsNumber(0))).get
      result.capitalGainsTax.flatMap(_.cgtAmount).shouldBe(Some(BigDecimal(0)))
    }

    "treat null optional fields as absent" in {
      val result = reads.reads(requiredData + ("totalTaxDue" -> JsNull)).get
      result.totalTaxDue.shouldBe(None)
    }

    "reject an invalid optional field" in {
      reads.reads(requiredData + ("totalTaxDue" -> JsString("invalid"))).isError.shouldBe(true)
    }

    "reject an invalid field in a flattened optional group" in {
      reads.reads(requiredData + ("capitalGainsTax" -> JsString("invalid"))).isError.shouldBe(true)
    }
  }

}
