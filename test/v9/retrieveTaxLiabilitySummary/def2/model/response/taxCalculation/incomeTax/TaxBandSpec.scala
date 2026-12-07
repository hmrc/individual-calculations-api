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

import api.models.utils.JsonErrorValidators
import api.utils.UnitSpec
import play.api.libs.json.Json

class TaxBandSpec extends UnitSpec with JsonErrorValidators {

  "TaxBand mandatory fields" when {
    testMandatoryJsonFields[TaxBand](Json.obj("name" -> "BRT", "rate" -> 20, "income" -> 100, "taxAmount" -> 20))
  }

  "TaxBand" must {
    "map a downstream tax-band code to the public representation" in {
      val downstreamJson = Json.parse("""{
        |  "name": "SSR",
        |  "rate": 20.0,
        |  "income": 5000,
        |  "taxAmount": 1000.00
        |}""".stripMargin)

      Json
        .toJson(downstreamJson.as[TaxBand])
        .shouldBe(Json.parse("""{
        |  "name": "savings-starter-rate",
        |  "rate": 20.0,
        |  "income": 5000,
        |  "taxAmount": 1000.00
        |}""".stripMargin))
    }
  }

}
