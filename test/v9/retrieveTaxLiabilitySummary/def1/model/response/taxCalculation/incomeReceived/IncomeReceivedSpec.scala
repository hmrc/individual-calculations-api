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

package v9.retrieveTaxLiabilitySummary.def1.model.response.taxCalculation.incomeReceived

import api.utils.UnitSpec
import play.api.libs.json.Json

class IncomeReceivedSpec extends UnitSpec {

  "IncomeReceived" must {
    "map downstream income fields into the public structure" in {
      val downstreamJson = Json.parse("""{
        |  "payFromAllEmployments": 12000.50,
        |  "benefitsAndExpensesReceived": 300.25,
        |  "allowableExpenses": 50.25,
        |  "totalFromAllEmployments": 12250,
        |  "selfEmploymentProfit": 4000,
        |  "interestFromUKBanks": 250,
        |  "dividendsFromUKCompanies": 500,
        |  "totalIncomeReceived": 17000
        |}""".stripMargin)

      Json
        .toJson(downstreamJson.as[IncomeReceived])
        .shouldBe(Json.parse("""{
        |  "employments": {
        |    "payFromAllEmployments": 12000.50,
        |    "benefitsAndExpensesReceived": 300.25,
        |    "allowableExpenses": 50.25,
        |    "totalFromAllEmployments": 12250
        |  },
        |  "profitFromSelfEmployment": 4000,
        |  "interestFromUkBanksBuildingSocietiesAndSecurities": 250,
        |  "dividendsFromUkCompanies": 500,
        |  "totalIncomeReceived": 17000
        |}""".stripMargin))
    }

    "omit optional fields that are absent downstream" in {
      val downstreamJson = Json.parse("""{"totalIncomeReceived": 0}""")

      Json
        .toJson(downstreamJson.as[IncomeReceived])
        .shouldBe(Json.parse("""{
        |  "totalIncomeReceived": 0
        |}""".stripMargin))
    }
  }

}
