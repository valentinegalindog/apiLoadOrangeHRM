package utilities

import io.gatling.core.Predef._
import io.gatling.core.structure.ChainBuilder
import io.gatling.http.Predef._

object TokenProvider {

  def fetchToken: ChainBuilder =
    exec(
      http("Get Login Page — fetch token")
        .get("/web/index.php/auth/login")
        .check(regex(":token=\"&quot;(.+?)&quot;\"").saveAs("authToken"))
    ).pause(2)
}