package com.florestintas.chamados;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

class ChamadosApplicationTest {

    @Test
    void devePossuirAnotacaoSpringBootApplication() {
        SpringBootApplication anotacao =
                ChamadosApplication.class.getAnnotation(SpringBootApplication.class);
        assertNotNull(anotacao);
    }

    @Test
    void devePossuirMetodoMainPublicoEEstatico() throws NoSuchMethodException {
        Method mainMethod = ChamadosApplication.class.getDeclaredMethod("main", String[].class);
        assertEquals("main", mainMethod.getName());
        assertTrue(Modifier.isPublic(mainMethod.getModifiers()));
        assertTrue(Modifier.isStatic(mainMethod.getModifiers()));
    }

    @Test
    void devePertencerAoPacoteBaseCorreto() {
        assertEquals("com.florestintas.chamados", ChamadosApplication.class.getPackageName());
    }

    @Test
    void deveExecutarMetodoMainSemErros() {
        assertDoesNotThrow(() -> ChamadosApplication.main(new String[]{
                "--spring.main.web-application-type=servlet",
                "--spring.main.banner-mode=off",
                "--server.port=0"
        }));
    }
}