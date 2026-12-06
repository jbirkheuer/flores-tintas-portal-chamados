# Portal Interno de Chamados — Flores Tintas

MVP do **Portal Interno de Chamados da Flores Tintas** para registro, triagem e acompanhamento de suporte técnico e sistêmico nas lojas **001, 011, 013, 015, 105 e 107**.

## Objetivo do Projeto

Substituir o fluxo informal de abertura de ocorrências via WhatsApp e transcrição manual no Trello por um canal web centralizado, padronizado e auditável, apoiando a eficiência operacional no balcão, caixa e suporte técnico (**ODS 8 — meta 8.2**).

## Escopo Funcional (MVP)

- **Unidades atendidas:** Lojas `001`, `011`, `013`, `015`, `105` e `107`.
- **Categorias de atendimento:**
  - PDV / Frente de Caixa
  - Impressora Fiscal
  - Máquina Tintométrica
  - ERP AutCom / CITEL
  - Outros / Infraestrutura
- **Controle de acesso por perfil:**
  - **Colaborador de Loja:** abertura padronizada de chamados e acompanhamento da própria unidade.
  - **Analista de TI:** abertura de chamados, filtros por unidade/categoria/status, atualização de andamento (incluindo *Aguardando CITEL*) e registro no histórico cronológico.

## Pilha Tecnológica

- **Linguagem e Framework:** Java 21 LTS + Spring Boot 3.x
- **Segurança:** Spring Security com `BCryptPasswordEncoder` e validação de entradas (Jakarta Bean Validation)
- **Camada Web:** Spring MVC + Thymeleaf + CSS responsivo e acessível
- **Persistência:** PostgreSQL (com suporte à execução local em memória para demonstração)
- **Qualidade, Cobertura e CI:** JUnit 5, Mockito, JaCoCo (`0.8.12`) e GitHub Actions

## Estrutura do Projeto

    flores-tintas-chamados/
    ├── .github/
    │   └── workflows/
    │       └── ci.yml           # Pipeline de Integração Contínua (CI - Testes e Cobertura)
    ├── pom.xml
    ├── README.md
    └── src/
        ├── main/
        │   ├── java/com/florestintas/chamados/
        │   │   ├── config/        # Configurações de segurança (BCrypt e cabeçalhos)
        │   │   ├── controller/    # Controladores MVC e tratamento global de exceções
        │   │   ├── model/         # Entidades e enums do domínio (Chamado, Unidade, Usuario, Histórico)
        │   │   ├── repository/    # Repositório e dados iniciais de demonstração
        │   │   └── service/       # Regras de negócio, autorização por perfil e autenticação
        │   └── resources/
        │       ├── static/css/    # Folha de estilos com foco visível e contraste acessível
        │       └── templates/     # Telas Thymeleaf (login, abertura/fila e resultado/histórico)
        └── test/
            └── java/com/florestintas/chamados/ # Suítes de testes unitários e de integração

## Como Executar Localmente

### Pré-requisitos
- **Java 21 (JDK 21 LTS)**
- **Apache Maven**

### Passos para execução

1. Clone o repositório e acesse a pasta raiz do projeto:

       git clone https://github.com/jbirkheuer/flores-tintas-portal-chamados.git
       cd flores-tintas-portal-chamados

2. Inicie a aplicação com o Maven:

       mvn spring-boot:run

3. Acesse no navegador:

       http://localhost:8080/

## Acessibilidade, ODS, Testes e CI

- **Alinhamento ao ODS 8 (Meta 8.2):** Interface planejada para reduzir retrabalho operacional no balcão e frente de caixa, com contraste reforçado, suporte a movimento reduzido (`prefers-reduced-motion`) e navegação por teclado (`focus-visible`).
- **Testes Automatizados e Cobertura:** Suíte com 51 testes executada via `mvn clean test` com geração de relatório pelo **JaCoCo `0.8.12`** em `target/site/jacoco/` (100,00% de cobertura de linhas e 99,94% de instruções nas 14 classes).
- **Integração Contínua (GitHub Actions):** Workflow **CI - Testes e Cobertura** (`.github/workflows/ci.yml`) configurado para compilar o projeto e rodar os testes automaticamente em `push` e `pull_request`.

### Contas Fictícias de Demonstração
- **Perfil Colaborador (Loja 011):** usuário `loja011` | senha `Loja011@Demo`
- **Perfil Analista de TI:** usuário `analista.ti` | senha `SuporteTi@Demo`

- **Revisão Técnica:** Arquitetura em camadas validada com foco em segurança de erros (`include-stacktrace=never`), variáveis de ambiente PostgreSQL, cobertura automatizada de testes e acessibilidade operacional.