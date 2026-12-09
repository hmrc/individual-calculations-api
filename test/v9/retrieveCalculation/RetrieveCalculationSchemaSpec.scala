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

package v9.retrieveCalculation

import api.models.domain.{TaxYear, TaxYearPropertyCheckSupport}
import api.models.errors.{RuleTaxYearNotSupportedError, RuleTaxYearRangeInvalidError, TaxYearFormatError}
import api.utils.UnitSpec
import cats.data.Validated.{Invalid, Valid}
import org.scalatestplus.scalacheck.ScalaCheckDrivenPropertyChecks

class RetrieveCalculationSchemaSpec extends UnitSpec with ScalaCheckDrivenPropertyChecks with TaxYearPropertyCheckSupport {

  "Getting a schema" when {
    "a tax year is valid" must {
      "use Def1 for tax years between 2017-18 and 2023-24" in {
        forTaxYearsInRange(TaxYear.fromMtd("2017-18"), TaxYear.fromMtd("2023-24")) { taxYear =>
          RetrieveCalculationSchema.schemaFor(taxYear.asMtd).shouldBe(Valid(RetrieveCalculationSchema.Def1))
        }
      }

      "use Def2 for tax year 2024-25" in {
        val taxYear = TaxYear.fromMtd("2024-25")
        RetrieveCalculationSchema.schemaFor(taxYear.asMtd).shouldBe(Valid(RetrieveCalculationSchema.Def2))
      }

      "use Def3 for tax year 2025-26" in {
        val taxYear = TaxYear.fromMtd("2025-26")
        RetrieveCalculationSchema.schemaFor(taxYear.asMtd).shouldBe(Valid(RetrieveCalculationSchema.Def3))
      }

      "use Def4 for tax year 2026-27" in {
        val taxYear = TaxYear.fromMtd("2026-27")
        RetrieveCalculationSchema.schemaFor(taxYear.asMtd).shouldBe(Valid(RetrieveCalculationSchema.Def4))
      }

      "use Def5 for tax years from 2027-28" in {
        forTaxYearsFrom(TaxYear.fromMtd("2027-28")) { taxYear =>
          RetrieveCalculationSchema.schemaFor(taxYear.asMtd).shouldBe(Valid(RetrieveCalculationSchema.Def5))
        }
      }
    }

    "the tax year is not valid" must {
      "return a TaxYearFormatError" in {
        RetrieveCalculationSchema.schemaFor("NotATaxYear").shouldBe(Invalid(List(TaxYearFormatError)))
      }
    }

    "the tax year range is not valid" must {
      "return a RuleTaxYearRangeInvalidError" in {
        RetrieveCalculationSchema.schemaFor("2020-22").shouldBe(Invalid(List(RuleTaxYearRangeInvalidError)))
      }
    }

    "the tax year is unsupported" must {
      "return a RuleTaxYearNotSupportedError" in {
        RetrieveCalculationSchema.schemaFor("2016-17").shouldBe(Invalid(List(RuleTaxYearNotSupportedError)))
      }
    }
  }

}
