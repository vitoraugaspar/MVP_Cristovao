package utils;

import java.util.Random;

public class GeradorID {

    private static final String letras = "abcdefghijklmnopqrstuvwxyz";
    private static final Random random = new Random();

    public static String gerarID() {

        StringBuilder id = new StringBuilder();

        for (int i = 0; i < 3; i++) {
            id.append(random.nextInt(10));
        }

        for (int i = 0; i < 4; i++) {
            int indice = random.nextInt(letras.length());
            id.append(letras.charAt(indice));
        }
        return id.toString();
    }
}
