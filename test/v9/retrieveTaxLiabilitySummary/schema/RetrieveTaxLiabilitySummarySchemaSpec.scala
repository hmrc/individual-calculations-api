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

package v9.retrieveTaxLiabilitySummary.schema

import api.models.domain.TaxYear
import api.models.errors.{RuleTaxYearNotSupportedError, RuleTaxYearRangeInvalidError, TaxYearFormatError}
import api.utils.UnitSpec
import cats.data.Validated.{Invalid, Valid}

import java.time.{Clock, Instant, ZoneOffset}

class RetrieveTaxLiabilitySummarySchemaSpec extends UnitSpec {

  implicit val clock: Clock = Clock.fixed(Instant.parse("2030-04-06T00:00:00Z"), ZoneOffset.UTC)

  "schemaFor" must {
    "return Def1 for 2026-27" in {
      RetrieveTaxLiabilitySummarySchema.schemaFor(TaxYear.fromMtd("2026-27")).shouldBe(Valid(RetrieveTaxLiabilitySummarySchema.Def1))
    }

    "return Def2 for 2027-28 onwards" in {
      RetrieveTaxLiabilitySummarySchema.schemaFor(TaxYear.fromMtd("2027-28")).shouldBe(Valid(RetrieveTaxLiabilitySummarySchema.Def2))
      RetrieveTaxLiabilitySummarySchema.schemaFor(TaxYear.fromMtd("2030-31")).shouldBe(Valid(RetrieveTaxLiabilitySummarySchema.Def2))
    }

    "resolve the tax year once and return it alongside the schema" in {
      RetrieveTaxLiabilitySummarySchema
        .schemaFor("2026-27")
        .shouldBe(Valid((TaxYear.fromMtd("2026-27"), RetrieveTaxLiabilitySummarySchema.Def1)))
      RetrieveTaxLiabilitySummarySchema
        .schemaFor("2027-28")
        .shouldBe(Valid((TaxYear.fromMtd("2027-28"), RetrieveTaxLiabilitySummarySchema.Def2)))
    }

    "reject invalid or unsupported tax years" in {
      RetrieveTaxLiabilitySummarySchema.schemaFor("2026").shouldBe(Invalid(List(TaxYearFormatError)))
      RetrieveTaxLiabilitySummarySchema.schemaFor("2026-28").shouldBe(Invalid(List(RuleTaxYearRangeInvalidError)))
      RetrieveTaxLiabilitySummarySchema.schemaFor("2025-26").shouldBe(Invalid(List(RuleTaxYearNotSupportedError)))
      RetrieveTaxLiabilitySummarySchema.schemaFor(TaxYear.fromMtd("2025-26")).shouldBe(Invalid(List(RuleTaxYearNotSupportedError)))
    }

    "apply the 4-year rolling window" in {
      implicit val clock: Clock = Clock.fixed(Instant.parse("2031-04-06T00:00:00Z"), ZoneOffset.UTC)

      RetrieveTaxLiabilitySummarySchema.schemaFor("2025-26").shouldBe(Invalid(List(RuleTaxYearNotSupportedError)))
      RetrieveTaxLiabilitySummarySchema.schemaFor("2026-27").shouldBe(Invalid(List(RuleTaxYearNotSupportedError.dateRangeMsg)))
      RetrieveTaxLiabilitySummarySchema.schemaFor(TaxYear.fromMtd("2026-27")).shouldBe(Invalid(List(RuleTaxYearNotSupportedError.dateRangeMsg)))
      RetrieveTaxLiabilitySummarySchema.schemaFor("2027-28").shouldBe(Valid((TaxYear.fromMtd("2027-28"), RetrieveTaxLiabilitySummarySchema.Def2)))
    }
  }

}
