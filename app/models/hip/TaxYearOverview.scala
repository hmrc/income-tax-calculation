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

import enums.TaxRegimeType
import play.api.libs.functional.syntax.*
import play.api.libs.json.*

final case class TaxYearOverview(
  taxpayerDetails: TaxpayerDetails,
  taxbalanceDetails: TaxBalanceDetails
)

object TaxYearOverview:
  given format: OFormat[TaxYearOverview] =
    OFormat(
      ((__ \ "success" \ "taxpayerDetails").read[TaxpayerDetails]
        ~ (__ \ "success" \ "taxbalanceDetails").read[TaxBalanceDetails]
      )(TaxYearOverview.apply),
      Json.writes[TaxYearOverview]
    )

final case class TaxpayerDetails(
  nino: String,
  taxYear: String,
  incomeTaxRegion: TaxRegimeType,
  utr: Option[String] = None
)

object TaxpayerDetails:
  given format: OFormat[TaxpayerDetails] =
    ((__ \ "nino").format[String]
      ~ (__ \ "taxYear").format[String]
      ~ (__ \ "incomeTaxRegion").format[TaxRegimeType]
      ~ (__ \ "utr").formatNullable[String]
    )(TaxpayerDetails.apply, taxpayer => (taxpayer.nino, taxpayer.taxYear, taxpayer.incomeTaxRegion, taxpayer.utr))

final case class TaxBalanceDetails(
  totalTaxAmount: BigDecimal,
  interest: BigDecimal,
  penalties: BigDecimal,
  subTotal: BigDecimal,
  totalPayments: BigDecimal,
  totalOtherAdjustments: BigDecimal,
  total: BigDecimal,
  taxOverpaidfromReturnfiled: Option[BigDecimal] = None,
  taxRepaid: Option[BigDecimal] = None
)

object TaxBalanceDetails:
  given format: OFormat[TaxBalanceDetails] =
    ((__ \ "totalTaxAmount").format[BigDecimal]
      ~ (__ \ "interest").format[BigDecimal]
      ~ (__ \ "penalties").format[BigDecimal]
      ~ (__ \ "subTotal").format[BigDecimal]
      ~ (__ \ "totalPayments").format[BigDecimal]
      ~ (__ \ "totalOtherAdjustments").format[BigDecimal]
      ~ (__ \ "total").format[BigDecimal]
      ~ (__ \ "taxOverpaidfromReturnfiled").formatNullable[BigDecimal]
      ~ (__ \ "taxRepaid").formatNullable[BigDecimal]
    )(TaxBalanceDetails.apply, details =>
      (details.totalTaxAmount, details.interest, details.penalties, details.subTotal,
        details.totalPayments, details.totalOtherAdjustments, details.total,
        details.taxOverpaidfromReturnfiled, details.taxRepaid)
    )
