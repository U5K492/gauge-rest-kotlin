import com.thoughtworks.gauge.AfterScenario
import com.thoughtworks.gauge.BeforeSuite
import support.WireMockSupport

/**
 * スイート全体のセットアップ。
 * BeforeSuite で外部 WireMock に接続し、各シナリオ後にスタブ/記録をリセットする。
 */
class SuiteHooks {

    @BeforeSuite
    fun setUp() {
        WireMockSupport.connect()
        println("[WireMock] connected: ${WireMockSupport.baseUrl}")
    }

    @AfterScenario
    fun afterScenario() {
        WireMockSupport.reset()
    }
}
