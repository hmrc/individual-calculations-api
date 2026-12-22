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

package api.controllers

import api.controllers.ResultHeaders.withStandardApiHeaders
import api.utils.UnitSpec
import play.api.mvc.Results.Ok

class ResultHeadersSpec extends UnitSpec {

  "withStandardApiHeaders" should {
    "add the correlation ID and content type options while preserving existing headers" in {
      val result = Ok.withHeaders("Existing-Header" -> "value").withStandardApiHeaders("correlation-id")

      result.header.headers.get("Existing-Header") shouldBe Some("value")
      result.header.headers.get("X-CorrelationId") shouldBe Some("correlation-id")
      result.header.headers.get("X-Content-Type-Options") shouldBe Some("nosniff")
    }
  }

}
