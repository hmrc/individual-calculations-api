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

package v9.retrieveTaxLiabilitySummary.model.response.taxCalculation.taxDeducted

import play.api.libs.functional.syntax.*
import play.api.libs.json.*
import v9.retrieveTaxLiabilitySummary.model.response.NonEmpty

case class PayeTax(fromAllEmploymentsUkPensionsAndStateBenefits: Option[BigDecimal],
                   saUnderpaymentsCodedOut: Option[BigDecimal],
                   balanceOfPayeTax: Option[BigDecimal])

object PayeTax {

  implicit val writes: OWrites[PayeTax] = Json.writes[PayeTax]

  val optionalReads: Reads[Option[PayeTax]] = (
    (JsPath \ "taxDeductedFromAllEmploymentsAndUkPensionsAndStateBenefits").readNullable[BigDecimal] and
      (JsPath \ "saUnderpaymentsCodedOut").readNullable[BigDecimal] and
      (JsPath \ "balanceOfPayeTax").readNullable[BigDecimal]
  )(PayeTax.apply).map(NonEmpty(_))

}
