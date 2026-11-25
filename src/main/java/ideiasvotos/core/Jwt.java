package ideiasvotos.core;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

public final class Jwt {
    private static final String ALG = "HS256";
    private static final long LEEWAY = 5;
    private static final Pattern BASE64URL = Pattern.compile("^[A-Za-z0-9_-]+$");

    private Jwt() {}

    public static String codificar(Map<String, Object> claims, String segredo) {
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("typ", "JWT");
        header.put("alg", ALG);
        String h = b64(Json.stringify(header).getBytes(StandardCharsets.UTF_8));
        String p = b64(Json.stringify(claims).getBytes(StandardCharsets.UTF_8));
        return h + "." + p + "." + b64(hmac(h + "." + p, segredo));
    }

    public static Map<String, Object> decodificar(String token, String segredo, String emissorEsperado) {
        String[] partes = token.split("\\.", -1);
        if (partes.length != 3) throw HttpException.unauthorized("Token inválido");
        String h64 = partes[0], p64 = partes[1], s64 = partes[2];

        Map<String, Object> header = json(h64);
        Map<String, Object> payload = json(p64);

        if (!ALG.equals(header.get("alg"))) throw HttpException.unauthorized("Token inválido");

        byte[] esperada = b64(hmac(h64 + "." + p64, segredo)).getBytes(StandardCharsets.UTF_8);
        if (!BASE64URL.matcher(s64).matches()
                || !MessageDigest.isEqual(esperada, s64.getBytes(StandardCharsets.UTF_8))) {
            throw HttpException.unauthorized("Token inválido");
        }

        long agora = System.currentTimeMillis() / 1000;
        if (!(payload.get("exp") instanceof Long exp) || exp + LEEWAY < agora) {
            throw HttpException.unauthorized("Token expirado");
        }
        if (payload.get("nbf") instanceof Long nbf && nbf - LEEWAY > agora) {
            throw HttpException.unauthorized("Token ainda não é válido");
        }
        if (emissorEsperado != null && !emissorEsperado.equals(payload.get("iss"))) {
            throw HttpException.unauthorized("Token inválido");
        }
        return payload;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> json(String b64) {
        if (!BASE64URL.matcher(b64).matches()) throw HttpException.unauthorized("Token inválido");
        try {
            String texto = new String(Base64.getUrlDecoder().decode(b64), StandardCharsets.UTF_8);
            if (Json.parse(texto) instanceof Map<?, ?> m) return (Map<String, Object>) m;
        } catch (IllegalArgumentException e) {

        }
        throw HttpException.unauthorized("Token inválido");
    }

    private static String b64(byte[] bin) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bin);
    }

    private static byte[] hmac(String dados, String segredo) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return mac.doFinal(dados.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HmacSHA256 indisponível", e);
        }
    }
}
