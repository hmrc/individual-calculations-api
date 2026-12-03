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

package v9.retrieveTaxLiabilitySummary.def2.model.response.taxCalculation.studentLoanRepayments

import api.models.utils.JsonErrorValidators
import api.utils.UnitSpec
import play.api.libs.json.*

class StudentLoanRepaymentSpec extends UnitSpec with JsonErrorValidators {

  "StudentLoanRepayment mandatory fields" when {
    testMandatoryJsonFields[StudentLoanRepayment](Json.obj("planType" -> "01", "amount" -> 100))
  }

  "StudentLoanRepayment" must {
    val expectedNames = Map("01" -> "plan1", "02" -> "plan2", "03" -> "postgraduate", "04" -> "plan4", "05" -> "plan5")

    expectedNames.foreach { case (code, name) =>
      s"map downstream plan type $code to $name" in {
        Json
          .toJson(Json.obj("planType" -> code, "amount" -> 10.5).as[StudentLoanRepayment])
          .shouldBe(Json.obj("planType" -> name, "amount" -> 10.5))
      }
    }

    "reject an unknown plan type" in {
      Json.obj("planType" -> "06", "amount" -> 1).validate[StudentLoanRepayment].isError.shouldBe(true)
    }
  }

}
