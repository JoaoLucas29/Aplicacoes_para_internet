package ideiasvotos.api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

public final class ApiClient {
    private static final String BASE = lerBase();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private ApiClient() {}

    private static String lerBase() {
        String v = System.getenv("API_BASE_URL");
        if (v == null || v.isBlank()) v = System.getProperty("api.base.url", "http://localhost:8081/api");
        v = v.trim();
        return v.endsWith("/") ? v.substring(0, v.length() - 1) : v;
    }

    public static String baseUrl() {
        return BASE;
    }

    public static Object get(String caminho, String token) {
        return chamar("GET", caminho, null, token);
    }

    public static Object post(String caminho, Object corpo, String token) {
        return chamar("POST", caminho, corpo, token);
    }

    public static Object put(String caminho, Object corpo, String token) {
        return chamar("PUT", caminho, corpo, token);
    }

    public static Object delete(String caminho, String token) {
        return chamar("DELETE", caminho, null, token);
    }

    private static Object chamar(String metodo, String caminho, Object corpo, String token) {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(BASE + caminho))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json");
        if (token != null) b.header("Authorization", "Bearer " + token);

        BodyPublisher body = BodyPublishers.noBody();
        if (corpo != null) {
            b.header("Content-Type", "application/json; charset=utf-8");
            body = BodyPublishers.ofString(Json.stringify(corpo), StandardCharsets.UTF_8);
        }
        b.method(metodo, body);

        try {
            HttpResponse<String> r = HTTP.send(b.build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
            String texto = r.body();
            Object json = (texto == null || texto.isBlank()) ? null : Json.parse(texto);
            if (r.statusCode() >= 400) {
                String msg = (json instanceof Map<?, ?> m && m.get("erro") != null)
                        ? m.get("erro").toString()
                        : "Erro " + r.statusCode() + " na API";
                throw new ApiException(r.statusCode(), msg);
            }
            return json;
        } catch (IOException e) {
            throw new ApiException(503, "Não foi possível conectar à API em " + BASE + ". Ela está rodando?");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(503, "Requisição à API interrompida");
        } catch (IllegalArgumentException e) {
            throw new ApiException(502, "A API devolveu uma resposta inválida");
        }
    }
}
