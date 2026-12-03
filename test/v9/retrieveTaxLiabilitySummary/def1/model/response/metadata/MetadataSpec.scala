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

package v9.retrieveTaxLiabilitySummary.def1.model.response.metadata

import api.utils.UnitSpec
import api.models.utils.JsonErrorValidators
import play.api.libs.json.Json
import v9.retrieveTaxLiabilitySummary.def1.Def1_RetrieveTaxLiabilitySummaryFixtures.def1DownstreamJson

class MetadataSpec extends UnitSpec with JsonErrorValidators {

  "Metadata mandatory fields" when {
    testMandatoryJsonFields[Metadata]((def1DownstreamJson \ "metadata").get)
  }

  "Metadata" must {
    "map downstream metadata to the public format" in {
      val downstreamJson = Json.parse("""{
        |  "calculationId": "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c",
        |  "taxYear": 2027,
        |  "calculationReason": "customerRequest",
        |  "calculationTimestamp": "2027-05-14T09:35:15.094Z",
        |  "calculationType": "IF",
        |  "taxRegime": "UK",
        |  "uniqueTaxpayerReference": "1234567890"
        |}""".stripMargin)

      Json
        .toJson(downstreamJson.as[Metadata])
        .shouldBe(Json.parse("""{
        |  "calculationId": "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c",
        |  "taxYear": "2026-27",
        |  "calculationReason": "customer-request",
        |  "calculationTimestamp": "2027-05-14T09:35:15.094Z",
        |  "calculationType": "intent-to-finalise",
        |  "taxRegime": "uk",
        |  "uniqueTaxpayerReference": "1234567890"
        |}""".stripMargin))
    }
  }

}
