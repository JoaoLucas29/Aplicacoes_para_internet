package ideiasvotos.servlet;

import ideiasvotos.api.ApiException;
import ideiasvotos.api.Json;
import ideiasvotos.service.PerfilService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/perfil/*")
public class PerfilServlet extends BaseServlet {
    private final PerfilService service = new PerfilService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (partes(req).length != 0) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (!exigirLogin(req, resp)) return;
        try {
            req.setAttribute("perfil", service.perfil(token(req)));
            req.setAttribute("ideias", service.ideiasDoUsuario(usuario(req).get("id")));
            render(req, resp, "perfil");
        } catch (ApiException e) {
            tratarErro(req, resp, e, null);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!exigirLogin(req, resp)) return;
        String[] p = partes(req);
        if (p.length == 0) {
            atualizar(req, resp);
        } else if (p.length == 1 && p[0].equals("excluir")) {
            excluirConta(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void atualizar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<String, Object> corpo = Json.obj("nome", param(req, "nome"));
        String senha = req.getParameter("senha");
        if (senha != null && !senha.isBlank()) {
            String confirmar = req.getParameter("confirmar") == null ? "" : req.getParameter("confirmar");
            if (!senha.equals(confirmar)) {
                flash(req, "erro", "A confirmação de senha não confere");
                redirecionar(req, resp, "/perfil");
                return;
            }
            corpo.put("senha", senha);
        }
        try {
            Object atualizado = service.atualizar(corpo, token(req));
            req.getSession().setAttribute(USUARIO, atualizado);
            flash(req, "ok", "Perfil atualizado.");
            redirecionar(req, resp, "/perfil");
        } catch (ApiException e) {
            tratarErro(req, resp, e, "/perfil");
        }
    }

    private void excluirConta(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            service.excluirConta(token(req));
            encerrarSessao(req);
            flash(req, "ok", "Sua conta foi excluída.");
            redirecionar(req, resp, "/ideias");
        } catch (ApiException e) {
            tratarErro(req, resp, e, "/perfil");
        }
    }
}
