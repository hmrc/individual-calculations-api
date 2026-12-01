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

import api.models.domain.{CalculationId, Nino, TaxYear}
import api.models.errors.*
import api.utils.UnitSpec
import v9.retrieveTaxLiabilitySummary.model.request.RetrieveTaxLiabilitySummaryRequestData

class RetrieveTaxLiabilitySummaryValidatorSpec extends UnitSpec {

  private implicit val correlationId: String = "1234"

  private val validNino          = "ZG903729C"
  private val validTaxYear       = "2026-27"
  private val validCalculationId = "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c"

  private def validator(nino: String, taxYear: String, calculationId: String) =
    new RetrieveTaxLiabilitySummaryValidator(nino, taxYear, calculationId)

  "validator" should {
    "return the parsed domain request for the minimum supported tax year" in {
      validator(validNino, validTaxYear, validCalculationId)
        .validateAndWrapResult()
        .shouldBe(
          Right(
            RetrieveTaxLiabilitySummaryRequestData(
              Nino(validNino),
              TaxYear.fromMtd(validTaxYear),
              CalculationId(validCalculationId)
            )))
    }

    "reject a tax year before 2026-27" in {
      validator(validNino, "2025-26", validCalculationId)
        .validateAndWrapResult()
        .shouldBe(Left(ErrorWrapper(correlationId, RuleTaxYearNotSupportedError)))
    }

    "reject a tax year spanning more than one year" in {
      validator(validNino, "2026-28", validCalculationId)
        .validateAndWrapResult()
        .shouldBe(Left(ErrorWrapper(correlationId, RuleTaxYearRangeInvalidError)))
    }

    "reject an invalid calculation ID" in {
      validator(validNino, validTaxYear, "not-a-calculation-id")
        .validateAndWrapResult()
        .shouldBe(Left(ErrorWrapper(correlationId, CalculationIdFormatError)))
    }
  }

}
