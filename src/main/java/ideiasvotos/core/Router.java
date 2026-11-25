package ideiasvotos.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Router {
    @FunctionalInterface
    public interface Handler {
        Response tratar(Request req);
    }

    private record Rota(String metodo, Pattern regex, List<String> nomes, Handler handler) {}

    private static final Pattern PARAM = Pattern.compile("\\{(\\w+)}");
    private final List<Rota> rotas = new ArrayList<>();

    public void add(String metodo, String padrao, Handler handler) {
        StringBuilder re = new StringBuilder("^");
        List<String> nomes = new ArrayList<>();
        Matcher m = PARAM.matcher(padrao);
        int ultimo = 0;
        while (m.find()) {
            re.append(Pattern.quote(padrao.substring(ultimo, m.start())));
            re.append("([^/]+)");
            nomes.add(m.group(1));
            ultimo = m.end();
        }
        re.append(Pattern.quote(padrao.substring(ultimo))).append('$');
        rotas.add(new Rota(metodo, Pattern.compile(re.toString()), nomes, handler));
    }

    public Response despachar(Request req) {
        boolean caminhoExiste = false;
        for (Rota r : rotas) {
            Matcher m = r.regex().matcher(req.path);
            if (!m.matches()) continue;
            caminhoExiste = true;
            if (!r.metodo().equals(req.method)) continue;
            Map<String, String> params = new HashMap<>();
            for (int i = 0; i < r.nomes().size(); i++) params.put(r.nomes().get(i), m.group(i + 1));
            req.params = params;
            return r.handler().tratar(req);
        }
        if (caminhoExiste) throw new HttpException(405, "Método não permitido para este endpoint");
        throw HttpException.notFound("Endpoint não encontrado");
    }
}
