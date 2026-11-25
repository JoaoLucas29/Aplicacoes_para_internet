package ideiasvotos.core;

import org.mindrot.jbcrypt.BCrypt;

public final class Senha {
    private static final int CUSTO = 10;

    private Senha() {}

    public static String hash(String senha) {
        return BCrypt.hashpw(senha, BCrypt.gensalt(CUSTO));
    }

    public static boolean confere(String senha, String hash) {
        try {
            String h = hash.startsWith("$2y$") ? "$2a$" + hash.substring(4) : hash;
            return BCrypt.checkpw(senha, h);
        } catch (IllegalArgumentException e) { 
            return false;
        }
    }
}
