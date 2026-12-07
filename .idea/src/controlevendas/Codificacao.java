package controlevendas;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

final class Codificacao {
    private Codificacao() {}
    static String texto(String valor) {
        return Base64.getEncoder().encodeToString(valor.getBytes(StandardCharsets.UTF_8));
    }
    static String deTexto(String valor) {
        return new String(Base64.getDecoder().decode(valor), StandardCharsets.UTF_8);
    }
}
