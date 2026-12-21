package clinica.web;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonTest {

    @Test
    void lePrimitivosDeUmObjetoPlano() {
        Map<String, Object> mapa = Json.lerObjeto(" { \"nome\": \"Ana\", \"id\": 12, \"x\": null, \"preco\": 1.5 } ");
        assertEquals("Ana", mapa.get("nome"));
        assertEquals(Integer.valueOf(12), mapa.get("id"));
        assertNull(mapa.get("x"));
        assertTrue(mapa.containsKey("x"));
        assertEquals(Double.valueOf(1.5), mapa.get("preco"));
    }

    @Test
    void leEscapesEUnicode() {
        Map<String, Object> mapa = Json.lerObjeto("{\"t\":\"a\\\"b\\\\c\\n\\u00e9\"}");
        assertEquals("a\"b\\c\n\u00e9", mapa.get("t"));
    }

    @Test
    void objetoVazioEhValido() {
        assertTrue(Json.lerObjeto("{}").isEmpty());
    }

    @Test
    void rejeitaJsonInvalido() {
        assertThrows(IllegalArgumentException.class, () -> Json.lerObjeto(""));
        assertThrows(IllegalArgumentException.class, () -> Json.lerObjeto("nao-json"));
        assertThrows(IllegalArgumentException.class, () -> Json.lerObjeto("{\"a\":}"));
        assertThrows(IllegalArgumentException.class, () -> Json.lerObjeto("{\"a\":\"sem fim}"));
        assertThrows(IllegalArgumentException.class, () -> Json.lerObjeto("{\"a\":1} lixo"));
        assertThrows(IllegalArgumentException.class, () -> Json.lerObjeto("{\"a\":1,}"));
    }

    @Test
    void escreveTextoEscapandoCaracteresEspeciais() {
        assertEquals("\"a\\\"b\\\\c\\n\"", Json.texto("a\"b\\c\n"));
        assertEquals("\"\\u0001\"", Json.texto("\u0001"));
    }
}
