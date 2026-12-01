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

package v9.retrieveTaxLiabilitySummary.model.response.taxCalculation.taxAndNicsCharged

import api.utils.UnitSpec
import play.api.libs.json.*

class TaxAndNicsChargedSpec extends UnitSpec {

  private val model = TaxAndNicsCharged(Some(1), Some(2), Some(3), Some(4))

  private val downstreamJson = Json.parse("""{
        |  "incomeTaxAndClass2NicsCharged": 1,
        |  "incomeTaxAndClass4NicsCharged": 2,
        |  "incomeTaxAndClass2NicsAndClass4NicsCharged": 3,
        |  "incomeTaxDue": 4
        |}""".stripMargin)

  private val mtdJson = Json.parse("""{
        |  "incomeTaxAndClass2NicsDue": 1,
        |  "incomeTaxAndClass4NicsDue": 2,
        |  "incomeTaxClass2AndClass4NicsDue": 3,
        |  "incomeTaxDue": 4
        |}""".stripMargin)

  "TaxAndNicsCharged" must {
    "read the charged fields into the model" in {
      TaxAndNicsCharged.optionalReads.reads(downstreamJson).get.shouldBe(Some(model))
    }

    "write the model with the public due names" in {
      Json.toJson(model).shouldBe(mtdJson)
    }

    "map the downstream 'charged' fields to the public 'due' names" in {
      Json.toJson(TaxAndNicsCharged.optionalReads.reads(downstreamJson).get).shouldBe(mtdJson)
    }
  }

}
