package ideiasvotos.servlet;

import ideiasvotos.api.ApiException;
import ideiasvotos.service.IdeiaService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/comentarios/*")
public class ComentarioServlet extends BaseServlet {
    private final IdeiaService service = new IdeiaService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!exigirLogin(req, resp)) return;
        String[] p = partes(req);
        if (p.length != 2 || !ehId(p[0])) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String id = p[0];
        String ideiaId = param(req, "ideiaId");
        String volta = ehId(ideiaId) ? "/ideias/" + ideiaId + "#comentarios" : "/ideias";

        try {
            switch (p[1]) {
                case "editar" -> {
                    service.editarComentario(id, param(req, "texto"), token(req));
                    flash(req, "ok", "Comentário atualizado.");
                }
                case "excluir" -> {
                    service.excluirComentario(id, token(req));
                    flash(req, "ok", "Comentário excluído.");
                }
                default -> {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            }
            redirecionar(req, resp, volta);
        } catch (ApiException e) {
            tratarErro(req, resp, e, volta);
        }
    }
}
