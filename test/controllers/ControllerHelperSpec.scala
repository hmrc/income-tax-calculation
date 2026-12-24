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

package controllers

import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec

class ControllerHelperSpec extends AnyWordSpec with Matchers {
  "isDownstreamTimeout" should {
    "recognise 499, 502 and 503" in {
      Seq(499, 502, 503).foreach(status => ControllerHelper.isDownstreamTimeout(status) mustBe true)
    }

    "reject other statuses" in {
      Seq(0, 200, 400, 498, 500, 501, 504, 599).foreach { status =>
        ControllerHelper.isDownstreamTimeout(status) mustBe false
      }
    }
  }
}
