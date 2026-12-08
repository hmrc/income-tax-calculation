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

package services

import cats.data.EitherT
import config.AppConfig
import connectors.hip.{HipCalculationLegacyListConnector, HipGetCalculationListConnector, HipGetCalculationsDataConnector, HipGetTaxLiabilitySummaryDataSA302Connector}
import connectors.httpParsers.CalculationDetailsHttpParser.CalculationDetailResponse
import connectors.httpParsers.hip.HipGetCalculationDetailsHttpParser.HipGetCalculationDetailsResponse
import connectors.{CalculationDetailsConnectorLegacy, GetCalculationListConnector}
import enums.*
import models.calculation.CalcType.postFinalisationAllowedTypes
import models.hip.taxLiabilitySummaryDataSA302.TaxLiabilitySummaryDataSA302Model
import models.{CalculationListResponseModel, ErrorBodyModel, ErrorModel, GetCalculationListModel}
import play.api.Logging
import play.api.http.Status.*
import play.api.libs.json.{JsValue, Json}
import service.CalculationResult
import uk.gov.hmrc.http.HeaderCarrier
import utils.TaxYear

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

//noinspection ScalaStyle
class GetCalculationDetailsService @Inject()(calculationDetailsConnectorLegacy: CalculationDetailsConnectorLegacy,
                                             listCalculationDetailsConnector: GetCalculationListConnector,
                                             calcListHipLegacyConnector: HipCalculationLegacyListConnector,
                                             hipGetCalculationsDataConnector: HipGetCalculationsDataConnector,
                                             hipGetCalculationListConnector: HipGetCalculationListConnector,
                                             hipGetTaxLiabilitySummaryDataSA302Connector: HipGetTaxLiabilitySummaryDataSA302Connector,
                                             val appConfig: AppConfig)(implicit ec: ExecutionContext) extends Logging {

  private val taxYear2024: Int = TaxYear.taxYear2024

  def getCalculationListResponse(nino: String, taxYear: String)(implicit hc: HeaderCarrier): CalculationResult[CalculationListResponseModel] = {
    getCalculationList(nino, Some(taxYear)).map {
      calculationList => CalculationListResponseModel(calculationList.map(_.updateCalcTypeAndCrystallisedIfReq()))
    }
  }

  def getCalculationList(nino: String,
                         taxYearOption: Option[String],
                         calculationRecord: Option[String] = None
                        )(implicit hc: HeaderCarrier): CalculationResult[Seq[GetCalculationListModel]] = EitherT {
    val yearOpt = taxYearOption.flatMap(_.toIntOption)

    yearOpt match {
      case Some(year) if year >= TaxYear.taxYear2026 =>
        val taxYear = year.toString
        logger.info(s"[GetCalculationDetailsService][getCalculationList] taxYear=$taxYear route=2083")
        listCalculationDetailsConnector.getCalculationList2083(nino, taxYear)
      case Some(year) if year >= taxYear2024 && calculationRecord.isDefined =>
        val taxYear = year.toString
        logger.info(s"[GetCalculationDetailsService][getCalculationList] taxYear=$taxYear route=2150")
        listCalculationDetailsConnector.getCalculationList2150(nino, taxYear)
      case Some(year) if year >= taxYear2024 =>
        val taxYear = year.toString
        logger.info(s"[GetCalculationDetailsService][getCalculationList] taxYear=$taxYear route=5624")
        hipGetCalculationListConnector.getCalculationList5624(nino, taxYear)
      case _ =>
        logger.info(s"[GetCalculationDetailsService][getCalculationList] taxYear=$taxYearOption route=legacy")
        calcListHipLegacyConnector.calcList(nino, taxYearOption)
    }
  }

  def getCalculationDetails(
                             nino: String,
                             taxYearOption: Option[String],
                             calculationRecord: Option[String]
                           )(implicit hc: HeaderCarrier): CalculationResult[JsValue] = {

    for {
      calcList <- getCalculationList(nino, taxYearOption, calculationRecord)
      optCalcRecord <- getCalculationRecord(nino, calcList, taxYearOption, calculationRecord)
      optSubmissionChannel <- determineSubmissionChannel(optCalcRecord.flatMap(_.calculationTrigger))
      calculationDetailsResponse <- getCalculationDetailsByCalcId(nino, optCalcRecord.map(_.calculationId), taxYearOption, optSubmissionChannel)
    } yield calculationDetailsResponse
  }

  def determineSubmissionChannel(calculationTrigger: Option[CalculationTrigger]): CalculationResult[Option[SubmissionChannel]] = {
    EitherT.right(
      Future(
        calculationTrigger.map {
          case CesaSAReturn2083 | CesaSAReturn2150 => IsLegacyWithCesa
          case _ => IsMTD
        }
      )
    )
  }

  def getCalculationDetailsByCalcId(
                                     nino: String,
                                     calcIdOpt: Option[String],
                                     taxYear: Option[String],
                                     submissionChannel: Option[SubmissionChannel]
                                   )(implicit hc: HeaderCarrier): CalculationResult[JsValue] = EitherT {

    def handleResponsePartialF(log: String): PartialFunction[CalculationDetailResponse, Either[ErrorModel, JsValue]] = {
      case Right(value) =>
        val response = value.copy(submissionChannel = submissionChannel)
        logger.info(s"[getCalculationDetailsByCalcId][handleResponsePartialF] $log \n" + Json.toJson(response).toString + "\n")
        Right(Json.toJson(response))
      case Left(error) =>
        Left(error)
    }

    def handleResponsePartialFHip(log: String): PartialFunction[HipGetCalculationDetailsResponse, Either[ErrorModel, JsValue]] = {
      case Right(value) =>
        val response = value.copy(submissionChannel = submissionChannel)
        logger.info(s"[getCalculationDetailsByCalcId][handleResponsePartialFHip] $log \n" + Json.toJson(response).toString + "\n")
        Right(Json.toJson(response))
      case Left(error) =>
        Left(error)
    }

    (TaxYear.convert(taxYear), calcIdOpt) match {
      case (_, Some(calcId)) if taxYear.isEmpty =>
        calculationDetailsConnectorLegacy
          .getCalculationDetails(nino, calcId)
          .collect {
            handleResponsePartialF("taxYear.isEmpty")
          }
      case (Right(year), Some(calcId)) if year >= taxYear2024 =>
        hipGetCalculationsDataConnector
          .getCalculationsData(TaxYear.updatedFormat(taxYear.head), nino, calcId)
          .collect {
            handleResponsePartialFHip("year >= taxYear2024")
          }
      case (Right(_), Some(calcId)) if appConfig.useGetCalcDetailsHipPlatform5294 =>
        hipGetCalculationsDataConnector
          .getCalculationsData(TaxYear.updatedFormat(taxYear.head), nino, calcId)
          .collect {
            handleResponsePartialFHip("useGetCalcDetailsHipPlatform5294")
          }
      case (Right(taxYear), Some(calcId)) =>
        calculationDetailsConnectorLegacy.getCalculationDetails(nino, calcId)
          .collect {
            handleResponsePartialF(taxYear.toString)
          }
      case (Left(error), _) =>
        Future(Left(ErrorModel(500, ErrorBodyModel("500", error))))
      case _ =>
        Future(Left(ErrorModel(500, ErrorBodyModel("500", "[GetCalculationDetailsService][getCalculationDetailsByCalcId] - Unknown error"))))
    }
  }

  def getCalculationRecord(nino: String,
                           calcSummaryList: Seq[GetCalculationListModel],
                           taxYearOption: Option[String],
                           calculationRecord: Option[String]): CalculationResult[Option[GetCalculationListModel]] = EitherT {
    Future {
      taxYearOption match {
        case Some(taxYear) if taxYear.toInt >= taxYear2024 =>
          val processedList: Seq[GetCalculationListModel] =
            if (calcSummaryList.forall(_.calculationOutcome.isEmpty)) {
              calcSummaryList
            } else {
              calcSummaryList.filter(_.calculationOutcome.exists(_.equalsIgnoreCase("PROCESSED")))
            }

          lazy val notFoundError = ErrorModel(NOT_FOUND, ErrorBodyModel.notFoundError())
          lazy val badRequestError = ErrorModel(BAD_REQUEST, ErrorBodyModel("INVALID_CALCULATION_RECORD", "The provided calculation record is invalid"))
          lazy val latestSortedList: Seq[GetCalculationListModel] = processedList.sortBy(_.calculationTimestamp)(Ordering[String].reverse)
          lazy val previousFilteredList = processedList.filter(calc => postFinalisationAllowedTypes.contains(calc.calculationType))
          lazy val previousSortedList = previousFilteredList.sortBy(_.calculationTimestamp)(Ordering[String].reverse)

          if (processedList.isEmpty) {
            logger.info(s"[CalculationDetailController][filterCalcList] - NOT_FOUND: No calculations found after filtering by outcome")
            Left(ErrorModel(204, ErrorBodyModel("NO_CONTENT", s"No calculations found after filtering by outcome - processedList.isEmpty")))
          } else {
            calculationRecord match {
              case Some("LATEST") =>
                logger.info(s"[CalculationDetailController][filterCalcList] - Success retrieving Latest tax calc, calculationTrigger: ${latestSortedList.head.calculationTrigger}")
                Right(latestSortedList.headOption)
              case Some("PREVIOUS") =>
                previousSortedList.lift(1) match {
                  case Some(value) =>
                    logger.info(s"[CalculationDetailController][filterCalcList] - Success retrieving Previous tax calc, calculationTrigger: ${value.calculationTrigger}")
                    Right(Some(value))
                  case None =>
                    Left(notFoundError)
                }
              case Some(_) =>
                logger.error(s"[CalculationDetailController][filterCalcList] - INVALID_CALCULATION_RECORD: The provided calculation record is invalid")
                Left(badRequestError)
              case None =>
                logger.info(s"[CalculationDetailController][filterCalcList] - No calculation record, Success retrieving tax calc for processed list, calculationTrigger: ${processedList.head.calculationTrigger}")
                Right(processedList.headOption)
            }
          }

        case _ => Right(calcSummaryList.headOption)
      }
    }
  }

  def getTaxLiabilitySummaryDataSA302Details(
                                              taxYear: String,
                                              nino: String,
                                              maybeCalendarYear: Option[String]
                                            )(implicit hc: HeaderCarrier): CalculationResult[TaxLiabilitySummaryDataSA302Model] = {

    //    TODO where are we getting the calculationRecord or could we leave it as None ???
    val calculationRecord = None

    for {
      calcList <- getCalculationList(nino, maybeCalendarYear, calculationRecord)
      optCalcRecord <- getCalculationRecord(nino, calcList, maybeCalendarYear, calculationRecord)
      taxLiabilitySummaryDataSA302Details <- getTaxLiabilitySummaryDataSA302DetailsData(taxYear, nino, optCalcRecord.map(_.calculationId))
    } yield taxLiabilitySummaryDataSA302Details
  }

  private def getTaxLiabilitySummaryDataSA302DetailsData(
                                                          taxYear: String,
                                                          taxableEntityId: String,
                                                          calculationId: Option[String])
                                                        (implicit hc: HeaderCarrier): CalculationResult[TaxLiabilitySummaryDataSA302Model] = EitherT {
    calculationId match {
      case Some(calcId) =>
        hipGetTaxLiabilitySummaryDataSA302Connector.getGetTaxLiabilitySummaryDataSA302(taxYear, taxableEntityId, calcId).map {
          case Left(error) =>
            logger.error(s"[GetCalculationDetailsService][getTaxLiabilitySummaryDataSA302DetailsData] - Error Response: $error")
            Left(error)

          case Right(model: TaxLiabilitySummaryDataSA302Model) =>
            logger.info(s"[GetCalculationDetailsService][getTaxLiabilitySummaryDataSA302DetailsData] taxYear=$taxYear")
            Right(model)
        }
      case _ =>
        logger.error(s"[GetCalculationDetailsService][getTaxLiabilitySummaryDataSA302DetailsData] - CalculationId is missing")
        Future(
          Left(
            ErrorModel(INTERNAL_SERVER_ERROR,
              ErrorBodyModel(s"$INTERNAL_SERVER_ERROR", s"[GetCalculationDetailsService][getTaxLiabilitySummaryDataSA302DetailsData] - CalculationId is missing")
            )
          )
        )
    }
  }
}
