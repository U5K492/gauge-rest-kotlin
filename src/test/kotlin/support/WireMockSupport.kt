package support

import com.github.tomakehurst.wiremock.client.WireMock
import io.restassured.RestAssured
import java.net.URI

/**
 * 外部 WireMock への接続を管理する共通サポート。
 *
 * WireMock は別プロセスで起動しておく（docker run / docker-compose / java -jar standalone のいずれか）。
 * 接続先は環境変数 WIREMOCK_URL で指定する（未指定なら http://localhost:8080）。
 * テストは WireMock のライフサイクルを管理しないので、テスト後も WireMock は残り、
 * 手動デバッグ（admin UI / curl で mapping・request を確認）がしやすい。
 */
object WireMockSupport {

    private const val ENV_WIREMOCK_URL = "WIREMOCK_URL"
    private const val DEFAULT_URL = "http://localhost:8080"

    /** 接続先 WireMock の baseUrl。例: http://localhost:8080 */
    lateinit var baseUrl: String
        private set

    /** スタブ登録・検証に使う WireMock クライアント。 */
    lateinit var client: WireMock
        private set

    /** BeforeSuite から呼ぶ。WIREMOCK_URL(無ければ既定)に接続する。 */
    fun connect() {
        val url = System.getenv(ENV_WIREMOCK_URL)?.trim()?.takeIf { it.isNotEmpty() } ?: DEFAULT_URL
        baseUrl = url.removeSuffix("/")

        val uri = URI(baseUrl)
        val port = if (uri.port != -1) uri.port else if (uri.scheme == "https") 443 else 80
        client = WireMock(uri.host, port)

        RestAssured.baseURI = baseUrl
    }

    /** スタブと記録をリセットする。AfterScenario から呼ぶとシナリオ間の独立性が保てる。 */
    fun reset() {
        client.resetMappings()
        client.resetRequests()
    }
}
