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

package connectors.httpParsers.hip

import enums.TaxRegimeType
import models.hip.{TaxBalanceDetails, TaxpayerDetails, TaxYearOverview}
import models.{ErrorBodyModel, ErrorModel}
import play.api.http.Status.*
import play.api.libs.json.{JsError, JsSuccess, Json}
import testUtils.TestSuite
import uk.gov.hmrc.http.HttpResponse

class HipGetTaxYearOverviewHttpParserSpec extends TestSuite {

  private val reads = HipGetTaxYearOverviewHttpParser.GetTaxYearOverviewHttpReads

  private val fullResponse =
    """{
      |  "success": {
      |    "taxpayerDetails": {"nino": "AB123456C", "taxYear": "2025", "utr": "1234567890", "incomeTaxRegion": "Scotland"},
      |    "taxbalanceDetails": {
      |      "totalTaxAmount": -100.25, "taxOverpaidfromReturnfiled": 12.34, "interest": 1.25, "penalties": 2.50,
      |      "subTotal": -96.50, "taxRepaid": 3.75, "totalPayments": 10.00, "totalOtherAdjustments": 1.00, "total": -111.25
      |    }
      |  }
      |}""".stripMargin

  private val fullModel = TaxYearOverview(
    TaxpayerDetails("AB123456C", "2025", TaxRegimeType.Scotland, Some("1234567890")),
    TaxBalanceDetails(BigDecimal("-100.25"), BigDecimal("1.25"), BigDecimal("2.50"), BigDecimal("-96.50"),
      BigDecimal("10.00"), BigDecimal("1.00"), BigDecimal("-111.25"), Some(BigDecimal("12.34")), Some(BigDecimal("3.75")))
  )

  private val minimalResponse =
    """{
      |  "success": {
      |    "taxpayerDetails": {"nino": "AB123456C", "taxYear": "2025", "incomeTaxRegion": "UK"},
      |    "taxbalanceDetails": {
      |      "totalTaxAmount": 0, "interest": 0, "penalties": 0, "subTotal": 0,
      |      "totalPayments": 0, "totalOtherAdjustments": 0, "total": 0
      |    }
      |  }
      |}""".stripMargin

  private val minimalModel = TaxYearOverview(
    TaxpayerDetails("AB123456C", "2025", TaxRegimeType.UK),
    TaxBalanceDetails(0, 0, 0, 0, 0, 0, 0)
  )

  "TaxYearOverview JSON format" should {
    "read the success wrapper and write flat JSON with and without optional fields" in {
      Seq(fullResponse -> fullModel, minimalResponse -> minimalModel).foreach { case (response, model) =>
        val json = Json.parse(response)
        val expected = (json \ "success").as[play.api.libs.json.JsObject]
        json.validate[TaxYearOverview] mustBe JsSuccess(model)
        Json.toJson(model) mustBe expected
      }
    }

    "reject missing or invalid required nested fields" in {
      val invalidResponses = Seq(
        """{}""",
        """{"taxpayerDetails": {}, "taxbalanceDetails": {}}""",
        """{"success": {}}""",
        """{"success": {"taxpayerDetails": {}, "taxbalanceDetails": {}}}""",
        """{"success": {"taxpayerDetails": "invalid", "taxbalanceDetails": {}}}"""
      )
      invalidResponses.foreach { response =>
        Json.parse(response).validate[TaxYearOverview] mustBe a[JsError]
      }
    }
  }

  "GetTaxYearOverviewHttpReads" should {
    "read a complete success response" in {
      reads.read("GET", "url", HttpResponse(OK, fullResponse)) mustBe Right(fullModel)
    }

    "read a success response without optional fields" in {
      reads.read("GET", "url", HttpResponse(OK, minimalResponse)) mustBe Right(minimalModel)
    }

    "return a parsing error for an invalid success response" in {
      val result = reads.read("GET", "url", HttpResponse(OK, """{"success": {}}"""))
      result match {
        case Left(ErrorModel(INTERNAL_SERVER_ERROR, ErrorBodyModel("PARSING_ERROR", reason))) =>
          reason must include("Error parsing response from API")
        case other => fail(s"Expected parsing error, got $other")
      }
    }

    "return not found without parsing its response body" in {
      reads.read("GET", "url", HttpResponse(NOT_FOUND, "")) mustBe
        Left(ErrorModel(NOT_FOUND, ErrorBodyModel("404", "NOT FOUND")))
    }

    "preserve HIP error responses for known and unexpected statuses" in {
      val body = """{"code": "ERROR_CODE", "reason": "An error occurred"}"""
      Seq(BAD_REQUEST, CONFLICT, UNPROCESSABLE_ENTITY, INTERNAL_SERVER_ERROR, SERVICE_UNAVAILABLE, FORBIDDEN).foreach { status =>
        reads.read("GET", "url", HttpResponse(status, body)) mustBe
          Left(ErrorModel(status, ErrorBodyModel("ERROR_CODE", "An error occurred")))
      }
    }

    "return a parsing error for a malformed error response" in {
      reads.read("GET", "url", HttpResponse(SERVICE_UNAVAILABLE, "{")) mustBe
        Left(ErrorModel(SERVICE_UNAVAILABLE, ErrorBodyModel.parsingError()))
    }
  }
}
