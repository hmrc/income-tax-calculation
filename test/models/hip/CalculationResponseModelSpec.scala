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

import enums.IsMTD
import play.api.libs.json.*
import testUtils.TestSuite

import java.time.LocalDate

class CalculationResponseModelSpec extends TestSuite {

  "LiabilityCalculationError model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = LiabilityCalculationError(500, "Internal Server Error")
      val json = Json.toJson(model)

      json.validate[LiabilityCalculationError] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      val invalidJson = Json.obj("status" -> "invalid", "message" -> 123)

      invalidJson.validate[LiabilityCalculationError].isError mustBe true
    }
  }

  "CalculationHipResponseModel model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = CalculationHipResponseModel(
        metadata = Metadata(
          calculationTimestamp = Some("2026-01-01T00:00:00Z"),
          calculationType = "final",
          calculationReason = "annual",
          periodFrom = LocalDate.of(2025, 4, 6),
          periodTo = LocalDate.of(2026, 4, 5)
        ),
        inputs = Inputs(
          personalInformation = PersonalInformation(
            taxRegime = "SA",
            class2VoluntaryContributions = Some(true)
          )
        ),
        calculation = None,
        messages = None,
        submissionChannel = Some(IsMTD)
      )

      val json = Json.toJson(model)

      json.validate[CalculationHipResponseModel] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      val invalidJson = Json.obj(
        "metadata" -> Json.obj(
          "calculationTimestamp" -> "invalid-timestamp",
          "calculationType" -> 123,
          "calculationReason" -> true,
          "periodFrom" -> "2025-04-06",
          "periodTo" -> "2026-04-05"
        ),
        "inputs" -> Json.obj(
          "personalInformation" -> Json.obj(
            "taxRegime" -> 456,
            "class2VoluntaryContributions" -> "not-a-boolean"
          )
        ),
        "calculation" -> JsNull,
        "messages" -> JsNull,
        "submissionChannel" -> 789
      )

      invalidJson.validate[CalculationHipResponseModel].isError mustBe true
    }
  }

  "Metadata model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = Metadata(
        calculationTimestamp = Some("2026-01-01T00:00:00Z"),
        calculationType = "final",
        calculationReason = "annual",
        periodFrom = LocalDate.of(2025, 4, 6),
        periodTo = LocalDate.of(2026, 4, 5)
      )
      val json = Json.toJson(model)

      json.validate[Metadata] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      val invalidJson = Json.obj(
        "calculationTimestamp" -> "invalid-timestamp",
        "calculationType" -> 123,
        "calculationReason" -> true,
        "periodFrom" -> "2025-04-06",
        "periodTo" -> "2026-04-05"
      )

      invalidJson.validate[Metadata].isError mustBe true
    }
  }

  "PersonalInformation model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = PersonalInformation(
        taxRegime = "SA",
        class2VoluntaryContributions = Some(true)
      )
      val json = Json.toJson(model)

      json.validate[PersonalInformation] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      val invalidJson = Json.obj(
        "taxRegime" -> 456,
        "class2VoluntaryContributions" -> "not-a-boolean"
      )

      invalidJson.validate[PersonalInformation].isError mustBe true
    }
  }

  "SubmissionPeriod model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = SubmissionPeriod(
        startDate = LocalDate.of(2025, 4, 6),
        endDate = LocalDate.of(2026, 4, 5),
        receivedDateTime = "2026-01-01T00:00:00Z",
        submissionId = Some("submission-id")
      )
      val json = Json.toJson(model)

      json.validate[SubmissionPeriod] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      val invalidJson = Json.obj(
        "startDate" -> "invalid-date",
        "endDate" -> "2026-04-05",
        "receivedDateTime" -> 123,
        "submissionId" -> true
      )

      invalidJson.validate[SubmissionPeriod].isError mustBe true
    }
  }

  "BusinessIncomeSource model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = BusinessIncomeSource(
        submissionPeriods = Some(Seq(
          SubmissionPeriod(
            startDate = LocalDate.of(2025, 4, 6),
            endDate = LocalDate.of(2026, 4, 5),
            receivedDateTime = "2026-01-01T00:00:00Z",
            submissionId = Some("submission-id")
          )
        ))
      )
      val json = Json.toJson(model)

      json.validate[BusinessIncomeSource] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      val invalidJson = Json.obj(
        "submissionPeriods" -> Json.arr(
          Json.obj(
            "startDate" -> "invalid-date",
            "endDate" -> "2026-04-05",
            "receivedDateTime" -> 123,
            "submissionId" -> true
          )
        )
      )

      invalidJson.validate[BusinessIncomeSource].isError mustBe true
    }
  }

  "IncomeSources model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = IncomeSources(
        businessIncomeSources = Some(Seq(
          BusinessIncomeSource(
            submissionPeriods = Some(Seq(
              SubmissionPeriod(
                startDate = LocalDate.of(2025, 4, 6),
                endDate = LocalDate.of(2026, 4, 5),
                receivedDateTime = "2026-01-01T00:00:00Z",
                submissionId = Some("submission-id")
              )
            ))
          )
        ))
      )
      val json = Json.toJson(model)

      json.validate[IncomeSources] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      val invalidJson = Json.obj(
        "businessIncomeSources" -> Json.arr(
          Json.obj(
            "submissionPeriods" -> Json.arr(
              Json.obj(
                "startDate" -> "invalid-date",
                "endDate" -> "2026-04-05",
                "receivedDateTime" -> 123,
                "submissionId" -> true
              )
            )
          )
        )
      )

      invalidJson.validate[IncomeSources].isError mustBe true
    }
  }

  "Inputs model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = Inputs(
        personalInformation = PersonalInformation(
          taxRegime = "SA",
          class2VoluntaryContributions = Some(true)
        ),
        incomeSources = Some(IncomeSources(
          businessIncomeSources = Some(Seq(
            BusinessIncomeSource(
              submissionPeriods = Some(Seq(
                SubmissionPeriod(
                  startDate = LocalDate.of(2025, 4, 6),
                  endDate = LocalDate.of(2026, 4, 5),
                  receivedDateTime = "2026-01-01T00:00:00Z",
                  submissionId = Some("submission-id")
                )
              ))
            )
          ))
        ))
      )
      val json = Json.toJson(model)

      json.validate[Inputs] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      val invalidJson = Json.obj(
        "personalInformation" -> Json.obj(
          "taxRegime" -> 456,
          "class2VoluntaryContributions" -> "not-a-boolean"
        ),
        "incomeSources" -> Json.obj(
          "businessIncomeSources" -> Json.arr(
            Json.obj(
              "submissionPeriods" -> Json.arr(
                Json.obj(
                  "startDate" -> "invalid-date",
                  "endDate" -> "2026-04-05",
                  "receivedDateTime" -> 123,
                  "submissionId" -> true
                )
              )
            )
          )
        )
      )

      invalidJson.validate[Inputs].isError mustBe true
    }
  }

  "Message model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = Message(
        id = "12345",
        text = "message"
      )
      val json = Json.toJson(model)

      json.validate[Message] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      val invalidJson = Json.obj(
        "id" -> 123,
        "text" -> true
      )

      invalidJson.validate[Message].isError mustBe true
    }
  }

  "CustomerServiceMessage model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = CustomerServiceMessage(
        text = "customer service message"
      )
      val json = Json.toJson(model)

      json.validate[CustomerServiceMessage] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      val invalidJson = Json.obj(
        "text" -> 12,
      )

      invalidJson.validate[CustomerServiceMessage].isError mustBe true
    }
  }
  
  "Messages model" should {

    "have valid JSON serialisation and deserialisation" in {
      val model = Messages(
        info = Some(Seq(Message("1", "info message"))),
        warnings = Some(Seq(Message("2", "warning message"))),
        errors = Some(Seq(Message("3", "error message"))),
        customerServiceMessages = Some(Seq(CustomerServiceMessage("customer service message")))
      )
      val json = Json.toJson(model)

      json.validate[Messages] mustBe JsSuccess(model)
    }

    "return an error when deserialising invalid JSON" in {
      val invalidJson = Json.obj(
        "info" -> Json.arr(Json.obj("id" -> 1, "text" -> true)),
        "warnings" -> Json.arr(Json.obj("id" -> 2, "text" -> false)),
        "errors" -> Json.arr(Json.obj("id" -> 3, "text" -> 123)),
        "customerServiceMessages" -> Json.arr(Json.obj("text" -> 456))
      )

      invalidJson.validate[Messages].isError mustBe true
    }
  }

}
