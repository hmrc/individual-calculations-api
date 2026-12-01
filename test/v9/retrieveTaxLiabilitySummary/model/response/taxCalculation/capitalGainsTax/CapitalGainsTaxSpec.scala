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

package v9.retrieveTaxLiabilitySummary.model.response.taxCalculation.capitalGainsTax

import api.utils.UnitSpec
import play.api.libs.json.*

class CapitalGainsTaxSpec extends UnitSpec {

  private val businessAssetsDisposalAndInvestorsRelief = """{"taxableGains": 1000, "rate": 10, "taxAmount": 100}"""

  "CapitalGainsTax" must {
    "map downstream capital gains fields to the public 'cgt' names and band names" in {
      val downstreamJson = Json.parse(s"""{
        |  "businessAssetsDisposalAndInvestorsRelief": $businessAssetsDisposalAndInvestorsRelief,
        |  "residentialProperty": {"cgtTaxBands": [{"name": "lowerRate", "rate": 18, "income": 500.5, "taxAmount": 90.09}]},
        |  "otherGains": {"cgtTaxBands": [{"name": "higherRate", "rate": 24, "income": 100, "taxAmount": 24}]},
        |  "taxableCapitalGains": 1600.5,
        |  "capitalGainsTax": 214.09,
        |  "capitalGainsTaxAdjustment": -5,
        |  "capitalGainsTaxDue": 209.09,
        |  "capitalGainsTaxLiability": 209.09,
        |  "totalCapitalGainsTaxDue": 209.09,
        |  "capitalGainsTaxOverpaid": 1
        |}""".stripMargin)

      Json
        .toJson(CapitalGainsTax.optionalReads.reads(downstreamJson).get)
        .shouldBe(Json.parse(s"""{
        |  "businessAssetDisposalAndInvestorsRelief": $businessAssetsDisposalAndInvestorsRelief,
        |  "residentialProperty": {"cgtTaxBands": [{"name": "lower-rate", "rate": 18, "income": 500.5, "taxAmount": 90.09}]},
        |  "otherGains": {"cgtTaxBands": [{"name": "higher-rate", "rate": 24, "income": 100, "taxAmount": 24}]},
        |  "taxableCapitalGains": 1600.5,
        |  "cgtAmount": 214.09,
        |  "cgtAdjustment": -5,
        |  "cgtDue": 209.09,
        |  "cgtLiability": 209.09,
        |  "totalCgtDue": 209.09,
        |  "cgtOverpaid": 1
        |}""".stripMargin))
    }
  }

}
