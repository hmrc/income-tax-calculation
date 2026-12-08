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

package enums

import play.api.libs.json.{JsError, JsString, JsSuccess, Reads, Writes}

enum TaxRegimeType:
  case UK, Scotland, Wales

object TaxRegimeType:
  private val byString: Map[String, TaxRegimeType] =
    TaxRegimeType.values.map(ct => ct.toString -> ct).toMap

  given reads: Reads[TaxRegimeType] =
    Reads {
      case JsString(value) =>
        byString.get(value)
          .map(JsSuccess(_))
          .getOrElse(JsError(s"Unknown TaxRegimeType: $value"))

      case _ =>
        JsError("taxRegimeType must be a string")
    }

  given writes: Writes[TaxRegimeType] =
    Writes(t => JsString(t.toString))

end TaxRegimeType