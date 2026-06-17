import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.get
import com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo
import com.thoughtworks.gauge.Step
import io.restassured.RestAssured.given
import org.hamcrest.Matchers.equalTo
import support.WireMockSupport

/**
 * サンプルのステップ実装。
 *
 * - WireMock の native DSL でスタブを登録し、
 * - REST Assured(given/`when`/then)で実際に叩いて検証する。
 *
 * 注意: Kotlin では `when` が予約語なので、REST Assured の when() は
 * バッククォートで `` `when`() `` と書く必要がある。
 */
class ApiSteps {

    @Step("<path> への GET に対して、ステータス <status> と JSON <body> を返すスタブを登録する")
    fun stubGet(path: String, status: Int, body: String) {
        WireMockSupport.client.register(
            get(urlEqualTo(path))
                .willReturn(
                    aResponse()
                        .withStatus(status)
                        .withHeader("Content-Type", "application/json")
                        .withBody(body)
                )
        )
    }

    @Step("<path> に GET すると、ステータス <status> が返る")
    fun getReturnsStatus(path: String, status: Int) {
        given()
            .`when`()
            .get(path)
            .then()
            .statusCode(status)
    }

    @Step("<path> への GET レスポンスの <jsonPath> が <expected> である")
    fun getResponseBodyMatches(path: String, jsonPath: String, expected: String) {
        given()
            .`when`()
            .get(path)
            .then()
            .statusCode(200)
            .body(jsonPath, equalTo(expected))
    }
}
