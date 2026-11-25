package ideiasvotos.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Json {
    private static final int PROFUNDIDADE_MAX = 64;

    private Json() {}

    /** @throws IllegalArgumentException se o texto não for JSON válido */
    public static Object parse(String texto) {
        Parser p = new Parser(texto);
        p.pularEspacos();
        Object v = p.valor();
        p.pularEspacos();
        if (p.i != texto.length()) throw p.erro("conteúdo após o fim do JSON");
        return v;
    }

    public static String stringify(Object o) {
        StringBuilder sb = new StringBuilder();
        escrever(sb, o);
        return sb.toString();
    }

    public static Map<String, Object> obj(Object... paresChaveValor) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int k = 0; k + 1 < paresChaveValor.length; k += 2) {
            m.put(String.valueOf(paresChaveValor[k]), paresChaveValor[k + 1]);
        }
        return m;
    }

    private static void escrever(StringBuilder sb, Object o) {
        if (o == null) {
            sb.append("null");
        } else if (o instanceof String s) {
            aspas(sb, s);
        } else if (o instanceof Number || o instanceof Boolean) {
            sb.append(o);
        } else if (o instanceof Map<?, ?> m) {
            sb.append('{');
            boolean primeiro = true;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (!primeiro) sb.append(',');
                primeiro = false;
                aspas(sb, String.valueOf(e.getKey()));
                sb.append(':');
                escrever(sb, e.getValue());
            }
            sb.append('}');
        } else if (o instanceof Iterable<?> it) {
            sb.append('[');
            boolean primeiro = true;
            for (Object x : it) {
                if (!primeiro) sb.append(',');
                primeiro = false;
                escrever(sb, x);
            }
            sb.append(']');
        } else {
            aspas(sb, o.toString());
        }
    }

    private static void aspas(StringBuilder sb, String s) {
        sb.append('"');
        for (int k = 0; k < s.length(); k++) {
            char c = s.charAt(k);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        sb.append('"');
    }

    private static final class Parser {
        final String s;
        int i = 0;
        int profundidade = 0;

        Parser(String s) {
            this.s = s;
        }

        IllegalArgumentException erro(String msg) {
            return new IllegalArgumentException("JSON inválido (" + msg + ") na posição " + i);
        }

        void pularEspacos() {
            while (i < s.length()) {
                char c = s.charAt(i);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') i++;
                else break;
            }
        }

        boolean ver(char c) {
            return i < s.length() && s.charAt(i) == c;
        }

        void exigir(char c) {
            if (!ver(c)) throw erro("esperava '" + c + "'");
            i++;
        }

        Object valor() {
            if (i >= s.length()) throw erro("fim inesperado");
            char c = s.charAt(i);
            return switch (c) {
                case '{' -> objeto();
                case '[' -> array();
                case '"' -> texto();
                case 't' -> literal("true", Boolean.TRUE);
                case 'f' -> literal("false", Boolean.FALSE);
                case 'n' -> literal("null", null);
                default -> numero();
            };
        }

        Object literal(String palavra, Object valor) {
            if (!s.startsWith(palavra, i)) throw erro("valor inesperado");
            i += palavra.length();
            return valor;
        }

        void entrar() {
            if (++profundidade > PROFUNDIDADE_MAX) throw erro("aninhamento profundo demais");
        }

        Map<String, Object> objeto() {
            entrar();
            Map<String, Object> m = new LinkedHashMap<>();
            exigir('{');
            pularEspacos();
            if (ver('}')) {
                i++;
                profundidade--;
                return m;
            }
            while (true) {
                pularEspacos();
                if (!ver('"')) throw erro("esperava uma chave");
                String chave = texto();
                pularEspacos();
                exigir(':');
                pularEspacos();
                m.put(chave, valor());
                pularEspacos();
                if (ver(',')) {
                    i++;
                    continue;
                }
                exigir('}');
                profundidade--;
                return m;
            }
        }

        List<Object> array() {
            entrar();
            List<Object> l = new ArrayList<>();
            exigir('[');
            pularEspacos();
            if (ver(']')) {
                i++;
                profundidade--;
                return l;
            }
            while (true) {
                pularEspacos();
                l.add(valor());
                pularEspacos();
                if (ver(',')) {
                    i++;
                    continue;
                }
                exigir(']');
                profundidade--;
                return l;
            }
        }

        String texto() {
            exigir('"');
            StringBuilder sb = new StringBuilder();
            while (true) {
                if (i >= s.length()) throw erro("texto sem fechamento");
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c < 0x20) throw erro("caractere de controle dentro do texto");
                if (c != '\\') {
                    sb.append(c);
                    continue;
                }
                if (i >= s.length()) throw erro("escape incompleto");
                char e = s.charAt(i++);
                switch (e) {
                    case '"', '\\', '/' -> sb.append(e);
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'u' -> {
                        if (i + 4 > s.length()) throw erro("escape \\u incompleto");
                        try {
                            sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                        } catch (NumberFormatException ex) {
                            throw erro("escape \\u inválido");
                        }
                        i += 4;
                    }
                    default -> throw erro("escape desconhecido");
                }
            }
        }

        Object numero() {
            int ini = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
            String n = s.substring(ini, i);
            if (n.isEmpty()) throw erro("valor inesperado");
            try {
                if (n.indexOf('.') >= 0 || n.indexOf('e') >= 0 || n.indexOf('E') >= 0) return Double.valueOf(n);
                return Long.valueOf(n);
            } catch (NumberFormatException ex) {
                throw erro("número inválido");
            }
        }
    }
}
