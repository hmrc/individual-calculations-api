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

package v9.retrieveTaxLiabilitySummary.model.response.taxCalculation.incomeTax

import play.api.libs.functional.syntax.*
import play.api.libs.json.*
import v9.retrieveTaxLiabilitySummary.model.response.NonEmpty

case class BasicRateLimitExtension(extendedBasicRateLimit: Option[BigDecimal], pensionPayments: Option[BigDecimal], giftAidPayments: Option[BigInt])

object BasicRateLimitExtension {

  implicit val writes: OWrites[BasicRateLimitExtension] = Json.writes[BasicRateLimitExtension]

  implicit val reads: Reads[BasicRateLimitExtension] = (
    (JsPath \ "basicRateLimitExtension" \ "extendedBasicRateBand").readNullable[BigDecimal] and
      (JsPath \ "basicRateLimitExtension" \ "pensionContributions").readNullable[BigDecimal] and
      (JsPath \ "basicRateLimitExtension" \ "giftAidPayments").readNullable[BigInt]
  )(BasicRateLimitExtension.apply)

  val optionalReads: Reads[Option[BasicRateLimitExtension]] = reads.map(NonEmpty(_))

}
