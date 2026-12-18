/*
 * Copyright 2024 HM Revenue & Customs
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

package models.incomeSourceDetails

import models.core.AccountingPeriodModel
import play.api.libs.json.*
import testConstants.BusinessDetailsTestConstants.{testBusinessDetailsJson, testBusinessDetailsModel, testBusinessDetailsToJson, testMinimumBusinessDetailsJson, testMinimumBusinessDetailsModel}
import testUtils.TestSuite

import java.time.LocalDate

class BusinessDetailsModelSpec extends TestSuite {

  "The BusinessDetailsModel" should {

    "read from DES Json with all fields" in {
      Json.fromJson(testBusinessDetailsJson)(BusinessDetailsModel.desReads) mustBe JsSuccess(testBusinessDetailsModel)
    }

    "read from DES Json with minimum fields" in {
      Json.fromJson(testMinimumBusinessDetailsJson)(BusinessDetailsModel.desReads) mustBe JsSuccess(testMinimumBusinessDetailsModel)
    }

    "write to Json" in {
      Json.toJson(testBusinessDetailsModel) mustBe testBusinessDetailsToJson
    }

  }

  "IncomeSourceDetailsModel" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = IncomeSourceDetailsModel(
        processingDate = "2024-01-01T00:00:00Z",
        taxPayerDisplayResponse = TaxPayerDisplayResponse(
          nino = "AA123456A",
          mtdbsa = "XAIT00000000000",
          yearOfMigration = Some("2024"),
          businesses = List(BusinessDetailsModel(
            incomeSourceId = "incomeSourceId",
            accountingPeriod = AccountingPeriodModel(
              start = LocalDate.of(2024, 1, 1),
              end = LocalDate.of(2024, 12, 31)
            ),
            firstAccountingPeriodEndDate = Some(LocalDate.of(2024, 12, 31))
          )),
          property = Some(PropertyDetailsModel(
            incomeSourceId = "incomeSourceId",
            accountingPeriod = AccountingPeriodModel(
              start = LocalDate.of(2024, 1, 1),
              end = LocalDate.of(2024, 12, 31)
            ),
            firstAccountingPeriodEndDate = Some(LocalDate.of(2024, 12, 31))
          ))
        )
      )

      val json = Json.obj(
        "processingDate" -> "2024-01-01T00:00:00Z",
        "taxPayerDisplayResponse" -> Json.obj(
          "nino" -> "AA123456A",
          "mtdId" -> "XAIT00000000000",
          "yearOfMigration" -> "2024",
          "businessData" -> Json.arr(Json.obj(
            "incomeSourceId" -> "incomeSourceId",
            "accountingPeriodStartDate" -> "2024-01-01",
            "accountingPeriodEndDate" -> "2024-12-31",
            "firstAccountingPeriodEndDate" -> "2024-12-31"
          )),
          "propertyData" -> Json.arr(Json.obj(
            "incomeSourceId" -> "incomeSourceId",
            "accountingPeriodStartDate" -> "2024-01-01",
            "accountingPeriodEndDate" -> "2024-12-31",
            "firstAccountingPeriodEndDate" -> "2024-12-31"
          ))
        )
      )

      json.validate[IncomeSourceDetailsModel](IncomeSourceDetailsModel.desReads) mustBe JsSuccess(model)

    }

    "return an error when deserialising invalid JSON" in {
      val invalidJson = Json.obj(
        "processingDate" -> "2024-01-01T00:00:00Z",
        "taxPayerDisplayResponse" -> "invalid"
      )

      invalidJson.validate[IncomeSourceDetailsModel].isError mustBe true
    }
  }
}
