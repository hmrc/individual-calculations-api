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

package v8.retrieveCalculation.def4.model.response.metadata

import api.models.domain.TaxYear
import api.models.utils.JsonErrorValidators
import api.utils.UnitSpec
import play.api.libs.json.{JsError, JsObject, JsString, JsValue, Json, JsError as PlayJsError}

class MetadataSpec extends UnitSpec with JsonErrorValidators {

  private val downstreamJson: JsValue = Json.parse(
    """
      |{
      |  "calculationId": "calcId",
      |  "taxYear": 2027,
      |  "requestedBy": "customer",
      |  "requestedTimestamp": "requested timestamp",
      |  "calculationReason": "customerRequest",
      |  "calculationTimestamp": "calc timestamp",
      |  "calculationType": "IY",
      |  "finalisationTimestamp": "final timestamp",
      |  "confirmationTimestamp": "conf timestamp",
      |  "periodFrom": "from",
      |  "periodTo": "to"
      |}
    """.stripMargin
  )

  private val mtdJson: JsValue = Json.parse(
    """
      |{
      |  "calculationId": "calcId",
      |  "taxYear": "2026-27",
      |  "requestedBy": "customer",
      |  "requestedTimestamp": "requested timestamp",
      |  "calculationReason": "customer-request",
      |  "calculationTimestamp": "calc timestamp",
      |  "calculationType": "in-year",
      |  "finalisationTimestamp": "final timestamp",
      |  "confirmationTimestamp": "conf timestamp",
      |  "periodFrom": "from",
      |  "periodTo": "to"
      |}
    """.stripMargin
  )

  private val model: Metadata = Metadata(
    calculationId = "calcId",
    taxYear = TaxYear.fromDownstream("2027"),
    requestedBy = "customer",
    requestedTimestamp = Some("requested timestamp"),
    calculationReason = Some(CalculationReason.`customer-request`),
    calculationTimestamp = Some("calc timestamp"),
    calculationType = Def4_CalculationType.`in-year`,
    finalisationTimestamp = Some("final timestamp"),
    confirmationTimestamp = Some("conf timestamp"),
    periodFrom = "from",
    periodTo = "to"
  )

  "reads" when {
    "passed valid JSON with all fields populated" should {
      "return the correct model" in {
        downstreamJson.as[Metadata] shouldBe model
      }
    }

    "an unsupported calculationReason is populated" should {
      "return model with calculationReason as None" in {
        downstreamJson.update("/calculationReason", JsString("unsupportedReason")).as[Metadata] shouldBe
          model.copy(calculationReason = None)
      }
    }

    "JSON is empty" should {
      "return a JsError" in {
        JsObject.empty.validate[Metadata] shouldBe a[PlayJsError]
      }
    }
  }

  testAllMandatoryJsonFieldsExcept[Metadata](downstreamJson)(
    "requestedTimestamp",
    "calculationTimestamp",
    "finalisationTimestamp",
    "confirmationTimestamp"
  )

  "writes" should {
    "work" in {
      Json.toJson(model) shouldBe mtdJson
    }
  }

}
