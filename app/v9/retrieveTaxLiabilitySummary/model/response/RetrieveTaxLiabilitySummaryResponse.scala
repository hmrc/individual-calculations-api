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
import v9.retrieveTaxLiabilitySummary.def1.model.response.{messages as def1Messages, metadata as def1Metadata, taxCalculation as def1Tax}
import v9.retrieveTaxLiabilitySummary.def2.model.response.{messages as def2Messages, metadata as def2Metadata, taxCalculation as def2Tax}

sealed trait RetrieveTaxLiabilitySummaryResponse

object RetrieveTaxLiabilitySummaryResponse {

  implicit val writes: OWrites[RetrieveTaxLiabilitySummaryResponse] = {
    case def1: Def1_RetrieveTaxLiabilitySummaryResponse => Json.toJsObject(def1)
    case def2: Def2_RetrieveTaxLiabilitySummaryResponse => Json.toJsObject(def2)
  }

}

case class Def1_RetrieveTaxLiabilitySummaryResponse(metadata: def1Metadata.Metadata,
                                                    taxCalculation: Option[def1Tax.TaxCalculation],
                                                    messages: Option[def1Messages.Messages])
    extends RetrieveTaxLiabilitySummaryResponse

object Def1_RetrieveTaxLiabilitySummaryResponse {

  implicit val writes: OWrites[Def1_RetrieveTaxLiabilitySummaryResponse] = Json.writes[Def1_RetrieveTaxLiabilitySummaryResponse]

  implicit val reads: Reads[Def1_RetrieveTaxLiabilitySummaryResponse] =
    (
      (JsPath \ "metadata").read[def1Metadata.Metadata] and
        (JsPath \ "data").readNullable[def1Tax.TaxCalculation] and
        (JsPath \ "messages").readNullable[def1Messages.Messages]
    )(Def1_RetrieveTaxLiabilitySummaryResponse.apply)

}

case class Def2_RetrieveTaxLiabilitySummaryResponse(metadata: def2Metadata.Metadata,
                                                    taxCalculation: Option[def2Tax.TaxCalculation],
                                                    messages: Option[def2Messages.Messages])
    extends RetrieveTaxLiabilitySummaryResponse

object Def2_RetrieveTaxLiabilitySummaryResponse {

  implicit val writes: OWrites[Def2_RetrieveTaxLiabilitySummaryResponse] = Json.writes[Def2_RetrieveTaxLiabilitySummaryResponse]

  implicit val reads: Reads[Def2_RetrieveTaxLiabilitySummaryResponse] =
    (
      (JsPath \ "metadata").read[def2Metadata.Metadata] and
        (JsPath \ "data").readNullable[def2Tax.TaxCalculation] and
        (JsPath \ "messages").readNullable[def2Messages.Messages]
    )(Def2_RetrieveTaxLiabilitySummaryResponse.apply)

}
