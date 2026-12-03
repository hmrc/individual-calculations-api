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

package v9.retrieveTaxLiabilitySummary.def2

import play.api.libs.json.JsValue
import v9.retrieveTaxLiabilitySummary.RetrieveTaxLiabilitySummaryControllerISpecBase
import v9.retrieveTaxLiabilitySummary.RetrieveTaxLiabilitySummaryFixtures.{def2DownstreamJson, def2MtdJson}

class Def2_RetrieveTaxLiabilitySummaryControllerISpec extends RetrieveTaxLiabilitySummaryControllerISpecBase {
  override def exampleTaxYear: String      = "2027-28"
  override def downstreamResponse: JsValue = def2DownstreamJson
  override def mtdResponse: JsValue        = def2MtdJson
}
