package ideiasvotos.core;

public final class Texto {
    private Texto() {}

    public static String trim(String s) {
        int ini = 0, fim = s.length();
        while (ini < fim && ehBranco(s.charAt(ini))) ini++;
        while (fim > ini && ehBranco(s.charAt(fim - 1))) fim--;
        return s.substring(ini, fim);
    }

    private static boolean ehBranco(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r' || c == '\0' || c == '\u000B';
    }

    public static int tamanho(String s) {
        return s.codePointCount(0, s.length());
    }

    public static boolean soDigitos(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }
}
