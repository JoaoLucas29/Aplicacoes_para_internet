package ideiasvotos.servlet;

import ideiasvotos.api.ApiException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;
import java.util.regex.Pattern;

public abstract class BaseServlet extends HttpServlet {
    protected static final String TOKEN = "jwt";
    protected static final String USUARIO = "usuario";
    private static final Pattern DIGITOS = Pattern.compile("\\d{1,18}");
    private static final Pattern RETORNO_SEGURO = Pattern.compile("^/[A-Za-z0-9_\\-/?=&]*$");

    protected String token(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (String) s.getAttribute(TOKEN);
    }

    protected boolean logado(HttpServletRequest req) {
        return token(req) != null;
    }

    @SuppressWarnings("unchecked")
    protected Map<String, Object> usuario(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (Map<String, Object>) s.getAttribute(USUARIO);
    }

    protected void iniciarSessao(HttpServletRequest req, String token, Object usuario) {
        req.getSession(true);
        req.changeSessionId();
        HttpSession s = req.getSession();
        s.setAttribute(TOKEN, token);
        s.setAttribute(USUARIO, usuario);
    }

    protected void encerrarSessao(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();
    }

    protected boolean exigirLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (logado(req)) return true;
        flash(req, "erro", "Faça login para continuar.");
        redirecionar(req, resp, "/login");
        return false;
    }

    protected void flash(HttpServletRequest req, String tipo, String mensagem) {
        req.getSession(true).setAttribute("flash_" + tipo, mensagem);
    }

    protected void redirecionar(HttpServletRequest req, HttpServletResponse resp, String caminho) throws IOException {
        resp.sendRedirect(req.getContextPath() + caminho);
    }

    protected void render(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }

    protected void tratarErro(HttpServletRequest req, HttpServletResponse resp, ApiException e, String voltar)
            throws ServletException, IOException {
        if (e.getStatus() == 401 && logado(req)) {
            encerrarSessao(req);
            flash(req, "erro", "Sua sessão expirou. Entre novamente.");
            redirecionar(req, resp, "/login");
            return;
        }
        if (e.getStatus() >= 500 || voltar == null) {
            paginaDeErro(req, resp, e);
            return;
        }
        flash(req, "erro", e.getMessage());
        redirecionar(req, resp, voltar);
    }

    protected void paginaDeErro(HttpServletRequest req, HttpServletResponse resp, ApiException e)
            throws ServletException, IOException {
        resp.setStatus(e.getStatus() >= 500 ? e.getStatus() : 500);
        req.setAttribute("mensagem", e.getMessage());
        render(req, resp, "erro");
    }

    protected String param(HttpServletRequest req, String nome) {
        String v = req.getParameter(nome);
        return v == null ? "" : v.trim();
    }

    protected String[] partes(HttpServletRequest req) {
        String p = req.getPathInfo();
        if (p == null || p.equals("/")) return new String[0];
        return p.substring(1).split("/");
    }

    protected boolean ehId(String s) {
        return s != null && DIGITOS.matcher(s).matches() && Long.parseLong(s) > 0;
    }

    protected String retornoSeguro(HttpServletRequest req, String padrao) {
        String r = param(req, "retorno");
        if (!r.isEmpty() && !r.startsWith("//") && RETORNO_SEGURO.matcher(r).matches()) return r;
        return padrao;
    }
}
