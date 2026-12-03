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

package v9.retrieveTaxLiabilitySummary.def2.model.response.taxCalculation.nics

import api.utils.UnitSpec
import play.api.libs.json.Json

class NicsSpec extends UnitSpec {

  private val model = Nics(
    totalClass2AndClass4NicsDue = Some(BigDecimal("450.25")),
    class4Nics = Some(Class4Nics(BigDecimal("300.25"), Seq(Nic4Band(6, 5000, 300)))),
    class2Nics = Some(Class2Nics(150))
  )

  private val json = Json.parse("""{
    |  "totalClass2AndClass4NicsDue": 450.25,
    |  "class4Nics": {
    |    "totalClass4NicsDue": 300.25,
    |    "nic4Bands": [
    |      {"rate": 6.0, "income": 5000, "amount": 300.00}
    |    ]
    |  },
    |  "class2Nics": {
    |    "totalClass2NicsDue": 150.00
    |  }
    |}""".stripMargin)

  "Nics" must {
    "read the nested Class 2 and Class 4 NICs" in {
      json.as[Nics].shouldBe(model)
    }

    "write the nested Class 2 and Class 4 NICs" in {
      Json.toJson(model).shouldBe(json)
    }

    "round trip the JSON" in {
      Json.toJson(json.as[Nics]).shouldBe(json)
    }
  }

}
