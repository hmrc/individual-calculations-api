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

package auth

import api.auth.AuthMainAgentsOnlyISpec
import api.services.DownstreamStub
import play.api.http.Status.OK
import play.api.libs.json.JsValue
import play.api.libs.ws.{WSRequest, WSResponse}
import v9.retrieveTaxLiabilitySummary.RetrieveTaxLiabilitySummaryFixtures

class TaxLiabilitySummaryAuthMainAgentsOnlyISpec extends AuthMainAgentsOnlyISpec {

  val callingApiVersion = "9.0"

  val supportingAgentsNotAllowedEndpoint = "retrieve-tax-liability-summary"
  val calculationId: String              = "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c"
  val taxYear: String                    = "2026-27"

  val mtdUrl = s"/$nino/self-assessment/$taxYear/$calculationId/tax-liability-summary"

  def sendMtdRequest(request: WSRequest): WSResponse = await(request.get())

  val downstreamUri: String = s"/itsa/income-tax/v1/26-27/tax-liability-summary/$nino/$calculationId"

  val maybeDownstreamResponseJson: Option[JsValue] = Some(RetrieveTaxLiabilitySummaryFixtures.downstreamJson)

  override val downstreamHttpMethod: DownstreamStub.HTTPMethod = DownstreamStub.GET

  override val downstreamSuccessStatus: Int = OK

}
