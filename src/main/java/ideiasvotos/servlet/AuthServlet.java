package ideiasvotos.servlet;

import ideiasvotos.api.ApiException;
import ideiasvotos.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet({"/login", "/cadastro", "/logout"})
public class AuthServlet extends BaseServlet {
    private final AuthService auth = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/login" -> render(req, resp, "login");
            case "/cadastro" -> render(req, resp, "cadastro");
            default -> resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/login" -> login(req, resp);
            case "/cadastro" -> cadastro(req, resp);
            default -> logout(req, resp);
        }
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String nome = param(req, "nome");
        String senha = req.getParameter("senha") == null ? "" : req.getParameter("senha");
        try {
            entrar(req, nome, senha);
            flash(req, "ok", "Bem-vindo(a), " + nome + "!");
            redirecionar(req, resp, "/ideias");
        } catch (ApiException e) {
            if (e.getStatus() >= 500) {
                paginaDeErro(req, resp, e);
                return;
            }
            req.setAttribute("erro", e.getMessage());
            req.setAttribute("nome", nome);
            render(req, resp, "login");
        }
    }

    private void cadastro(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String nome = param(req, "nome");
        String senha = req.getParameter("senha") == null ? "" : req.getParameter("senha");
        String confirmar = req.getParameter("confirmar") == null ? "" : req.getParameter("confirmar");
        try {
            Map<String, Object> r = auth.cadastrarELogar(nome, senha, confirmar);
            iniciarSessao(req, (String) r.get("token"), r.get("usuario"));
            flash(req, "ok", "Conta criada! Bem-vindo(a), " + nome + ".");
            redirecionar(req, resp, "/ideias");
        } catch (ApiException e) {
            if (e.getStatus() >= 500) {
                paginaDeErro(req, resp, e);
                return;
            }
            req.setAttribute("erro", e.getMessage());
            req.setAttribute("nome", nome);
            render(req, resp, "cadastro");
        }
    }

    private void logout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String t = token(req);
        if (t != null) {
            try {
                auth.logout(t);
            } catch (ApiException ignorada) {

            }
        }
        encerrarSessao(req);
        redirecionar(req, resp, "/ideias");
    }

    private void entrar(HttpServletRequest req, String nome, String senha) {
        Map<String, Object> r = auth.login(nome, senha);
        iniciarSessao(req, (String) r.get("token"), r.get("usuario"));
    }
}
