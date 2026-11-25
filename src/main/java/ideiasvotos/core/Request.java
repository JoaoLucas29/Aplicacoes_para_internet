package ideiasvotos.core;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class Request {
    private static final int CORPO_MAX = 1_000_000; // 1 MB
    private static final Pattern BEARER = Pattern.compile("^Bearer\\s+(\\S+)$", Pattern.CASE_INSENSITIVE);

    public final String method;
    public final String path;
    public final Map<String, String> query;
    public Map<String, String> params = Map.of();

    private final byte[] corpo;
    private final String authorization;
    private Map<String, Object> body;

    public Request(HttpExchange ex) throws IOException {
        this.method = ex.getRequestMethod().toUpperCase();
        String raw = ex.getRequestURI().getRawPath();
        this.path = normalizar(raw == null ? "/" : raw);
        this.query = lerQuery(ex.getRequestURI().getRawQuery());
        this.authorization = ex.getRequestHeaders().getFirst("Authorization");
        this.corpo = ex.getRequestBody().readNBytes(CORPO_MAX + 1);
        if (corpo.length > CORPO_MAX) throw new HttpException(413, "Corpo da requisição grande demais");
    }

    public Request(String method, String path, Map<String, String> query, String authorization, String corpo) {
        this.method = method;
        this.path = normalizar(path);
        this.query = query;
        this.authorization = authorization;
        this.corpo = corpo == null ? new byte[0] : corpo.getBytes(StandardCharsets.UTF_8);
    }

    private static String normalizar(String p) {
        int ini = 0, fim = p.length();
        while (ini < fim && p.charAt(ini) == '/') ini++;
        while (fim > ini && p.charAt(fim - 1) == '/') fim--;
        return "/" + p.substring(ini, fim);
    }

    private static Map<String, String> lerQuery(String raw) {
        Map<String, String> q = new HashMap<>();
        if (raw == null || raw.isEmpty()) return q;
        for (String par : raw.split("&")) {
            if (par.isEmpty()) continue;
            int eq = par.indexOf('=');
            String k = eq < 0 ? par : par.substring(0, eq);
            String v = eq < 0 ? "" : par.substring(eq + 1);
            try {
                q.put(URLDecoder.decode(k, StandardCharsets.UTF_8), URLDecoder.decode(v, StandardCharsets.UTF_8));
            } catch (IllegalArgumentException e) {
                
            }
        }
        return q;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> body() {
        if (body != null) return body;
        String raw = new String(corpo, StandardCharsets.UTF_8);
        if (raw.isBlank()) return body = new HashMap<>();
        try {
            if (Json.parse(raw) instanceof Map<?, ?> m) return body = (Map<String, Object>) m;
        } catch (IllegalArgumentException e) {
            
        }
        throw HttpException.badRequest("Corpo da requisição não é um JSON válido");
    }

    public String bearerToken() {
        if (authorization == null) return null;
        Matcher m = BEARER.matcher(authorization.trim());
        return m.matches() ? m.group(1) : null;
    }
}
