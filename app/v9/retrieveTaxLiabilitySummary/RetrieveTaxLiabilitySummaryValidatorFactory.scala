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

import api.controllers.validators.Validator
import cats.data.Validated.{Invalid, Valid}
import v9.retrieveTaxLiabilitySummary.def1.Def1_RetrieveTaxLiabilitySummaryValidator
import v9.retrieveTaxLiabilitySummary.def2.Def2_RetrieveTaxLiabilitySummaryValidator
import v9.retrieveTaxLiabilitySummary.model.request.RetrieveTaxLiabilitySummaryRequestData
import v9.retrieveTaxLiabilitySummary.schema.RetrieveTaxLiabilitySummarySchema

import javax.inject.Singleton

@Singleton
class RetrieveTaxLiabilitySummaryValidatorFactory {

  def validator(nino: String, taxYear: String, calculationId: String): Validator[RetrieveTaxLiabilitySummaryRequestData] =
    RetrieveTaxLiabilitySummarySchema.schemaFor(taxYear) match {
      case Valid((year, RetrieveTaxLiabilitySummarySchema.Def1)) => new Def1_RetrieveTaxLiabilitySummaryValidator(nino, year, calculationId)
      case Valid((year, RetrieveTaxLiabilitySummarySchema.Def2)) => new Def2_RetrieveTaxLiabilitySummaryValidator(nino, year, calculationId)
      case Invalid(errors)                                       => Validator.returningErrors(errors)
    }

}
