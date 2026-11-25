package ideiasvotos;

import ideiasvotos.core.Config;

public final class Main {
    private Main() {}

    public static void main(String[] args) throws Exception {
        try {
            Config.jwtSegredo(); 
        } catch (IllegalStateException e) {
            System.err.println("Defina JWT_SECRET com pelo menos 32 caracteres. Abortando.");
            System.exit(1);
        }
        Servidor servidor = Servidor.padrao();
        Runtime.getRuntime().addShutdownHook(new Thread(servidor::parar));
        servidor.iniciar();
        System.out.println("Ideias & Votos API ouvindo na porta " + servidor.porta() + " (GET /api/health)");
    }
}
