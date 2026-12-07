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

package v9.retrieveTaxLiabilitySummary

import api.connectors.{ConnectorSpec, DownstreamOutcome}
import api.models.domain.{CalculationId, Nino, TaxYear}
import api.models.errors.{DownstreamErrorCode, DownstreamErrors}
import api.models.outcomes.ResponseWrapper
import uk.gov.hmrc.http.StringContextOps
import v9.retrieveTaxLiabilitySummary.def1.Def1_RetrieveTaxLiabilitySummaryFixtures.def1Model
import v9.retrieveTaxLiabilitySummary.model.request.RetrieveTaxLiabilitySummaryRequestData
import v9.retrieveTaxLiabilitySummary.model.response.RetrieveTaxLiabilitySummaryResponse
import v9.retrieveTaxLiabilitySummary.schema.RetrieveTaxLiabilitySummarySchema

import scala.concurrent.Future

class RetrieveTaxLiabilitySummaryConnectorSpec extends ConnectorSpec {

  private val nino          = "AA123456A"
  private val calculationId = "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c"

  private val request: RetrieveTaxLiabilitySummaryRequestData =
    RetrieveTaxLiabilitySummaryRequestData(
      Nino(nino),
      TaxYear.fromMtd("2026-27"),
      CalculationId(calculationId),
      RetrieveTaxLiabilitySummarySchema.Def1)

  "RetrieveTaxLiabilitySummaryConnector" should {
    "return a success response" when {
      "the downstream call is successful" in new HipTest with Test {
        val outcome: Right[Nothing, ResponseWrapper[RetrieveTaxLiabilitySummaryResponse]] =
          Right(ResponseWrapper(correlationId, def1Model))

        willGet(url"$baseUrl/itsa/income-tax/v1/26-27/tax-liability-summary/$nino/$calculationId")
          .returns(Future.successful(outcome))

        val result: DownstreamOutcome[RetrieveTaxLiabilitySummaryResponse] = await(connector.retrieveTaxLiabilitySummary(request))
        result shouldBe outcome
      }
    }

    "return an unsuccessful response" when {
      "the downstream call is unsuccessful" in new HipTest with Test {
        val outcome: Left[ResponseWrapper[DownstreamErrors], Nothing] =
          Left(ResponseWrapper(correlationId, DownstreamErrors.single(DownstreamErrorCode("SOME_ERROR"))))

        willGet(url"$baseUrl/itsa/income-tax/v1/26-27/tax-liability-summary/$nino/$calculationId")
          .returns(Future.successful(outcome))

        val result: DownstreamOutcome[RetrieveTaxLiabilitySummaryResponse] = await(connector.retrieveTaxLiabilitySummary(request))
        result shouldBe outcome
      }
    }
  }

  private trait Test { self: ConnectorTest =>

    protected val connector: RetrieveTaxLiabilitySummaryConnector =
      new RetrieveTaxLiabilitySummaryConnector(http = mockHttpClient, appConfig = mockAppConfig)

  }

}
