package yamanyy.com;

// Java 標準の軽量 HTTP サーバーを利用する
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

public class calculatorServer {

    public static void main(String[] args) throws IOException {

        // --- サーバーをポート8080で作成（ポート番号=入口番号） ---
        // 第1引数: IPアドレスとポート番号（ここでは全通信を受ける）
        // 第2引数: バックログ（同時接続キュー数）→ 0でデフォルト
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // --- ルートURL("/")にアクセスされたときの処理を登録 ---
        server.createContext("/", new RootHandler());

        // --- "/calc" にアクセスされたときの処理を登録 ---
        // 例: http://localhost:8080/calc?num1=3&num2=5&op=+
        server.createContext("/calc", new CalcHandler());

        // --- サーバーを起動 ---
        server.start();
        System.out.println("サーバー起動中: http://localhost:8080");
    }

    // -----------------------------------
    // "/"（トップページ）のリクエストを処理するハンドラー
    // -----------------------------------
    static class RootHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {

            // ブラウザに返すメッセージを作成
            String response = "Java HTTPサーバーが起動しています！";

            // CORS を許可（開発中のみ。必要に応じてオリジンを限定してください）
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");

            // ステータスコード200（成功）とレスポンスサイズを送信
            exchange.sendResponseHeaders(200, response.getBytes().length);

            // 出力ストリームを開いてレスポンス本文を送信
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close(); // ストリームを閉じる（必須）
        }
    }

    // -----------------------------------
    // "/calc" にアクセスされたときの計算用ハンドラー
    // -----------------------------------
    static class CalcHandler implements HttpHandler {
        
        private static final historyManager hm = new historyManager("history.txt");

        static{
            hm.load();
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {

            // 共通の CORS ヘッダーを付与（開発時の利便性のためワイルドカード）
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET,OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            // ブラウザのプリフライト（OPTIONS）に対してはここで応答する
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            // リクエストURI全体を取得（例: /calc?num1=3&num2=5&op=+）
            URI requestURI = exchange.getRequestURI();

            // クエリパラメータ（?以降の部分）をMap形式に変換
            Map<String, String> params = parseQuery(requestURI.getQuery());

            try {
                // num1, num2, opを取り出して型変換
                double num1 = Double.parseDouble(params.get("num1"));
                double num2 = Double.parseDouble(params.get("num2"));
                String op = params.get("op");

                // --- 計算処理 ---
                calculator calc = new calculator();
                double result = calc.calculate(num1, num2, op);

                // --- 計算結果を履歴に追加 --- //
                String record = num1 + " " + op + " " + num2 + " = " + result;
                hm.addRecord(record);
                hm.save();

                // --- JSON形式で結果を返す ---
                String json = String.format("{\"result\": %.2f}", result);
                exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
                exchange.sendResponseHeaders(200, json.getBytes().length);

                OutputStream os = exchange.getResponseBody();
                os.write(json.getBytes());
                os.close();

            } catch (Exception e) {
                // 入力値が不正な場合などのエラーハンドリング
                String error = "{\"error\": \"" + e.getMessage() + "\"}";
                exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
                exchange.sendResponseHeaders(400, error.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(error.getBytes());
                os.close();
            }
        }

        // -----------------------------------
        // クエリ文字列 (?num1=3&num2=5&op=+) を分解してMapにする
        // -----------------------------------
        private Map<String, String> parseQuery(String query) {
            Map<String, String> result = new HashMap<>();
            if (query == null || query.isEmpty()) return result;

            // "&"で区切って、各キーと値を分ける
            for (String param : query.split("&")) {
                String[] pair = param.split("=");
                if (pair.length == 2) {
                    result.put(pair[0], pair[1]);
                }
            }
            return result;
        }
    }
}
