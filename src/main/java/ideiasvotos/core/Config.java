package ideiasvotos.core;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class Config {
    private Config() {}

    public static String env(String nome, String padrao) {
        String v = System.getenv(nome);
        if (v == null || v.isEmpty()) v = System.getProperty(nome);
        return (v == null || v.isEmpty()) ? padrao : v;
    }

    public static String jwtSegredo() {
        String s = env("JWT_SECRET", null);
        if (s == null || s.getBytes(StandardCharsets.UTF_8).length < 32) {
            System.err.println("JWT_SECRET ausente ou com menos de 32 caracteres");
            throw new IllegalStateException("Configuração de segurança inválida");
        }
        return s;
    }

    public static long jwtTtl() {
        try {
            long ttl = Long.parseLong(env("JWT_TTL", "3600").trim());
            return ttl > 0 ? ttl : 3600;
        } catch (NumberFormatException e) {
            return 3600;
        }
    }

    public static String jwtEmissor() {
        return env("JWT_ISSUER", "ideias-votos-api");
    }

    public static int porta() {
        try {
            return Integer.parseInt(env("PORT", "8081").trim());
        } catch (NumberFormatException e) {
            return 8081;
        }
    }

    public static List<String> corsOrigens() {
        List<String> r = new ArrayList<>();
        for (String o : env("CORS_ALLOWED_ORIGINS", "").split(",")) {
            if (!o.trim().isEmpty()) r.add(o.trim());
        }
        return r;
    }

    public static String jdbcUrl() {
        String url = env("DB_URL", null);
        if (url != null) return url;
        return "jdbc:mysql://" + env("DB_HOST", "mysql") + ":" + env("DB_PORT", "3306") + "/" + env("DB_NAME", "ideias_votos")
                + "?allowPublicKeyRetrieval=true&connectTimeout=5000&socketTimeout=15000";
    }

    public static String dbUsuario() {
        return env("DB_USER", "ideias");
    }

    public static String dbSenha() {
        return env("DB_PASS", "ideias_dev");
    }
}
