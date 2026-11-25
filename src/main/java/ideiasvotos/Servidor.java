package ideiasvotos;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import ideiasvotos.core.Config;
import ideiasvotos.core.Database;
import ideiasvotos.core.HttpException;
import ideiasvotos.core.Json;
import ideiasvotos.core.Request;
import ideiasvotos.core.Response;
import ideiasvotos.core.Router;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.Executors;

public final class Servidor {
    private static final int THREADS = 16;

    private final HttpServer http;
    private final Router router;
    private final List<String> origensPermitidas;

    public Servidor(int porta, Router router, List<String> origensPermitidas) throws IOException {
        this.router = router;
        this.origensPermitidas = origensPermitidas;
        this.http = HttpServer.create(new InetSocketAddress(porta), 0);
        this.http.createContext("/", this::tratar);
        this.http.setExecutor(Executors.newFixedThreadPool(THREADS));
    }

    public void iniciar() {
        http.start();
    }

    public void parar() {
        http.stop(1);
    }

    public int porta() {
        return http.getAddress().getPort();
    }

    private void tratar(HttpExchange ex) throws IOException {
        try {
            Headers h = ex.getResponseHeaders();
            h.set("Content-Type", "application/json; charset=utf-8");
            h.set("X-Content-Type-Options", "nosniff");

            String origem = ex.getRequestHeaders().getFirst("Origin");
            if (origem != null && origensPermitidas.contains(origem)) {
                h.set("Access-Control-Allow-Origin", origem);
                h.set("Vary", "Origin");
                h.set("Access-Control-Allow-Headers", "Content-Type, Authorization");
                h.set("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
            }

            Response resposta;
            try {
                if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
                    resposta = Response.vazia(204);
                } else {
                    resposta = router.despachar(new Request(ex));
                }
            } catch (HttpException e) {
                resposta = Response.of(e.status, Json.obj("erro", e.getMessage()));
            } catch (Throwable t) {
                t.printStackTrace();
                resposta = Response.of(500, Json.obj("erro", "Erro interno do servidor"));
            }
            enviar(ex, resposta);
        } finally {
            Database.fechar();
            ex.close();
        }
    }

    private void enviar(HttpExchange ex, Response r) throws IOException {
        boolean semCorpo = r.body() == null || r.status() == 204 || "HEAD".equalsIgnoreCase(ex.getRequestMethod());
        if (semCorpo) {
            ex.sendResponseHeaders(r.status(), -1);
            return;
        }
        byte[] bytes = Json.stringify(r.body()).getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(r.status(), bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    public static Servidor padrao() throws IOException {
        return new Servidor(Config.porta(), Rotas.montar(), Config.corsOrigens());
    }
}
