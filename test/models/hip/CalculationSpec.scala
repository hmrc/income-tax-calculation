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

import models.hip.calculation.*
import play.api.libs.json.*
import testConstants.hip.GetCalculationDetailsTestConstants
import testUtils.TestSuite

class CalculationSpec extends TestSuite {

  "Calculation model" should {

    "have valid JSON serialisation and deserialisationn" in {

      val json = Json.toJson(GetCalculationDetailsTestConstants.calculationHipModelFull)

      json.validate[Calculation] mustBe JsSuccess(GetCalculationDetailsTestConstants.calculationHipModelFull)
    }

    "have a valid JSON serialisation and deserialisation when all fields are None" in {

      val model = Calculation(None, None, None, None, None, None, None, None, None, None, None, None, None, None, None, None, None, None, None, None, None, None, None, None)
      val json = Json.toJson(model)

      json.validate[Calculation] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      println(Json.obj("allowancesAndDeductions" -> Json.obj("personalAllowanceBeforeTransferOut" -> "invalid")))
      Json.obj("allowancesAndDeductions" -> Json.obj("personalAllowance" -> "invalid")).validate[Calculation].isError mustBe true
    }
  }

  "GiftAid model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = GiftAid(
        grossGiftAidPayments = 123,
        giftAidTax = 67.89
      )

      val json = Json.toJson(model)
      json.validate[GiftAid] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("grossGiftAidPayments" -> "invalid").validate[GiftAid].isError mustBe true
      Json.obj("giftAidTax" -> "invalid").validate[GiftAid].isError mustBe true
      Json.obj().validate[GiftAid].isError mustBe true
    }
  }

  "MarriageAllowanceTransferredIn model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = MarriageAllowanceTransferredIn(
        amount = Some(123.45)
      )

      val json = Json.toJson(model)
      json.validate[MarriageAllowanceTransferredIn] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("amount" -> "invalid").validate[MarriageAllowanceTransferredIn].isError mustBe true
    }
  }

  "StudentLoan model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = StudentLoan(
        planType = "planType",
        studentLoanTotalIncomeAmount = 500.99,
        studentLoanChargeableIncomeAmount = 300.50,
        studentLoanRepaymentAmount = 200.25,
        studentLoanRepaymentAmountNetOfDeductions = 150.75,
        studentLoanApportionedIncomeThreshold = 100,
        studentLoanRate = 100.21
      )

      val json = Json.toJson(model)
      json.validate[StudentLoan] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("planType" -> 10).validate[StudentLoan].isError mustBe true
    }
  }

  "EmploymentAndPensionsIncome model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = EmploymentAndPensionsIncome(
        totalPayeEmploymentAndLumpSumIncome = Some(123.45),
        totalOccupationalPensionIncome = Some(67.89),
        totalBenefitsInKind = Some(45.67)
      )

      val json = Json.toJson(model)
      json.validate[EmploymentAndPensionsIncome] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("totalPayeEmploymentAndLumpSumIncome" -> "invalid").validate[EmploymentAndPensionsIncome].isError mustBe true
      Json.obj("totalOccupationalPensionIncome" -> "invalid").validate[EmploymentAndPensionsIncome].isError mustBe true
      Json.obj("totalBenefitsInKind" -> "invalid").validate[EmploymentAndPensionsIncome].isError mustBe true
    }
  }

  "EmploymentExpenses model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = EmploymentExpenses(
        totalEmploymentExpenses = Some(123.45)
      )

      val json = Json.toJson(model)
      json.validate[EmploymentExpenses] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("totalEmploymentExpenses" -> "invalid").validate[EmploymentExpenses].isError mustBe true
    }
  }

  "StateBenefitsIncome model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = StateBenefitsIncome(
        totalStateBenefitsIncome = Some(123.45)
      )

      val json = Json.toJson(model)
      json.validate[StateBenefitsIncome] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("totalStateBenefitsIncome" -> "invalid").validate[StateBenefitsIncome].isError mustBe true
    }
  }

  "SharesBenefitsIncome model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = ShareSchemesIncome(
        totalIncome = 123.45
      )

      val json = Json.toJson(model)
      json.validate[ShareSchemesIncome] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("totalIncome" -> "invalid").validate[ShareSchemesIncome].isError mustBe true
      Json.obj().validate[ShareSchemesIncome].isError mustBe true
    }
  }

  "ForeignIncome model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = ForeignIncome(
        chargeableOverseasPensionsStateBenefitsRoyalties = Some(123.45),
        chargeableAllOtherIncomeReceivedWhilstAbroad = Some(67.89),
        overseasIncomeAndGains = Some(OverseasIncomeAndGains(
          gainAmount = 500
        )),
        totalForeignBenefitsAndGifts = Some(89.01)
      )

      val json = Json.toJson(model)
      json.validate[ForeignIncome] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("chargeableOverseasPensionsStateBenefitsRoyalties" -> "invalid").validate[ForeignIncome].isError mustBe true
    }
  }

  "OverseasIncomeAndGains model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = OverseasIncomeAndGains(
        gainAmount = 500
      )

      val json = Json.toJson(model)
      json.validate[OverseasIncomeAndGains] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj().validate[OverseasIncomeAndGains].isError mustBe true
      Json.obj("gainAmount" -> "invalid").validate[OverseasIncomeAndGains].isError mustBe true
    }
  }

  "ChargeableEventGainsIncome model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = ChargeableEventGainsIncome(
        totalOfAllGains = 123
      )

      val json = Json.toJson(model)
      json.validate[ChargeableEventGainsIncome] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("totalOfAllGains" -> "invalid").validate[ChargeableEventGainsIncome].isError mustBe true
      Json.obj().validate[ChargeableEventGainsIncome].isError mustBe true
    }
  }

  "SavingsAndGainsIncome model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = SavingsAndGainsIncome(
        chargeableForeignSavingsAndGains = Some(10),
        totalUkSavingsAndGains = Some(20)
      )

      val json = Json.toJson(model)
      json.validate[SavingsAndGainsIncome] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("chargeableForeignSavingsAndGains" -> "invalid").validate[SavingsAndGainsIncome].isError mustBe true
    }
  }

  "DividendsIncome model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = DividendsIncome(
        totalUkDividends = Some(10),
        chargeableForeignDividends = Some(20)
      )

      val json = Json.toJson(model)
      json.validate[DividendsIncome] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("totalUkDividends" -> "invalid").validate[DividendsIncome].isError mustBe true
    }
  }

  "PartnerIncome model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = PartnerIncome(
        totalPartnerIncome = 500.99
      )

      val json = Json.toJson(model)
      json.validate[PartnerIncome] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("totalPartnerIncome" -> "invalid").validate[PartnerIncome].isError mustBe true
      Json.obj().validate[PartnerIncome].isError mustBe true
    }
  }

  "IncomeSummaryTotals model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = IncomeSummaryTotals(
        totalSelfEmploymentProfit = Some(10),
        totalPropertyProfit = Some(20),
        totalUKOtherPropertyProfit = Some(30),
        totalForeignPropertyProfit = Some(40)
      )

      val json = Json.toJson(model)
      json.validate[IncomeSummaryTotals] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("totalSelfEmploymentProfit" -> "invalid").validate[IncomeSummaryTotals].isError mustBe true
    }
  }

  "PensionSavingsTaxCharges model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = PensionSavingsTaxCharges(
        totalPensionCharges = Some(123.45),
        totalTaxPaid = Some(234.41),
        totalPensionChargesDue = Some(345.67)
      )

      val json = Json.toJson(model)
      json.validate[PensionSavingsTaxCharges] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("totalPensionCharges" -> "invalid").validate[PensionSavingsTaxCharges].isError mustBe true
    }
  }

  "OtherIncome model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = OtherIncome(
        totalOtherIncome = 123.45
      )

      val json = Json.toJson(model)
      json.validate[OtherIncome] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("totalOtherIncome" -> "invalid").validate[OtherIncome].isError mustBe true
      Json.obj().validate[OtherIncome].isError mustBe true
    }
  }

  "TransitionProfit model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = TransitionProfit(
        totalTaxableTransitionProfit = Some(12300)
      )

      val json = Json.toJson(model)
      json.validate[TransitionProfit] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("totalTaxableTransitionProfit" -> "invalid").validate[TransitionProfit].isError mustBe true
    }
  }

  "HighIncomeChildBenefitCharge model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = HighIncomeChildBenefitCharge(
        adjustedNetIncome = 5000.99,
        amountOfChildBenefitReceived = 5000.99,
        incomeThreshold = 500,
        childBenefitChargeTaper = 100,
        rate = 10,
        highIncomeChildBenefitCharge = 600.88
      )

      val json = Json.toJson(model)
      json.validate[HighIncomeChildBenefitCharge] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("adjustedNetIncome" -> "invalid").validate[HighIncomeChildBenefitCharge].isError mustBe true
    }
  }

  "PensionContributionReliefs model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = PensionContributionReliefs(
        totalPensionContributionReliefs = 123.45,
        pensionContributionDetail = PensionContributionDetail(
          regularPensionContributions = Some(100),
          oneOffPensionContributionsPaid = Some(100)
        )
      )

      val json = Json.toJson(model)
      json.validate[PensionContributionReliefs] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("totalPensionContributionReliefs" -> "invalid").validate[PensionContributionReliefs].isError mustBe true
      Json.obj().validate[PensionContributionReliefs].isError mustBe true
    }
  }

  "PensionContributionDetail model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = PensionContributionDetail(
        regularPensionContributions = Some(100),
        oneOffPensionContributionsPaid = Some(100)
      )

      val json = Json.toJson(model)
      json.validate[PensionContributionDetail] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("regularPensionContributions" -> "invalid").validate[PensionContributionDetail].isError mustBe true
    }
  }

  "CodedOutUnderpayments model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = CodedOutUnderpayments(
        totalPayeUnderpayments = Some(123.45),
        payeUnderpaymentsDetail = Some(Seq(CodedOutUnderpaymentsDetail(
          amount = 100.99,
          relatedTaxYear = "23-24",
          source = Some("Customer")
        ))),
        totalSelfAssessmentUnderpayments = Some(234.56),
        totalCollectedSelfAssessmentUnderpayments = Some(345.67),
        totalUncollectedSelfAssessmentUnderpayments = Some(456.78),
        selfAssessmentUnderpaymentsDetail = Some(Seq(SelfAssessmentUnderpaymentsDetail(
          amount = 5000.99,
          relatedTaxYear = "23-24",
          saAccountingSystem = Some("SA"),
          source = Some("Source"),
          codingReference = Some("CodingReference"),
          collectedAmount = Some(100.99),
          uncollectedAmount = Some(200.99)
        ))),
        debt = Some(Seq(DebtDetail(
          amount = 4000,
          source = Some("Source"),
          collectedAmount = 100.78,
          uncollectedAmount = 200.99
        )))
        )

      val json = Json.toJson(model)
      json.validate[CodedOutUnderpayments] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("totalPayeUnderpayments" -> "invalid").validate[CodedOutUnderpayments].isError mustBe true
    }
  }

  "CodedOutUnderpaymentsDetail model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = CodedOutUnderpaymentsDetail(
        amount = 100.99,
        relatedTaxYear = "23-24",
        source = Some("Customer")
      )

      val json = Json.toJson(model)
      json.validate[CodedOutUnderpaymentsDetail] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("amount" -> "invalid").validate[CodedOutUnderpaymentsDetail].isError mustBe true
    }
  }

  "SelfAssessmentUnderpaymentsDetail model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = SelfAssessmentUnderpaymentsDetail(
        amount = 5000.99,
        relatedTaxYear = "23-24",
        saAccountingSystem = Some("SA"),
        source = Some("Source"),
        codingReference = Some("CodingReference"),
        collectedAmount = Some(100.99),
        uncollectedAmount = Some(200.99)
      )

      val json = Json.toJson(model)
      json.validate[SelfAssessmentUnderpaymentsDetail] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("amount" -> "invalid").validate[SelfAssessmentUnderpaymentsDetail].isError mustBe true
    }
  }
  
  "DebtDetail model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = DebtDetail(
        amount = 4000,
        source = Some("Source"),
        collectedAmount = 100.78,
        uncollectedAmount = 200.99
      )

      val json = Json.toJson(model)
      json.validate[DebtDetail] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      Json.obj("amount" -> "invalid").validate[DebtDetail].isError mustBe true
    }
  }

}
