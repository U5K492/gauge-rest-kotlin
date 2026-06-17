# gauge-rest-kotlin

Gauge + Kotlin + Maven による **ブラウザ不要の API e2e テストテンプレート**です。
Playwright などのブラウザ自動化は使わず、HTTP API のリクエスト/レスポンスを検証することに特化しています。

将来的に GitHub に置き、`gauge init <zip-url>` でこの構成を初期化するためのテンプレの土台です。

## 目的

- ブラウザ不要の API e2e テスト（REST API の振る舞い検証）
- 外部 API は WireMock でスタブし、テストを独立・再現可能にする
- 仕様は Gauge の `.spec`（自然言語に近い形）で記述し、ステップは Kotlin で実装する

## 使っている依存

| 用途 | ライブラリ | バージョン |
| --- | --- | --- |
| BDD 実行 | gauge-java / gauge-maven-plugin | 0.11.3 / 1.6.3 |
| 言語 | Kotlin | 2.4.0（jvmTarget=25） |
| API 検証 | REST Assured | 5.5.2 |
| 外部 API スタブ | WireMock | 3.13.1（Java クライアント DSL） |
| アサーション | AssertJ | 3.27.3 |
| マッチャ | Hamcrest | REST Assured 経由（推移的） |

## 必要環境

- JDK 25（ビルドターゲットは 25）
- Maven 3.9+
- Gauge 1.6+
- WireMock を起動できる手段（Docker、または WireMock standalone jar）

## 使い方

WireMock を**別プロセスで起動してから** `mvn test` を実行します。
WireMock のライフサイクルはテスト側では管理しません（後述の理由）。

```bash
# 1) WireMock を起動（既定ポート 8080）
docker run -d --rm --name wiremock -p 8080:8080 wiremock/wiremock:3.13.2
#   または standalone jar:
#   java -jar wiremock-standalone.jar --port 8080

# 2) テスト実行（既定で http://localhost:8080 に接続する）
mvn test

# 別のホスト/ポートの WireMock を使う場合
WIREMOCK_URL=http://localhost:9999 mvn test
```

`mvn test` を実行すると `specs/example.spec` が実行され、WireMock にスタブを登録し、
REST Assured で叩いて検証します。

## WireMock への接続（`support.WireMockSupport`）

- `BeforeSuite` で WireMock に接続する。接続先は環境変数 `WIREMOCK_URL`（未指定なら `http://localhost:8080`）
- `AfterScenario` でスタブと記録をリセットし、シナリオ間の独立性を保つ
- **WireMock のライフサイクル（起動・停止）はテスト側で管理しない**ため、テスト後も WireMock は残ります。
  手動デバッグで「テスト後に mock が登録された状態を確認したい」ときに便利です。

```bash
# テスト後に、登録済みスタブや受信リクエストを確認できる
curl http://localhost:8080/__admin/mappings
curl http://localhost:8080/__admin/requests
```

`RestAssured.baseURI` は接続先 WireMock の baseUrl に設定されます。

> 補足: 当初は Testcontainers で WireMock を自動起動する構成も検討しましたが、今回は
> 「外部 WireMock を起動して使う」シンプルな方式に統一しています（手動デバッグとの相性が良く、
> ローカルの Docker 環境差異にも左右されにくいため）。

## ディレクトリ構成

```
gauge-rest-kotlin/
├── pom.xml                       # Maven + Kotlin + gauge + REST Assured / WireMock
├── manifest.json                 # Gauge: Language=java, plugins=[html-report]
├── README.md
├── .gitignore
├── env/
│   └── default/
│       ├── default.properties
│       └── java.properties
├── specs/
│   └── example.spec              # サンプル spec（happy path）
└── src/
    └── test/
        └── kotlin/
            ├── SuiteHooks.kt            # BeforeSuite: WireMock接続 / AfterScenario: reset
            ├── ApiSteps.kt             # スタブ登録 + REST Assured 検証ステップ
            └── support/
                └── WireMockSupport.kt   # 外部 WireMock 接続の共通サポート
```

## テンプレートとしての利用（将来）

このリポジトリを zip 化して GitHub に置くと、次のように初期化できます。

```bash
gauge init https://github.com/<owner>/<repo>/archive/refs/heads/main.zip
```

初期化後は WireMock を起動して `mvn test` でサンプルが動くので、`specs/` と
`src/test/kotlin/` を自分の API テストに置き換えていきます。

## Kotlin での注意点

REST Assured の `when()` は Kotlin の予約語と衝突するため、バッククォートで
`` .`when`() `` と書く必要があります（`ApiSteps.kt` 参照）。
