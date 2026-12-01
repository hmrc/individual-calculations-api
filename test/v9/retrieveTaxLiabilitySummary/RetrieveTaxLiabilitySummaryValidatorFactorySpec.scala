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

class RetrieveTaxLiabilitySummaryValidatorFactorySpec extends UnitSpec {

  private implicit val correlationId: String = "1234"

  private val validNino          = "ZG903729C"
  private val validTaxYear       = "2026-27"
  private val validCalculationId = "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c"

  private val validatorFactory = new RetrieveTaxLiabilitySummaryValidatorFactory

  "validator" should {
    "return the parsed domain object when given a valid request" in {
      validatorFactory
        .validator(validNino, validTaxYear, validCalculationId)
        .validateAndWrapResult()
        .shouldBe(Right(RetrieveTaxLiabilitySummaryRequestData(Nino(validNino), TaxYear.fromMtd(validTaxYear), CalculationId(validCalculationId))))
    }

    "return NinoFormatError when given an invalid nino" in {
      validatorFactory
        .validator("A12344A", validTaxYear, validCalculationId)
        .validateAndWrapResult()
        .shouldBe(Left(ErrorWrapper(correlationId, NinoFormatError)))
    }

    "return TaxYearFormatError when given an invalid tax year" in {
      validatorFactory
        .validator(validNino, "2026", validCalculationId)
        .validateAndWrapResult()
        .shouldBe(Left(ErrorWrapper(correlationId, TaxYearFormatError)))
    }
  }

}
