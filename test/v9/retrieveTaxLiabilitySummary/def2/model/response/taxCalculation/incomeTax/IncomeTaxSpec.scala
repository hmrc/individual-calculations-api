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

class IncomeTaxSpec extends UnitSpec {

  private val downstreamJson = Json.parse("""{
    |  "payPensionsProfit": {"taxBands": [{"name": "BRT", "rate": 20, "income": 37700, "taxAmount": 7540}]},
    |  "property": {"taxBands": [{"name": "HRT", "rate": 40, "income": 1000, "taxAmount": 400}]},
    |  "savingsAndGains": {"taxBands": [{"name": "SSR", "rate": 0, "income": 5000, "taxAmount": 0}]},
    |  "dividends": {"taxBands": [{"name": "ART", "rate": 39.35, "income": 100, "taxAmount": 39.35}]},
    |  "redundancyAndLumpSumsAndCompensation": {"taxBands": [{"name": "BRT", "rate": 20, "income": 100, "taxAmount": 20}]},
    |  "gainsOnLifePolicies": {"taxBands": [{"name": "BRT", "rate": 20, "income": 100, "taxAmount": 20}]},
    |  "totalChargedTaxableIncome": 40000,
    |  "incomeTaxDueAfterAllowancesAndReliefs": 8000.50,
    |  "incomeTaxLiability": 8100
    |}""".stripMargin)

  "IncomeTax" must {
    "map downstream sections to the public names, including property when requested" in {
      val result = Json.toJson(IncomeTax.reads.reads(downstreamJson).get)

      (result \ "payPensionsAndProfit" \ "taxBands" \ 0 \ "name").as[String].shouldBe("basic-rate")
      (result \ "property" \ "taxBands" \ 0 \ "name").as[String].shouldBe("higher-rate")
      (result \ "savingsInterestFromBanksBuildingSocietiesAndSecurities" \ "taxBands" \ 0 \ "name").as[String].shouldBe("savings-starter-rate")
      (result \ "dividendsFromCompanies" \ "taxBands" \ 0 \ "name").as[String].shouldBe("additional-rate")
      (result \ "redundancyLumpSumsAndCompensation").isDefined.shouldBe(true)
      (result \ "gainsOnLifeInsurancePoliciesWithTaxPaid").isDefined.shouldBe(true)
      (result \ "totalChargedTaxableIncome").as[BigInt].shouldBe(BigInt(40000))
      (result \ "incomeTaxLiability").as[BigDecimal].shouldBe(BigDecimal(8100))
    }

    "fail when a required field is missing" in {
      IncomeTax.reads.reads(Json.obj("totalChargedTaxableIncome" -> 1)).isError.shouldBe(true)
    }

    "omit an empty basic rate limit extension" in {
      val json = Json.obj(
        "basicRateLimitExtension"               -> Json.obj(),
        "totalChargedTaxableIncome"             -> 1,
        "incomeTaxDueAfterAllowancesAndReliefs" -> 1
      )
      IncomeTax.reads.reads(json).get.basicRateLimitExtension.shouldBe(None)
    }

    "reject invalid data in a basic rate limit extension" in {
      val json = Json.obj(
        "basicRateLimitExtension"               -> Json.obj("extendedBasicRateBand" -> "invalid"),
        "totalChargedTaxableIncome"             -> 1,
        "incomeTaxDueAfterAllowancesAndReliefs" -> 1
      )
      IncomeTax.reads.reads(json).isError.shouldBe(true)
    }
  }

}
