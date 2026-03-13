package utilities

import java.io.PrintWriter
import java.nio.file.{Files, Paths}

import io.gatling.core.Predef._
import io.gatling.core.structure.ScenarioBuilder
import io.gatling.http.Predef._
import io.gatling.http.protocol.HttpProtocolBuilder
import io.gatling.http.request.builder.HttpRequestBuilder
import play.api.libs.json._

import scala.collection.mutable.ListBuffer

class BuildRequest(requestParams: RequestParams, outputPath: String = "target/gatling-responses") {

  private val responsesBuffer = ListBuffer.empty[JsObject]

  def httpProtocol: HttpProtocolBuilder =
    http.baseUrl(requestParams.baseUrl)

  def httpRequest: HttpRequestBuilder = {
    var request = http(requestParams.requestName)
      .httpRequest(requestParams.method, requestParams.pathUrl)
      .queryParamMap(requestParams.queryParams)
      .headers(requestParams.headers)
      .check(status.is(requestParams.statusExpected))
      .check(status.saveAs("responseStatus"))
      .check(bodyString.saveAs("responseBody"))

    if (requestParams.templateJson.nonEmpty)
      request = request.body(ElFileBody(requestParams.templateJson)).asJson

    request
  }

  private def saveResponseInMemory(session: Session): Session = {
    val bodyJsonValue: JsValue =
      try Json.parse(session("responseBody").as[String])
      catch { case _: Throwable => JsString(session("responseBody").as[String]) }

    val entry = Json.obj(
      "requestName" -> requestParams.requestName,
      "status"      -> session("responseStatus").as[Int],
      "body"        -> bodyJsonValue
    )

    responsesBuffer.synchronized { responsesBuffer += entry }
    session
  }

  def saveAllResponsesToFile(): Unit = {
    val dir = Paths.get(outputPath)
    if (!Files.exists(dir)) Files.createDirectories(dir)

    val writer = new PrintWriter(dir.resolve("all_responses.json").toFile)
    try writer.write(Json.prettyPrint(Json.toJson(responsesBuffer.toList)))
    finally writer.close()
  }

  def scn: ScenarioBuilder = {
    var s = scenario(requestParams.scenarioName)

    // Feeder CSV solo si está configurado
    requestParams.feederCsv.foreach(f => s = s.feed(csv(f).queue))

    // Feeder random solo si tiene datos
    if (requestParams.feederRandom.nonEmpty)
      s = s.feed(Iterator.continually(requestParams.feederRandom))

    s.exec(httpRequest)
      .exec(session => saveResponseInMemory(session))
    // ← saveAllResponsesToFile() se llama en after{} de la Simulation, no aquí
  }
}