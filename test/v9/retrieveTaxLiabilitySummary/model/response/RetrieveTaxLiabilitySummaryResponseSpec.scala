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

package v9.retrieveTaxLiabilitySummary.model.response

import api.utils.UnitSpec
import play.api.libs.json.*
import v9.retrieveTaxLiabilitySummary.def1.Def1_RetrieveTaxLiabilitySummaryFixtures.*
import v9.retrieveTaxLiabilitySummary.def2.Def2_RetrieveTaxLiabilitySummaryFixtures.*

class RetrieveTaxLiabilitySummaryResponseSpec extends UnitSpec {

  "Def2_RetrieveTaxLiabilitySummaryResponse" must {
    "map the downstream response to the MTD response, including property" in {
      Json.toJson(def2DownstreamJson.as[Def2_RetrieveTaxLiabilitySummaryResponse]).shouldBe(def2MtdJson)
    }

    "read the expected model from downstream JSON" in {
      def2DownstreamJson.as[Def2_RetrieveTaxLiabilitySummaryResponse].shouldBe(def2Model)
    }

    "write the expected MTD JSON from the model" in {
      Json.toJson(def2Model).shouldBe(def2MtdJson)
    }

    "write via the sealed trait" in {
      Json.toJson[RetrieveTaxLiabilitySummaryResponse](def2Model).shouldBe(def2MtdJson)
    }

    "omit taxCalculation and messages when absent downstream" in {
      val downstreamMetadataOnly = Json.obj("metadata" -> (def2DownstreamJson \ "metadata").get)
      val mtdMetadataOnly        = Json.obj("metadata" -> (def2MtdJson \ "metadata").get)
      val expectedModel          = def2Model.copy(taxCalculation = None, messages = None)

      downstreamMetadataOnly.as[Def2_RetrieveTaxLiabilitySummaryResponse].shouldBe(expectedModel)
      Json.toJson(expectedModel).shouldBe(mtdMetadataOnly)
    }

    "fail when metadata is missing" in {
      Json.obj().validate[Def2_RetrieveTaxLiabilitySummaryResponse].isError.shouldBe(true)
    }
  }

  "Def1_RetrieveTaxLiabilitySummaryResponse" must {
    "map the downstream response to the MTD response without property" in {
      Json.toJson(def1DownstreamJson.as[Def1_RetrieveTaxLiabilitySummaryResponse]).shouldBe(def1MtdJson)
    }

    "read the expected model from downstream JSON" in {
      def1DownstreamJson.as[Def1_RetrieveTaxLiabilitySummaryResponse].shouldBe(def1Model)
    }

    "write the expected MTD JSON from the model" in {
      Json.toJson(def1Model).shouldBe(def1MtdJson)
    }

    "write via the sealed trait" in {
      Json.toJson[RetrieveTaxLiabilitySummaryResponse](def1Model).shouldBe(def1MtdJson)
    }
  }

}
