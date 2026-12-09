/*
 * Copyright 2023 HM Revenue & Customs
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

package v8.retrieveCalculation

import api.controllers.validators.Validator
import v8.retrieveCalculation.def1.Def1_RetrieveCalculationValidator
import v8.retrieveCalculation.def2.Def2_RetrieveCalculationValidator
import v8.retrieveCalculation.def3.Def3_RetrieveCalculationValidator
import v8.retrieveCalculation.def4.Def4_RetrieveCalculationValidator
import v8.retrieveCalculation.models.request.RetrieveCalculationRequestData
import v8.retrieveCalculation.RetrieveCalculationSchema.{Def1, Def2, Def3, Def4}
import cats.data.Validated.{Invalid, Valid}

import javax.inject.Singleton

@Singleton
class RetrieveCalculationValidatorFactory {

  def validator(nino: String, taxYear: String, calculationId: String): Validator[RetrieveCalculationRequestData] =
    RetrieveCalculationSchema.schemaFor(taxYear) match {
      case Valid(Def1)     => new Def1_RetrieveCalculationValidator(nino, taxYear, calculationId)
      case Valid(Def2)     => new Def2_RetrieveCalculationValidator(nino, taxYear, calculationId)
      case Valid(Def3)     => new Def3_RetrieveCalculationValidator(nino, taxYear, calculationId)
      case Valid(Def4)     => new Def4_RetrieveCalculationValidator(nino, taxYear, calculationId)
      case Invalid(errors) => Validator.returningErrors(errors)
    }

}
