package com.florestintas.chamados;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockStatic;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

class ChamadosApplicationTest {

    @Test
    void deveInstanciarAplicacaoCorretamente() {
        ChamadosApplication application = new ChamadosApplication();
        assertNotNull(application);
    }

    @Test
    void deveExecutarMetodoMainSemErros() {
        String[] args = new String[]{"--spring.main.web-application-type=none"};

        try (MockedStatic<SpringApplication> mocked = mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(ChamadosApplication.class, args)).thenReturn(null);

            ChamadosApplication.main(args);

            mocked.verify(() -> SpringApplication.run(ChamadosApplication.class, args));
        }
    }
}