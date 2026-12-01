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

import play.api.libs.functional.syntax.*
import play.api.libs.json.*
import v9.retrieveTaxLiabilitySummary.model.response.messages.Messages
import v9.retrieveTaxLiabilitySummary.model.response.metadata.Metadata
import v9.retrieveTaxLiabilitySummary.model.response.taxCalculation.TaxCalculation
import v9.retrieveTaxLiabilitySummary.model.response.taxCalculation.incomeTax.PropertyIncomeTax

sealed trait RetrieveTaxLiabilitySummaryResponse

object RetrieveTaxLiabilitySummaryResponse {

  implicit val writes: OWrites[RetrieveTaxLiabilitySummaryResponse] = {
    case def1: Def1_RetrieveTaxLiabilitySummaryResponse => Json.toJsObject(def1)
    case def2: Def2_RetrieveTaxLiabilitySummaryResponse => Json.toJsObject(def2)
  }

  private[response] def reads(property: PropertyIncomeTax): Reads[(Metadata, Option[TaxCalculation], Option[Messages])] = (
    (JsPath \ "metadata").read[Metadata] and
      (JsPath \ "data").readNullable[TaxCalculation](TaxCalculation.reads(property)) and
      (JsPath \ "messages").readNullable[Messages]
  ).tupled

}

case class Def1_RetrieveTaxLiabilitySummaryResponse(metadata: Metadata, taxCalculation: Option[TaxCalculation], messages: Option[Messages])
    extends RetrieveTaxLiabilitySummaryResponse

object Def1_RetrieveTaxLiabilitySummaryResponse {

  implicit val writes: OWrites[Def1_RetrieveTaxLiabilitySummaryResponse] = Json.writes[Def1_RetrieveTaxLiabilitySummaryResponse]

  implicit val reads: Reads[Def1_RetrieveTaxLiabilitySummaryResponse] =
    RetrieveTaxLiabilitySummaryResponse.reads(PropertyIncomeTax.Ignore).map(Def1_RetrieveTaxLiabilitySummaryResponse.apply.tupled)

}

case class Def2_RetrieveTaxLiabilitySummaryResponse(metadata: Metadata, taxCalculation: Option[TaxCalculation], messages: Option[Messages])
    extends RetrieveTaxLiabilitySummaryResponse

object Def2_RetrieveTaxLiabilitySummaryResponse {

  implicit val writes: OWrites[Def2_RetrieveTaxLiabilitySummaryResponse] = Json.writes[Def2_RetrieveTaxLiabilitySummaryResponse]

  implicit val reads: Reads[Def2_RetrieveTaxLiabilitySummaryResponse] =
    RetrieveTaxLiabilitySummaryResponse.reads(PropertyIncomeTax.Read).map(Def2_RetrieveTaxLiabilitySummaryResponse.apply.tupled)

}
