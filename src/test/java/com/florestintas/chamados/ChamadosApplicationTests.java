package com.florestintas.chamados;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

class ChamadosApplicationTests {

    @Test
    void devePossuirAnotacaoSpringBootApplication() {
        SpringBootApplication anotacao =
                ChamadosApplication.class.getAnnotation(SpringBootApplication.class);
        assertNotNull(anotacao);
    }
}