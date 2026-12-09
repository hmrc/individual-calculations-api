/*
 * Copyright 2024 HM Revenue & Customs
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

package v8.listCalculations

import api.models.domain.{TaxYear, TaxYearPropertyCheckSupport}
import api.models.errors.{RuleTaxYearNotSupportedError, RuleTaxYearRangeInvalidError, TaxYearFormatError}
import api.utils.UnitSpec
import cats.data.Validated.{Invalid, Valid}
import org.scalatestplus.scalacheck.ScalaCheckDrivenPropertyChecks

class ListCalculationsSchemaSpec extends UnitSpec with ScalaCheckDrivenPropertyChecks with TaxYearPropertyCheckSupport {

  "Getting a schema" when {
    "a tax year is valid" must {
      "use Def1 for tax years between 2017-18 and 2022-23" in {
        forTaxYearsInRange(TaxYear.fromMtd("2017-18"), TaxYear.fromMtd("2022-23")) { taxYear =>
          ListCalculationsSchema.schemaFor(taxYear.asMtd).shouldBe(Valid(ListCalculationsSchema.Def1))
        }
      }

      "use Def2 for tax years 2023-24 and 2024-25" in {
        forTaxYearsInRange(TaxYear.fromMtd("2023-24"), TaxYear.fromMtd("2024-25")) { taxYear =>
          ListCalculationsSchema.schemaFor(taxYear.asMtd).shouldBe(Valid(ListCalculationsSchema.Def2))
        }
      }

      "use Def3 for tax years from 2025-26" in {
        forTaxYearsFrom(TaxYear.fromMtd("2025-26")) { taxYear =>
          ListCalculationsSchema.schemaFor(taxYear.asMtd).shouldBe(Valid(ListCalculationsSchema.Def3))
        }
      }
    }

    "the tax year is not valid" must {
      "return a TaxYearFormatError" in {
        ListCalculationsSchema.schemaFor("NotATaxYear").shouldBe(Invalid(List(TaxYearFormatError)))
      }
    }

    "the tax year range is not valid" must {
      "return a RuleTaxYearRangeInvalidError" in {
        ListCalculationsSchema.schemaFor("2020-22").shouldBe(Invalid(List(RuleTaxYearRangeInvalidError)))
      }
    }

    "the tax year is unsupported" must {
      "return a RuleTaxYearNotSupportedError" in {
        ListCalculationsSchema.schemaFor("2016-17").shouldBe(Invalid(List(RuleTaxYearNotSupportedError)))
      }
    }
  }

}
