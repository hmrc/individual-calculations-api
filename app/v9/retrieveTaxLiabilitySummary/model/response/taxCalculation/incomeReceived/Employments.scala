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

package v9.retrieveTaxLiabilitySummary.model.response.taxCalculation.incomeReceived

import play.api.libs.json.*

case class Employments(payFromAllEmployments: Option[BigDecimal],
                       benefitsAndExpensesReceived: Option[BigDecimal],
                       allowableExpenses: Option[BigDecimal],
                       totalFromAllEmployments: Option[BigInt])

object Employments {

  implicit val writes: OWrites[Employments] = Json.writes[Employments]

  val optionalReads: Reads[Option[Employments]] = Reads { json =>
    for {
      payFromAllEmployments       <- (JsPath \ "payFromAllEmployments").readNullable[BigDecimal].reads(json)
      benefitsAndExpensesReceived <- (JsPath \ "benefitsAndExpensesReceived").readNullable[BigDecimal].reads(json)
      allowableExpenses           <- (JsPath \ "allowableExpenses").readNullable[BigDecimal].reads(json)
      totalFromAllEmployments     <- (JsPath \ "totalFromAllEmployments").readNullable[BigInt].reads(json)
    } yield {
      val employments = Employments(
        payFromAllEmployments,
        benefitsAndExpensesReceived,
        allowableExpenses,
        totalFromAllEmployments
      )
      Option.when(
        payFromAllEmployments.isDefined || benefitsAndExpensesReceived.isDefined || allowableExpenses.isDefined || totalFromAllEmployments.isDefined
      )(employments)
    }
  }

}
