# Portal Interno de Chamados — Flores Tintas

MVP do **Portal Interno de Chamados da Flores Tintas** para registro, triagem e acompanhamento de suporte técnico e sistêmico nas lojas **001, 011, 013, 015, 105 e 107**.

- **Aplicação online (MVP):** [https://flores-tintas-portal-chamados.onrender.com/](https://flores-tintas-portal-chamados.onrender.com/)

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
  - **Colaborador de Loja:** abertura padronizada de chamados (com anexo de evidências), consulta de detalhes e acompanhamento restrito à própria unidade.
  - **Analista de TI:** abertura de chamados, filtros por loja/categoria/status, visualização de evidências, atualização de status (incluindo *Aguardando CITEL*) com observação técnica obrigatória e registro no histórico cronológico.
- **Evidências em disco:** suporte a múltiplos arquivos (`PNG`, `JPG`, `JPEG`, `WEBP` e `PDF` até `5 MB`), salvos com `UUID` em diretório configurável, com validação contra *path traversal*, sanitização de referências e entrega `inline`.

## Stack

- **Linguagem e Framework:** Java 21 LTS + Spring Boot 3.x
- **Segurança:** Spring Security com `BCryptPasswordEncoder`, controle de acesso por perfil/unidade e validação de entradas
- **Camada Web:** Spring MVC + Thymeleaf + CSS responsivo e acessível
- **Persistência e Arquivos:** Repositório em memória com carga inicial de demonstração e armazenamento de evidências em disco (evolução planejada para PostgreSQL/JPA)
- **Qualidade, Cobertura e CI:** JUnit 5, Mockito, JaCoCo (`0.8.12`) e GitHub Actions
- **Deploy e Monitoramento:** Hospedagem na nuvem via Render e monitoramento de disponibilidade contínuo via UptimeRobot

## Estrutura do Projeto

    flores-tintas-portal-chamados/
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
        │   │   ├── repository/    # Repositório em memória e dados iniciais de demonstração
        │   │   └── service/       # Regras de negócio, autenticação, autorização e evidências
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

4. Para executar a suíte de testes e gerar o relatório de cobertura do JaCoCo:

       mvn clean test jacoco:report

## Acessibilidade, ODS, Testes, CI e Operação

- **Alinhamento ao ODS 8 (Meta 8.2):** Interface planejada para reduzir retrabalho operacional no balcão e frente de caixa, com contraste reforçado, suporte a movimento reduzido (`prefers-reduced-motion`), foco visível (`:focus-visible`) e indicação de status/urgência além da cor.
- **Testes Automatizados e Cobertura:** Suíte com **63 testes** executada via `mvn clean test jacoco:report` com geração de relatório pelo **JaCoCo `0.8.12`** em `target/site/jacoco/` (**99,62% de cobertura de instruções** e **99,78% de linhas**).
- **Integração Contínua (GitHub Actions):** Workflow **CI - Testes e Cobertura** (`.github/workflows/ci.yml`) configurado para compilar o projeto e rodar os testes automaticamente em `push` e `pull_request`.
- **Deploy e Monitoramento em Produção:** Aplicação publicada na nuvem via **Render** em [https://flores-tintas-portal-chamados.onrender.com/](https://flores-tintas-portal-chamados.onrender.com/) e acompanhada quanto à disponibilidade (`UP`) por meio do **UptimeRobot**.

### Contas Fictícias de Demonstração
- **Perfil Colaborador (Loja 011):** usuário `loja011` | senha `Loja011@Demo`
- **Perfil Colaborador (Loja 105):** usuário `loja105` | senha `Loja105@Demo`
- **Perfil Analista de TI:** usuário `analista.ti` | senha `SuporteTi@Demo`

## Escopo do MVP e Evoluções Futuras

- Para viabilizar uma entrega estável e testada no escopo do MVP, o projeto utiliza repositório em memória, evidências em disco e contas de demonstração pré-configuradas (sem cadastro de usuários nesta etapa).
- Recursos como persistência em banco relacional (`PostgreSQL`/`Spring Data JPA`), busca textual e resumo de indicadores (`RF05`) e integrações externas ficam previstos para próximas evoluções.