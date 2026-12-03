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

package connectors.hip

import com.github.tomakehurst.wiremock.client.WireMock.*
import enums.TaxRegimeType
import helpers.WiremockSpec
import models.hip.{TaxBalanceDetails, TaxpayerDetails, TaxYearOverview}
import models.{ErrorBodyModel, ErrorModel}
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.http.Status.{OK, SERVICE_UNAVAILABLE}
import uk.gov.hmrc.http.HeaderCarrier

class HipGetTaxYearOverviewConnectorISpec extends AnyWordSpec with WiremockSpec with Matchers {

  private implicit val hc: HeaderCarrier = HeaderCarrier()
  private lazy val connector = app.injector.instanceOf[HipGetTaxYearOverviewConnector]
  private val path = "/etmp/RESTAdapter/itsa/tax-year-overviews/AB123456C"
  private val urlPattern = s"$path\\?taxYear=2025"

  "HipGetTaxYearOverviewConnector" should {
    "decode a tax year overview from HIP" in {
      val response =
        """{
          |  "success": {
          |    "taxpayerDetails": {"nino": "AB123456C", "taxYear": "2025", "incomeTaxRegion": "Wales"},
          |    "taxbalanceDetails": {
          |      "totalTaxAmount": 100.25, "interest": 1.25, "penalties": 2.50, "subTotal": 104,
          |      "totalPayments": 10, "totalOtherAdjustments": 1, "total": 93
          |    }
          |  }
          |}""".stripMargin
      val expected = TaxYearOverview(
        TaxpayerDetails("AB123456C", "2025", TaxRegimeType.Wales),
        TaxBalanceDetails(BigDecimal("100.25"), BigDecimal("1.25"), BigDecimal("2.50"), 104, 10, 1, 93)
      )
      stubGetWithResponseBody(urlPattern, OK, response)

      await(connector.getTaxYearOverviewSuccess("AB123456C", "2025")) mustBe Right(expected)
      verify(getRequestedFor(urlPathEqualTo(path))
        .withQueryParam("taxYear", equalTo("2025"))
        .withHeader("Authorization", matching("Basic .+"))
        .withHeader("CorrelationId", matching(".+")))
    }

    "return a HIP error" in {
      stubGetWithResponseBody(urlPattern, SERVICE_UNAVAILABLE, """{"code":"SERVICE_UNAVAILABLE","reason":"Unavailable"}""")

      await(connector.getTaxYearOverviewSuccess("AB123456C", "2025")) mustBe
        Left(ErrorModel(SERVICE_UNAVAILABLE, ErrorBodyModel("SERVICE_UNAVAILABLE", "Unavailable")))
    }
  }
}
