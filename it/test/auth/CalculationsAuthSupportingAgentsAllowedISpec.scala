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

import api.auth.AuthSupportingAgentsAllowedISpec
import api.models.domain.TaxYear
import api.services.DownstreamStub
import play.api.http.Status.OK
import play.api.libs.json.JsValue
import play.api.libs.ws.{WSRequest, WSResponse}
import v9.retrieveProvisionalFiguresInformation.RetrieveProvisionalFiguresInformationFixtures.responseDownstreamJson

class CalculationsAuthSupportingAgentsAllowedISpec extends AuthSupportingAgentsAllowedISpec {

  val callingApiVersion: String = "9.0"

  val supportingAgentsAllowedEndpoint: String = "retrieve-provisional-figures-information"

  val taxYear: TaxYear = TaxYear.fromMtd("2026-27")

  val mtdUrl: String = s"/$nino/provisional-figures/${taxYear.asMtd}"

  def sendMtdRequest(request: WSRequest): WSResponse = await(request.get())

  val downstreamUri: String = s"/itsd/provisional-figures/$nino"

  val maybeDownstreamResponseJson: Option[JsValue] = Some(responseDownstreamJson)

  override val downstreamQueryParams: Map[String, String] = Map("taxYear" -> taxYear.asTysDownstream)

  override val downstreamHttpMethod: DownstreamStub.HTTPMethod = DownstreamStub.GET

  override val downstreamSuccessStatus: Int = OK

}
