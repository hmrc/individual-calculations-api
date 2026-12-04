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

package v9.retrieveTaxLiabilitySummary.def2

import api.controllers.validators.Validator
import api.controllers.validators.resolvers.{ResolveCalculationId, ResolveNino}
import api.models.domain.TaxYear
import api.models.errors.MtdError
import cats.data.Validated
import cats.implicits.*
import v9.retrieveTaxLiabilitySummary.model.request.RetrieveTaxLiabilitySummaryRequestData
import v9.retrieveTaxLiabilitySummary.schema.RetrieveTaxLiabilitySummarySchema

class Def2_RetrieveTaxLiabilitySummaryValidator(nino: String, taxYear: TaxYear, calculationId: String)
    extends Validator[RetrieveTaxLiabilitySummaryRequestData] {

  def validate: Validated[Seq[MtdError], RetrieveTaxLiabilitySummaryRequestData] =
    (ResolveNino(nino), ResolveCalculationId(calculationId)).mapN { (parsedNino, parsedCalculationId) =>
      RetrieveTaxLiabilitySummaryRequestData(parsedNino, taxYear, parsedCalculationId, RetrieveTaxLiabilitySummarySchema.Def2)
    }

}
