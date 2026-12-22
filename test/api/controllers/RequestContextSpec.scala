/*
 * Copyright 2024 HM Revenue & Customs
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

import api.utils.{MockIdGenerator, UnitSpec}
import play.api.mvc.RequestHeader
import play.api.test.FakeRequest
import uk.gov.hmrc.http.HeaderCarrier

class RequestContextSpec extends UnitSpec with MockIdGenerator {

  private val endpointLogContext = EndpointLogContext("controllerName", "endpointName")

  private implicit val hc: HeaderCarrier      = HeaderCarrier()
  private implicit val request: RequestHeader = FakeRequest()

  private val expectedCorrelationId = "1234567890"

  "from" should {
    "return a RequestContext" in {
      MockedIdGenerator.generateCorrelationId.returns(expectedCorrelationId).anyNumberOfTimes()

      val result = RequestContext.from(mockIdGenerator, endpointLogContext)
      result shouldBe RequestContext(hc, expectedCorrelationId, endpointLogContext)
    }

    "use the correlation ID already attached to the request" in {
      val requestWithId = FakeRequest().addAttr(RequestContext.CorrelationIdKey, expectedCorrelationId)
      val result        = RequestContext.from(mockIdGenerator, endpointLogContext)(hc, requestWithId)
      result shouldBe RequestContext(hc, expectedCorrelationId, endpointLogContext)
    }
  }

  "fromParts" should {
    "return a RequestContext" in {
      val result = RequestContext.fromParts(hc, "12345", endpointLogContext)
      result shouldBe RequestContext(hc, "12345", endpointLogContext)
    }
  }

  "withCorrelationId" should {
    "return a copy of the RequestContext with the new correlation ID" in {
      MockedIdGenerator.generateCorrelationId.returns("some-correlation-id").anyNumberOfTimes()
      val requestContext = RequestContext.from(mockIdGenerator, endpointLogContext)

      val result = requestContext.withCorrelationId("new-correlation-id")
      result shouldBe RequestContext(hc, "new-correlation-id", endpointLogContext)
    }
  }

}
