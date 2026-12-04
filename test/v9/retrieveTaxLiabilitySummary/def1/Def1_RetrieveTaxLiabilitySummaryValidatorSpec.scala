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

package v9.retrieveTaxLiabilitySummary.def1

import api.models.domain.{CalculationId, Nino, TaxYear}
import api.models.errors.{CalculationIdFormatError, NinoFormatError}
import api.utils.UnitSpec
import cats.data.Validated.{Invalid, Valid}
import v9.retrieveTaxLiabilitySummary.model.request.RetrieveTaxLiabilitySummaryRequestData
import v9.retrieveTaxLiabilitySummary.schema.RetrieveTaxLiabilitySummarySchema

class Def1_RetrieveTaxLiabilitySummaryValidatorSpec extends UnitSpec {
  private val nino          = "ZG903729C"
  private val calculationId = "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c"
  private val taxYear       = TaxYear.fromMtd("2026-27")

  private def validator(nino: String, taxYear: TaxYear, calculationId: String): Def1_RetrieveTaxLiabilitySummaryValidator =
    new Def1_RetrieveTaxLiabilitySummaryValidator(nino, taxYear, calculationId)

  "validator" should {
    "produce the parsed request" in {
      validator(nino, taxYear, calculationId).validate.shouldBe(
        Valid(RetrieveTaxLiabilitySummaryRequestData(Nino(nino), taxYear, CalculationId(calculationId), RetrieveTaxLiabilitySummarySchema.Def1)))
    }

    "reject an invalid NINO" in {
      validator("invalid", taxYear, calculationId).validate.shouldBe(Invalid(List(NinoFormatError)))
    }

    "reject an invalid calculation ID" in {
      validator(nino, taxYear, "invalid").validate.shouldBe(Invalid(List(CalculationIdFormatError)))
    }

    "accumulate NINO and calculation ID errors" in {
      validator("invalid", taxYear, "invalid").validate.shouldBe(Invalid(List(NinoFormatError, CalculationIdFormatError)))
    }
  }

}
