package ideiasvotos.core;

public record Response(int status, Object body) {
    public static Response of(int status, Object body) {
        return new Response(status, body);
    }

    public static Response vazia(int status) {
        return new Response(status, null);
    }
}
