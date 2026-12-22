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

package api

import com.github.tomakehurst.wiremock.client.WireMock.*
import helpers.WiremockSpec
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.http.Status.*
import play.api.libs.json.Json

class TaxYearOverviewITest extends AnyWordSpec with WiremockSpec with Matchers {
  private val nino = "AA123123A"
  private val url = s"/income-tax-calculation/tax-year-overviews/$nino/2025"
  private val hipPath = s"/etmp/RESTAdapter/itsa/tax-year-overviews/$nino"
  private val hipUrlPattern = s"$hipPath\\?taxYear=2025"
  private val mtditid = "mtditid" -> "555555555"
  private val authorization = "Authorization" -> "mock-bearer-token"
  
  private val overview = Json.parse(
    """{
      |  "success": {
      |    "taxpayerDetails": {"nino": "AA123123A", "taxYear": "2025", "incomeTaxRegion": "UK"},
      |    "taxbalanceDetails": {
      |      "totalTaxAmount": 100.25, "interest": 1.25, "penalties": 2.50, "subTotal": 104,
      |      "totalPayments": 10, "totalOtherAdjustments": 1, "total": 93
      |    }
      |  }
      |}""".stripMargin)
  private val expectedOverview = Json.parse(
    """{
      |  "taxpayerDetails": {"nino": "AA123123A", "taxYear": "2025", "incomeTaxRegion": "UK"},
      |  "taxbalanceDetails": {
      |    "totalTaxAmount": 100.25, "interest": 1.25, "penalties": 2.50, "subTotal": 104,
      |    "totalPayments": 10, "totalOtherAdjustments": 1, "total": 93
      |  }
      |}""".stripMargin)

  "GET tax-year-overviews" should {
    Seq(false, true).foreach { isAgent =>
      s"return the overview for an authorised ${if (isAgent) "agent" else "individual"}" in {
        if (isAgent) agentAuthorised() else authorised()
        stubGetWithResponseBody(hipUrlPattern, OK, overview.toString)

        val response = await(buildClient(url).withHttpHeaders(mtditid, authorization).get())

        response.status mustBe OK
        Json.parse(response.body) mustBe expectedOverview
        verify(getRequestedFor(urlPathEqualTo(hipPath)).withQueryParam("taxYear", equalTo("2025")))
      }
    }

    "preserve a downstream error status and body" in {
      authorised()
      val error = Json.obj("code" -> "SERVICE_UNAVAILABLE", "reason" -> "Unavailable")
      stubGetWithResponseBody(hipUrlPattern, SERVICE_UNAVAILABLE, error.toString)

      val response = await(buildClient(url).withHttpHeaders(mtditid, authorization).get())

      response.status mustBe SERVICE_UNAVAILABLE
      Json.parse(response.body) mustBe error
    }

    "return not found when HIP returns 404" in {
      authorised()
      stubGetWithResponseBody(hipUrlPattern, NOT_FOUND, "")

      val response = await(buildClient(url).withHttpHeaders(mtditid, authorization).get())

      response.status mustBe NOT_FOUND
      Json.parse(response.body) mustBe Json.obj("code" -> "404", "reason" -> "NOT FOUND")
    }

    "map a downstream 204 to not found" in {
      authorised()
      stubGetWithoutResponseBody(hipUrlPattern, NO_CONTENT)

      val response = await(buildClient(url).withHttpHeaders(mtditid, authorization).get())

      response.status mustBe NOT_FOUND
      Json.parse(response.body) mustBe Json.obj("code" -> "PARSING_ERROR", "reason" -> "Error parsing response from API")
    }

    "pass the tax year through and return downstream validation errors" in {
      authorised()
      val error = Json.obj("code" -> "INVALID_TAX_YEAR", "reason" -> "Invalid tax year")
      stubGetWithResponseBody(s"$hipPath\\?taxYear=invalid", BAD_REQUEST, error.toString)

      val response = await(buildClient(s"/income-tax-calculation/tax-year-overviews/$nino/invalid")
        .withHttpHeaders(mtditid, authorization).get())

      response.status mustBe BAD_REQUEST
      Json.parse(response.body) mustBe error
    }

    "pass the NINO through and return downstream validation errors" in {
      authorised()
      val error = Json.obj("code" -> "INVALID_NINO", "reason" -> "Invalid NINO")
      stubGetWithResponseBody("/etmp/RESTAdapter/itsa/tax-year-overviews/invalid\\?taxYear=2025", BAD_REQUEST, error.toString)

      val response = await(buildClient("/income-tax-calculation/tax-year-overviews/invalid/2025")
        .withHttpHeaders(mtditid, authorization).get())

      response.status mustBe BAD_REQUEST
      Json.parse(response.body) mustBe error
    }

    "reject requests without an MTDITID without calling HIP" in {
      val response = await(buildClient(url).withHttpHeaders(authorization).get())

      response.status mustBe UNAUTHORIZED
      verify(0, getRequestedFor(urlPathEqualTo(hipPath)))
    }

    "reject an unauthorised user without calling HIP" in {
      insufficientEnrolments()
      val response = await(buildClient(url).withHttpHeaders(mtditid, authorization).get())

      response.status mustBe UNAUTHORIZED
      verify(0, getRequestedFor(urlPathEqualTo(hipPath)))
    }
  }
}
