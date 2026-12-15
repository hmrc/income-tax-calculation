/*
 * Copyright 2025 HM Revenue & Customs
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

package models.hip.calculation

import models.hip.calculation.taxCalculation.TaxCalculation
import play.api.libs.functional.syntax.*
import play.api.libs.json.*

case class Calculation(allowancesAndDeductions: Option[AllowancesAndDeductions],
                       reliefs: Option[Reliefs],
                       taxDeductedAtSource: Option[TaxDeductedAtSource],
                       giftAid: Option[GiftAid],
                       marriageAllowanceTransferredIn: Option[MarriageAllowanceTransferredIn],
                       studentLoans: Option[Seq[StudentLoan]],
                       codedOutUnderpayments: Option[CodedOutUnderpayments],
                       employmentAndPensionsIncome: Option[EmploymentAndPensionsIncome],
                       employmentExpenses: Option[EmploymentExpenses],
                       stateBenefitsIncome: Option[StateBenefitsIncome],
                       shareSchemesIncome: Option[ShareSchemesIncome],
                       foreignIncome: Option[ForeignIncome],
                       chargeableEventGainsIncome: Option[ChargeableEventGainsIncome],
                       savingsAndGainsIncome: Option[SavingsAndGainsIncome],
                       dividendsIncome: Option[DividendsIncome],
                       partnerIncome: Option[PartnerIncome],
                       incomeSummaryTotals: Option[IncomeSummaryTotals],
                       taxCalculation: Option[TaxCalculation],
                       endOfYearEstimate: Option[EndOfYearEstimate],
                       pensionSavingsTaxCharges: Option[PensionSavingsTaxCharges],
                       otherIncome: Option[OtherIncome],
                       transitionProfit: Option[TransitionProfit],
                       highIncomeChildBenefitCharge: Option[HighIncomeChildBenefitCharge],
                       pensionContributionReliefs: Option[PensionContributionReliefs]
                      )

object Calculation {
  implicit val format: OFormat[Calculation] = Json.format[Calculation]
}

case class GiftAid(grossGiftAidPayments: Int, giftAidTax: BigDecimal)

object GiftAid {
  implicit val format: OFormat[GiftAid] = Json.format[GiftAid]
}

case class MarriageAllowanceTransferredIn(amount: Option[BigDecimal] = None)

object MarriageAllowanceTransferredIn {
  implicit val format: OFormat[MarriageAllowanceTransferredIn] = Json.format[MarriageAllowanceTransferredIn]
}

case class StudentLoan(planType: String,
                       studentLoanTotalIncomeAmount: BigDecimal,
                       studentLoanChargeableIncomeAmount: BigDecimal,
                       studentLoanRepaymentAmount: BigDecimal,
                       studentLoanRepaymentAmountNetOfDeductions: BigDecimal,
                       studentLoanApportionedIncomeThreshold: Int,
                       studentLoanRate: BigDecimal
                      )

object StudentLoan {
  implicit val writes: Writes[StudentLoan] = Json.writes[StudentLoan]

  implicit val reads: Reads[StudentLoan] = (
    (__ \ "planType").read[String] and
      (__ \ "studentLoanTotalIncomeAmount").read[BigDecimal] and
      (__ \ "studentLoanChargeableIncomeAmount").read[BigDecimal] and
      (__ \ "studentLoanRepaymentAmount").read[BigDecimal] and
      (__ \ "studentLoanRepaymentAmountNetOfDeductions").read[BigDecimal] and
      (__ \ "studentLoanApportionedIncomeThreshold").read[Int] and
      (__ \ "studentLoanRate").read[BigDecimal])(StudentLoan.apply _)
}

case class EmploymentAndPensionsIncome(totalPayeEmploymentAndLumpSumIncome: Option[BigDecimal] = None,
                                       totalOccupationalPensionIncome: Option[BigDecimal] = None,
                                       totalBenefitsInKind: Option[BigDecimal] = None
                                      )

object EmploymentAndPensionsIncome {
  implicit val writes: Writes[EmploymentAndPensionsIncome] = Json.writes[EmploymentAndPensionsIncome]

  implicit val reads: Reads[EmploymentAndPensionsIncome] = (
    (__ \ "totalPayeEmploymentAndLumpSumIncome").readNullable[BigDecimal] and
      (__ \ "totalOccupationalPensionIncome").readNullable[BigDecimal] and
      (__ \ "totalBenefitsInKind").readNullable[BigDecimal])(EmploymentAndPensionsIncome.apply _)
}

case class EmploymentExpenses(totalEmploymentExpenses: Option[BigDecimal] = None)

object EmploymentExpenses {
  implicit val format: OFormat[EmploymentExpenses] = Json.format[EmploymentExpenses]
}

case class StateBenefitsIncome(totalStateBenefitsIncome: Option[BigDecimal] = None,
                               totalStateBenefitsIncomeExcStatePensionLumpSum: Option[BigDecimal] = None
                              )

object StateBenefitsIncome {
  implicit val writes: Writes[StateBenefitsIncome] = Json.writes[StateBenefitsIncome]

  implicit val reads: Reads[StateBenefitsIncome] = (
    (__ \ "totalStateBenefitsIncome").readNullable[BigDecimal] and
      (__ \ "totalStateBenefitsIncomeExcStatePensionLumpSum").readNullable[BigDecimal])(StateBenefitsIncome.apply _)
}

case class ShareSchemesIncome(totalIncome: BigDecimal)

object ShareSchemesIncome {
  implicit val format: OFormat[ShareSchemesIncome] = Json.format[ShareSchemesIncome]
}

case class ForeignIncome(
                          chargeableOverseasPensionsStateBenefitsRoyalties: Option[BigDecimal] = None,
                          chargeableAllOtherIncomeReceivedWhilstAbroad: Option[BigDecimal] = None,
                          overseasIncomeAndGains: Option[OverseasIncomeAndGains],
                          totalForeignBenefitsAndGifts: Option[BigDecimal] = None
                        )

object ForeignIncome {
  implicit val writes: Writes[ForeignIncome] = Json.writes[ForeignIncome]

  implicit val reads: Reads[ForeignIncome] = (
    (__ \ "chargeableOverseasPensionsStateBenefitsRoyalties").readNullable[BigDecimal] and
      (__ \ "chargeableAllOtherIncomeReceivedWhilstAbroad").readNullable[BigDecimal] and
      (__ \ "overseasIncomeAndGains").readNullable[OverseasIncomeAndGains] and
      (__ \ "totalForeignBenefitsAndGifts").readNullable[BigDecimal])(ForeignIncome.apply _)
}

case class OverseasIncomeAndGains(gainAmount: BigDecimal)

object OverseasIncomeAndGains {
  implicit val format: OFormat[OverseasIncomeAndGains] = Json.format[OverseasIncomeAndGains]
}

case class ChargeableEventGainsIncome(totalOfAllGains: Int)

object ChargeableEventGainsIncome {
  implicit val format: OFormat[ChargeableEventGainsIncome] = Json.format[ChargeableEventGainsIncome]
}

case class SavingsAndGainsIncome(chargeableForeignSavingsAndGains: Option[Int] = None,
                                 totalUkSavingsAndGains: Option[Int] = None)

object SavingsAndGainsIncome {
  implicit val format: OFormat[SavingsAndGainsIncome] = Json.format[SavingsAndGainsIncome]
}

case class DividendsIncome(totalUkDividends: Option[Int] = None, chargeableForeignDividends: Option[Int] = None)

object DividendsIncome {
  implicit val format: OFormat[DividendsIncome] = Json.format[DividendsIncome]
}

case class PartnerIncome(totalPartnerIncome: BigDecimal)

object PartnerIncome {
  implicit val format: OFormat[PartnerIncome] = Json.format[PartnerIncome]
}

case class IncomeSummaryTotals(
                                totalSelfEmploymentProfit: Option[Int] = None,
                                totalPropertyProfit: Option[Int] = None,
                                totalUKOtherPropertyProfit: Option[Int] = None,
                                totalForeignPropertyProfit: Option[Int] = None
                              )

object IncomeSummaryTotals {
  implicit val writes: Writes[IncomeSummaryTotals] = Json.writes[IncomeSummaryTotals]

  implicit val reads: Reads[IncomeSummaryTotals] = (
    (__ \ "totalSelfEmploymentProfit").readNullable[Int] and
      (__ \ "totalPropertyProfit").readNullable[Int] and
      (__ \ "totalUKOtherPropertyProfit").readNullable[Int] and
      (__ \ "totalForeignPropertyProfit").readNullable[Int])(IncomeSummaryTotals.apply _)

}

case class PensionSavingsTaxCharges(totalPensionCharges: Option[BigDecimal] = None,
                                    totalTaxPaid: Option[BigDecimal] = None,
                                    totalPensionChargesDue: Option[BigDecimal] = None
                                   )

object PensionSavingsTaxCharges {
  implicit val format: OFormat[PensionSavingsTaxCharges] = Json.format[PensionSavingsTaxCharges]
}

case class OtherIncome(totalOtherIncome: BigDecimal)

object OtherIncome {
  implicit val format: OFormat[OtherIncome] = Json.format[OtherIncome]
}

case class TransitionProfit(totalTaxableTransitionProfit: Option[Int] = None)

object TransitionProfit {
  implicit val format: OFormat[TransitionProfit] = Json.format[TransitionProfit]
}


case class HighIncomeChildBenefitCharge(adjustedNetIncome: BigDecimal,
                                        amountOfChildBenefitReceived: BigDecimal,
                                        incomeThreshold: BigDecimal,
                                        childBenefitChargeTaper: BigDecimal,
                                        rate: Short,
                                        highIncomeChildBenefitCharge: BigDecimal)

object HighIncomeChildBenefitCharge {
  implicit val format: OFormat[HighIncomeChildBenefitCharge] = Json.format[HighIncomeChildBenefitCharge]
}

case class PensionContributionReliefs(totalPensionContributionReliefs: BigDecimal,
                                      pensionContributionDetail: PensionContributionDetail)

object PensionContributionReliefs {
  implicit val format: OFormat[PensionContributionReliefs] = Json.format[PensionContributionReliefs]
}

case class PensionContributionDetail(regularPensionContributions: Option[BigDecimal],
                                     oneOffPensionContributionsPaid: Option[BigDecimal])

object PensionContributionDetail {
  implicit val format: OFormat[PensionContributionDetail] = Json.format[PensionContributionDetail]
}

case class CodedOutUnderpayments(totalPayeUnderpayments: Option[BigDecimal],
                                 payeUnderpaymentsDetail: Option[Seq[CodedOutUnderpaymentsDetail]],
                                 totalSelfAssessmentUnderpayments: Option[BigDecimal],
                                 totalCollectedSelfAssessmentUnderpayments: Option[BigDecimal],
                                 totalUncollectedSelfAssessmentUnderpayments: Option[BigDecimal],
                                 selfAssessmentUnderpaymentsDetail: Option[Seq[SelfAssessmentUnderpaymentsDetail]],
                                 debt: Option[Seq[DebtDetail]]
                                )

object CodedOutUnderpayments {
  implicit val format: OFormat[CodedOutUnderpayments] = Json.format[CodedOutUnderpayments]
}

case class CodedOutUnderpaymentsDetail(amount: BigDecimal, relatedTaxYear: String, source: Option[String])

object CodedOutUnderpaymentsDetail {
  implicit val format: OFormat[CodedOutUnderpaymentsDetail] = Json.format[CodedOutUnderpaymentsDetail]
}

case class SelfAssessmentUnderpaymentsDetail(amount: BigDecimal,
                                             relatedTaxYear: String,
                                             saAccountingSystem: Option[String],
                                             source: Option[String],
                                             codingReference: Option[String],
                                             collectedAmount: Option[BigDecimal],
                                             uncollectedAmount: Option[BigDecimal])

object SelfAssessmentUnderpaymentsDetail {
  implicit val format: OFormat[SelfAssessmentUnderpaymentsDetail] = Json.format[SelfAssessmentUnderpaymentsDetail]
}

case class DebtDetail(amount: BigDecimal, source: Option[String], collectedAmount: BigDecimal, uncollectedAmount: BigDecimal)

object DebtDetail {
  implicit val format: OFormat[DebtDetail] = Json.format[DebtDetail]
}