package ideiasvotos.core;

public class HttpException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public final int status;

    public HttpException(int status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public static HttpException badRequest(String m)   { return new HttpException(400, m); }
    public static HttpException unauthorized()         { return new HttpException(401, "Autenticação necessária"); }
    public static HttpException unauthorized(String m) { return new HttpException(401, m); }
    public static HttpException forbidden(String m)    { return new HttpException(403, m); }
    public static HttpException notFound(String m)     { return new HttpException(404, m); }
    public static HttpException conflict(String m)     { return new HttpException(409, m); }
    public static HttpException unprocessable(String m) { return new HttpException(422, m); }
}
