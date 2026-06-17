# API スタブ検証(ブラウザ不要の API e2e サンプル)

WireMock でスタブした API を REST Assured で検証する最小例。

## スタブした GET が期待通り応答する

* "/api/hello" への GET に対して、ステータス "200" と JSON "{\"message\":\"hello\"}" を返すスタブを登録する
* "/api/hello" に GET すると、ステータス "200" が返る
* "/api/hello" への GET レスポンスの "message" が "hello" である
