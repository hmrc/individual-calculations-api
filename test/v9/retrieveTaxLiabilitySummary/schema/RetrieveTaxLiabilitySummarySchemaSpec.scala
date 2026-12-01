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
import api.utils.UnitSpec

class RetrieveTaxLiabilitySummarySchemaSpec extends UnitSpec {

  "schemaFor" must {
    "return Def1 for 2026-27" in {
      RetrieveTaxLiabilitySummarySchema.schemaFor(TaxYear.fromMtd("2026-27")).shouldBe(RetrieveTaxLiabilitySummarySchema.Def1)
    }

    "return Def2 for 2027-28 onwards" in {
      RetrieveTaxLiabilitySummarySchema.schemaFor(TaxYear.fromMtd("2027-28")).shouldBe(RetrieveTaxLiabilitySummarySchema.Def2)
      RetrieveTaxLiabilitySummarySchema.schemaFor(TaxYear.fromMtd("2030-31")).shouldBe(RetrieveTaxLiabilitySummarySchema.Def2)
    }
  }

}
