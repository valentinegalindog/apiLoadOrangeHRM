package utilities

case class RequestParams(
    baseUrl: String,
    pathUrl: String,
    method: String,
    requestName: String,
    scenarioName: String,
    statusExpected: Int,
    queryParams: Map[String, String] = Map.empty,
    headers: Map[String, String]     = Map.empty,
    feederCsv: Option[String]        = None,
    feederRandom: Map[String, Any]   = Map.empty,
    templateJson: String             = ""
  )
