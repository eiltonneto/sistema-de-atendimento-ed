package clinica.web;

import clinica.model.Paciente;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JSON mínimo escrito à mão para o projeto não precisar de dependências.
 * Escreve objetos de pacientes e lê objetos JSON simples e planos
 * ({"chave": "texto" | número | null}), que é tudo que a API recebe.
 */
final class Json {
    private Json() {
    }

    static String paciente(Paciente p) {
        return "{\"id\":" + p.getId()
                + ",\"nome\":" + texto(p.getNome())
                + ",\"motivoConsulta\":" + texto(p.getMotivoConsulta())
                + ",\"prioridade\":" + texto(p.getPrioridade().getDescricao()) + "}";
    }

    static String pacientes(Paciente[] lista) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < lista.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(paciente(lista[i]));
        }
        return sb.append(']').toString();
    }

    static String erro(String mensagem) {
        return "{\"erro\":" + texto(mensagem) + "}";
    }

    static String mensagem(String mensagem, String pacienteJson) {
        return "{\"mensagem\":" + texto(mensagem)
                + (pacienteJson != null ? ",\"paciente\":" + pacienteJson : "") + "}";
    }

    /** Escapa e envolve em aspas. */
    static String texto(String valor) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : valor.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }

    /**
     * Lê um objeto JSON plano. Valores string viram String, números viram
     * Integer/Double e null vira null. Lança IllegalArgumentException se o JSON for inválido.
     */
    static Map<String, Object> lerObjeto(String json) {
        Parser parser = new Parser(json == null ? "" : json);
        Map<String, Object> resultado = parser.objeto();
        parser.fim();
        return resultado;
    }

    private static final class Parser {
        private final String s;
        private int i;

        Parser(String s) {
            this.s = s;
        }

        Map<String, Object> objeto() {
            espacos();
            esperar('{');
            Map<String, Object> mapa = new LinkedHashMap<>();
            espacos();
            if (proximo() == '}') {
                i++;
                return mapa;
            }
            while (true) {
                espacos();
                String chave = string();
                espacos();
                esperar(':');
                espacos();
                mapa.put(chave, valor());
                espacos();
                char c = proximo();
                i++;
                if (c == '}') {
                    return mapa;
                }
                if (c != ',') {
                    throw new IllegalArgumentException("JSON inválido: esperado ',' ou '}' na posição " + (i - 1));
                }
            }
        }

        private Object valor() {
            char c = proximo();
            if (c == '"') {
                return string();
            }
            if (s.startsWith("null", i)) {
                i += 4;
                return null;
            }
            int inicio = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) {
                i++;
            }
            if (inicio == i) {
                throw new IllegalArgumentException("JSON inválido: valor não suportado na posição " + i);
            }
            String numero = s.substring(inicio, i);
            try {
                return numero.matches("-?\\d+") ? (Object) Integer.valueOf(numero) : (Object) Double.valueOf(numero);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("JSON inválido: número '" + numero + "'");
            }
        }

        private String string() {
            esperar('"');
            StringBuilder sb = new StringBuilder();
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (i >= s.length()) {
                        break;
                    }
                    char e = s.charAt(i++);
                    switch (e) {
                        case 'n' -> sb.append('\n');
                        case 't' -> sb.append('\t');
                        case 'r' -> sb.append('\r');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'u' -> {
                            if (i + 4 > s.length()) {
                                throw new IllegalArgumentException("JSON inválido: escape \\u incompleto");
                            }
                            sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                            i += 4;
                        }
                        default -> sb.append(e); // \" \\ \/
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("JSON inválido: texto sem aspas de fechamento");
        }

        void fim() {
            espacos();
            if (i != s.length()) {
                throw new IllegalArgumentException("JSON inválido: conteúdo extra após o objeto");
            }
        }

        private char proximo() {
            if (i >= s.length()) {
                throw new IllegalArgumentException("JSON inválido: fim inesperado");
            }
            return s.charAt(i);
        }

        private void esperar(char c) {
            if (proximo() != c) {
                throw new IllegalArgumentException("JSON inválido: esperado '" + c + "' na posição " + i);
            }
            i++;
        }

        private void espacos() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
                i++;
            }
        }
    }
}
