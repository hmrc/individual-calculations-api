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
import play.api.libs.json.Json

class BasicRateLimitExtensionSpec extends UnitSpec {

  "BasicRateLimitExtension" must {
    "map the downstream extension fields to public names" in {
      val downstreamJson = Json.parse("""{
        |  "basicRateLimitExtension": {
        |    "extendedBasicRateBand": 50000.25,
        |    "pensionContributions": 1200.50,
        |    "giftAidPayments": 600
        |  }
        |}""".stripMargin)

      Json
        .toJson((downstreamJson \ "basicRateLimitExtension").as[BasicRateLimitExtension])
        .shouldBe(Json.parse("""{
        |  "extendedBasicRateLimit": 50000.25,
        |  "pensionPayments": 1200.50,
        |  "giftAidPayments": 600
        |}""".stripMargin))
    }
  }

}
