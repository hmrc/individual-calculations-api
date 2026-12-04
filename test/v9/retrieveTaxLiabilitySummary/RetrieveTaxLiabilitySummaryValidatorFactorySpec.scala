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

import api.controllers.validators.AlwaysErrorsValidator
import api.utils.UnitSpec
import v9.retrieveTaxLiabilitySummary.def1.Def1_RetrieveTaxLiabilitySummaryValidator
import v9.retrieveTaxLiabilitySummary.def2.Def2_RetrieveTaxLiabilitySummaryValidator

class RetrieveTaxLiabilitySummaryValidatorFactorySpec extends UnitSpec {

  private val factory       = new RetrieveTaxLiabilitySummaryValidatorFactory
  private val nino          = "ZG903729C"
  private val calculationId = "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c"

  "validator" should {
    "select the Def1 validator for 2026-27" in {
      factory.validator(nino, "2026-27", calculationId).shouldBe(a[Def1_RetrieveTaxLiabilitySummaryValidator])
    }

    "select the Def2 validator for 2027-28" in {
      factory.validator(nino, "2027-28", calculationId).shouldBe(a[Def2_RetrieveTaxLiabilitySummaryValidator])
    }

    "return an AlwaysErrorsValidator for 2025-26" in {
      factory.validator(nino, "2025-26", calculationId).shouldBe(an[AlwaysErrorsValidator])
    }
  }

}
