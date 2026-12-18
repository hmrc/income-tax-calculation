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

package models.hip

import models.hip.calculation.{AllowancesAndDeductions, MarriageAllowanceTransferOut}
import play.api.libs.json.*
import testUtils.TestSuite

class AllowancesAndDeductionsSpec extends TestSuite {
  
  "AllowancesAndDeductions model" should {
    
    "have valid JSON serialisation and deserialisation" in {
      val model = AllowancesAndDeductions(
        personalAllowance = Some(123),
        marriageAllowanceTransferOut = Some(MarriageAllowanceTransferOut(
          personalAllowanceBeforeTransferOut = 123.34,
          transferredOutAmount = 234.56
        )),
        reducedPersonalAllowance = Some(456),
        giftOfInvestmentsAndPropertyToCharity = Some(789),
        lossesAppliedToGeneralIncome = Some(101112),
        totalPartnershipLossesBroughtForward = Some(131415.16),
        qualifyingLoanInterestFromInvestments = Some(171819.20),
        postCessationTradeReceipts = Some(212223.24),
        paymentsToTradeUnionsForDeathBenefits = Some(252627.28),
        grossAnnuityPayments = Some(293031.32),
        pensionContributions = Some(333435.36)
      )
      val json = Json.toJson(model)

      json.validate[AllowancesAndDeductions] mustBe JsSuccess(model)
    }

    "Have valid JSON serialisation and deserialisation when all fields are None" in {
      val model = AllowancesAndDeductions()
      val json = Json.toJson(model)

      model mustBe AllowancesAndDeductions(None, None, None, None, None, None, None, None, None, None, None)
      json.validate[AllowancesAndDeductions] mustBe JsSuccess(model)
    }
    
    "return an error when deserialising invalid JSON" in {
      Json.obj("personalAllowance" -> "invalid").validate[AllowancesAndDeductions].isError mustBe true
    }
  }
  
  "MarriageAllowanceTransferOut model" should {
    
    "have valid JSON serialisation and deserialisation" in {
      val model = MarriageAllowanceTransferOut(
        personalAllowanceBeforeTransferOut = 123.34,
        transferredOutAmount = 234.56
      )

      val json = Json.toJson(model)

      json.validate[MarriageAllowanceTransferOut] mustBe JsSuccess(model)
    }
    
    "return an error when deserialising invalid JSON" in {
      val invalidJson = Json.obj(
        "personalAllowanceBeforeTransferOut" -> "invalid",
        "transferredOutAmount" -> "invalid"
      )

      Json.obj().validate[MarriageAllowanceTransferOut].isError mustBe true
      invalidJson.validate[MarriageAllowanceTransferOut].isError mustBe true
    }
  }

}
