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

import api.models.domain.TaxYear
import v9.retrieveTaxLiabilitySummary.RetrieveTaxLiabilitySummaryValidatorSpecBase
import v9.retrieveTaxLiabilitySummary.schema.RetrieveTaxLiabilitySummarySchema

class Def2_RetrieveTaxLiabilitySummaryValidatorSpec extends RetrieveTaxLiabilitySummaryValidatorSpecBase {
  override def taxYear: TaxYear                          = TaxYear.fromMtd("2027-28")
  override def schema: RetrieveTaxLiabilitySummarySchema = RetrieveTaxLiabilitySummarySchema.Def2

  override def validator(nino: String, taxYear: TaxYear, calculationId: String): Def2_RetrieveTaxLiabilitySummaryValidator =
    new Def2_RetrieveTaxLiabilitySummaryValidator(nino, taxYear, calculationId)

}
