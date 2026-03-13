package apiKata.loginAuth

import io.gatling.core.Predef._
import io.gatling.http.Predef._
import utilities.TokenProvider

import scala.concurrent.duration.DurationInt

class LoginAuthOrange extends Simulation {

  val httpProtocol = http
    .baseUrl("https://opensource-demo.orangehrmlive.com")

  val feeder = csv("datos.csv").circular

  val scn = scenario("OrangeHRM Login + Admin")
    .feed(feeder)
    .exec(TokenProvider.fetchToken)
    .exec(
      http("Login Request")
        .post("/web/index.php/auth/validate")
        .formParam("_token", "#{authToken}")
        .formParam("username", "#{nombreUsuario}")
        .formParam("password", "#{password}")
        .check(status.in(200, 302))
    )

  setUp(
    scn.inject(
      rampConcurrentUsers(0).to(50).during(30),
      constantConcurrentUsers(50).during(5.minutes)
    )
  ).protocols(httpProtocol)
}