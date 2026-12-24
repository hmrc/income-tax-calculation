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

package services

import connectors.hip.HipGetTaxYearOverviewConnector
import enums.TaxRegimeType
import models.hip.{TaxBalanceDetails, TaxpayerDetails, TaxYearOverview}
import models.{ErrorBodyModel, ErrorModel}
import play.api.http.Status.SERVICE_UNAVAILABLE
import testUtils.TestSuite
import uk.gov.hmrc.http.HeaderCarrier

import scala.concurrent.Future

class TaxYearOverviewServiceSpec extends TestSuite {
  private val connector = mock[HipGetTaxYearOverviewConnector]
  private val service = new TaxYearOverviewService(connector)
  private val overview = TaxYearOverview(
    TaxpayerDetails("AA123123A", "2025", TaxRegimeType.UK),
    TaxBalanceDetails(100, 1, 2, 103, 10, 0, 93)
  )

  "TaxYearOverviewService" should {
    "return the overview from the connector" in {
      (connector.getTaxYearOverviewSuccess(_: String, _: String)(_: HeaderCarrier))
        .expects("AA123123A", "2025", emptyHeaderCarrier)
        .returning(Future.successful(Right(overview)))

      await(service.getTaxYearOverview("AA123123A", "2025").value) mustBe Right(overview)
    }

    "preserve connector errors" in {
      val error = ErrorModel(SERVICE_UNAVAILABLE, ErrorBodyModel("SERVICE_UNAVAILABLE", "Unavailable"))
      (connector.getTaxYearOverviewSuccess(_: String, _: String)(_: HeaderCarrier))
        .expects("AA123123A", "2025", emptyHeaderCarrier)
        .returning(Future.successful(Left(error)))

      await(service.getTaxYearOverview("AA123123A", "2025").value) mustBe Left(error)
    }
  }
}
