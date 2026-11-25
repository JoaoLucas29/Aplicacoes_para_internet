package ideiasvotos;

import ideiasvotos.core.Config;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class Healthcheck {
    private Healthcheck() {}

    public static void main(String[] args) {
        try {
            HttpClient c = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
            HttpRequest r = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + Config.porta() + "/api/health"))
                    .timeout(Duration.ofSeconds(4)).GET().build();
            int status = c.send(r, HttpResponse.BodyHandlers.discarding()).statusCode();
            System.exit(status == 200 ? 0 : 1);
        } catch (Exception e) {
            System.exit(1);
        }
    }
}
