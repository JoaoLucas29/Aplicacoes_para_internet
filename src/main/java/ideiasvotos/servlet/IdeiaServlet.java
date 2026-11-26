package ideiasvotos.servlet;

import ideiasvotos.api.ApiException;
import ideiasvotos.api.Json;
import ideiasvotos.service.IdeiaService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

@WebServlet("/ideias/*")
public class IdeiaServlet extends BaseServlet {
    private final IdeiaService service = new IdeiaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] p = partes(req);
        try {
            if (p.length == 0) {
                listar(req, resp);
            } else if (p.length == 1 && p[0].equals("nova")) {
                if (!exigirLogin(req, resp)) return;
                req.setAttribute("modo", "nova");
                render(req, resp, "ideia-form");
            } else if (p.length == 1 && ehId(p[0])) {
                detalhe(req, resp, p[0]);
            } else if (p.length == 2 && ehId(p[0]) && p[1].equals("editar")) {
                formEditar(req, resp, p[0]);
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (ApiException e) {
            tratarErro(req, resp, e, p.length == 0 ? null : "/ideias");
        }
    }

    private void listar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String ordem = "recentes".equals(param(req, "ordem")) ? "recentes" : "votos";
        boolean minhas = "1".equals(param(req, "minhas")) && logado(req);
        Long usuarioId = minhas && usuario(req).get("id") instanceof Number n ? n.longValue() : null;

        req.setAttribute("ideias", service.listar(ordem, usuarioId));
        req.setAttribute("ordem", ordem);
        req.setAttribute("minhas", minhas);
        render(req, resp, "ideias");
    }

    private void detalhe(HttpServletRequest req, HttpServletResponse resp, String id)
            throws ServletException, IOException {
        req.setAttribute("ideia", service.buscar(id));
        req.setAttribute("comentarios", service.comentariosDaIdeia(id));
        render(req, resp, "ideia-detalhe");
    }

    @SuppressWarnings("unchecked")
    private void formEditar(HttpServletRequest req, HttpServletResponse resp, String id)
            throws ServletException, IOException {
        if (!exigirLogin(req, resp)) return;
        Map<String, Object> ideia = (Map<String, Object>) service.buscar(id);
        Map<String, Object> autor = (Map<String, Object>) ideia.get("autor");
        if (!Objects.equals(autor.get("id"), usuario(req).get("id"))) {
            flash(req, "erro", "Você só pode editar suas próprias ideias");
            redirecionar(req, resp, "/ideias/" + id);
            return;
        }
        req.setAttribute("ideia", ideia);
        req.setAttribute("modo", "editar");
        render(req, resp, "ideia-form");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!exigirLogin(req, resp)) return;
        String[] p = partes(req);

        if (p.length == 0) {
            criar(req, resp);
        } else if (p.length == 2 && ehId(p[0])) {
            String id = p[0];
            switch (p[1]) {
                case "editar" -> atualizar(req, resp, id);
                case "excluir" -> excluir(req, resp, id);
                case "votar" -> votar(req, resp, id);
                case "desvotar" -> desvotar(req, resp, id);
                case "comentarios" -> comentar(req, resp, id);
                default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void criar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String titulo = param(req, "titulo");
        String descricao = param(req, "descricao");
        try {
            Map<String, Object> nova = service.criar(titulo, descricao, token(req));
            flash(req, "ok", "Ideia publicada!");
            redirecionar(req, resp, "/ideias/" + nova.get("id"));
        } catch (ApiException e) {
            reexibirForm(req, resp, e, "nova", Json.obj("titulo", titulo, "descricao", descricao), "/ideias");
        }
    }

    private void atualizar(HttpServletRequest req, HttpServletResponse resp, String id)
            throws ServletException, IOException {
        String titulo = param(req, "titulo");
        String descricao = param(req, "descricao");
        try {
            service.atualizar(id, titulo, descricao, token(req));
            flash(req, "ok", "Ideia atualizada.");
            redirecionar(req, resp, "/ideias/" + id);
        } catch (ApiException e) {
            reexibirForm(req, resp, e, "editar",
                    Json.obj("id", Long.valueOf(id), "titulo", titulo, "descricao", descricao), "/ideias/" + id);
        }
    }

    private void excluir(HttpServletRequest req, HttpServletResponse resp, String id)
            throws ServletException, IOException {
        try {
            service.excluir(id, token(req));
            flash(req, "ok", "Ideia excluída.");
            redirecionar(req, resp, "/ideias");
        } catch (ApiException e) {
            tratarErro(req, resp, e, "/ideias/" + id);
        }
    }

    private void votar(HttpServletRequest req, HttpServletResponse resp, String id)
            throws ServletException, IOException {
        String volta = retornoSeguro(req, "/ideias/" + id);
        try {
            service.votar(id, token(req));
            flash(req, "ok", "Voto registrado!");
            redirecionar(req, resp, volta);
        } catch (ApiException e) {
            tratarErro(req, resp, e, volta);
        }
    }

    private void desvotar(HttpServletRequest req, HttpServletResponse resp, String id)
            throws ServletException, IOException {
        String volta = retornoSeguro(req, "/ideias/" + id);
        try {
            service.removerVoto(id, token(req));
            flash(req, "ok", "Voto removido.");
            redirecionar(req, resp, volta);
        } catch (ApiException e) {
            tratarErro(req, resp, e, volta);
        }
    }

    private void comentar(HttpServletRequest req, HttpServletResponse resp, String id)
            throws ServletException, IOException {
        try {
            service.comentar(id, param(req, "texto"), token(req));
            flash(req, "ok", "Comentário publicado.");
            redirecionar(req, resp, "/ideias/" + id + "#comentarios");
        } catch (ApiException e) {
            tratarErro(req, resp, e, "/ideias/" + id);
        }
    }

    private void reexibirForm(HttpServletRequest req, HttpServletResponse resp, ApiException e,
                              String modo, Map<String, Object> ideia, String voltar)
            throws ServletException, IOException {
        if (e.getStatus() != 422) {
            tratarErro(req, resp, e, voltar);
            return;
        }
        req.setAttribute("erro", e.getMessage());
        req.setAttribute("ideia", ideia);
        req.setAttribute("modo", modo);
        render(req, resp, "ideia-form");
    }
}
