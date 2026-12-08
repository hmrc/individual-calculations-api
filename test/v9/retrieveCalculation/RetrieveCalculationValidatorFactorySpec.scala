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

import api.controllers.validators.AlwaysErrorsValidator
import api.utils.UnitSpec
import v9.retrieveCalculation.def1.Def1_RetrieveCalculationValidator
import v9.retrieveCalculation.def2.Def2_RetrieveCalculationValidator
import v9.retrieveCalculation.def3.Def3_RetrieveCalculationValidator
import v9.retrieveCalculation.def4.Def4_RetrieveCalculationValidator
import v9.retrieveCalculation.def5.Def5_RetrieveCalculationValidator

class RetrieveCalculationValidatorFactorySpec extends UnitSpec {

  private val validNino          = "ZG903729C"
  private val validCalculationId = "f2fb30e5-4ab6-4a29-b3c1-c7264259ff1c"

  private val validatorFactory = new RetrieveCalculationValidatorFactory

  "validator factory" when {

    "given a valid taxYear" should {
      "return the Validator for schema definition 1" in {
        validatorFactory.validator(validNino, "2017-18", validCalculationId) shouldBe a[Def1_RetrieveCalculationValidator]
      }

      "return the Validator for schema definition 2" in {
        validatorFactory.validator(validNino, "2024-25", validCalculationId) shouldBe a[Def2_RetrieveCalculationValidator]
      }

      "return the Validator for schema definition 3" in {
        validatorFactory.validator(validNino, "2025-26", validCalculationId) shouldBe a[Def3_RetrieveCalculationValidator]
      }

      "return the Validator for schema definition 4" in {
        validatorFactory.validator(validNino, "2026-27", validCalculationId) shouldBe a[Def4_RetrieveCalculationValidator]
      }

      "return the Validator for schema definition 5" in {
        validatorFactory.validator(validNino, "2027-28", validCalculationId) shouldBe a[Def5_RetrieveCalculationValidator]
      }
    }

    "given a invalid taxYear" should {
      "return an error" in {
        validatorFactory.validator(validNino, "2016-17", validCalculationId) shouldBe an[AlwaysErrorsValidator]
      }
    }

  }

}
