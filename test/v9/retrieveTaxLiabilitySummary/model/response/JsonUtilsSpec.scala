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

class JsonUtilsSpec extends UnitSpec with JsonUtils {
  case class Example(amount: Option[BigDecimal])

  object Example {
    implicit val format: OFormat[Example] = Json.format[Example]
    val empty: Example                    = Example(None)
  }

  private val reads = (JsPath \ "example").readNullable[Example].mapEmptyModelToNone(Example.empty)

  "mapEmptyModelToNone" must {
    "omit absent, null and empty models" in {
      reads.reads(Json.obj()).get.shouldBe(None)
      reads.reads(Json.obj("example" -> JsNull)).get.shouldBe(None)
      reads.reads(Json.obj("example" -> Json.obj())).get.shouldBe(None)
    }

    "retain a model containing zero" in {
      reads.reads(Json.obj("example" -> Json.obj("amount" -> 0))).get.shouldBe(Some(Example(Some(0))))
    }

    "reject invalid data" in {
      reads.reads(Json.obj("example" -> Json.obj("amount" -> "invalid"))).isError.shouldBe(true)
    }
  }

}
