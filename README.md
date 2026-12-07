# Portal Interno de Chamados — Flores Tintas

MVP do **Portal Interno de Chamados da Flores Tintas** para registro, triagem e acompanhamento de suporte técnico e sistêmico nas lojas **001, 011, 013, 015, 105 e 107**.

- **Aplicação online (MVP):** https://flores-tintas-portal-chamados.onrender.com/

## Objetivo do Projeto

Substituir o fluxo informal de abertura de ocorrências via WhatsApp e transcrição manual no Trello por um canal web centralizado, padronizado e auditável, apoiando a eficiência operacional no balcão, caixa e suporte técnico (**ODS 8 — meta 8.2**).

## Escopo Funcional (MVP)

- **Unidades atendidas:** Lojas `001`, `011`, `013`, `015`, `105` e `107`.
- **Categorias de atendimento:**
  - Balcão/Vendas
  - Caixa
  - Impressoras
  - Máquina Tintométrica
  - Relatórios (AutCom)
  - Infraestrutura
  - Outros (com campo de modalidade e validação no servidor)
- **Urgência e status:**
  - Urgência: Crítica, Alta, Média e Baixa (fila ordenada por urgência e número do chamado).
  - Status: Aberto, Em Andamento, Aguardando CITEL e Concluído (com cores personalizadas).
- **Controle de acesso por perfil:**
  - **Colaborador de Loja:** abertura padronizada de chamados (com anexo de evidências), consulta de detalhes e acompanhamento restrito à própria unidade.
  - **Analista de TI:** abertura de chamados, filtros por loja/categoria/status, visualização de evidências, atualização de status (incluindo *Aguardando CITEL*) com observação técnica obrigatória e registro no histórico cronológico.
- **Evidências em disco:** suporte a múltiplos arquivos (`PNG`, `JPG`, `JPEG`, `WEBP` e `PDF` até `5 MB` cada), salvos com `UUID` em diretório configurável, com validação de extensão e tamanho, limpeza de arquivos em caso de falha no lote, proteção contra *path traversal*, bloqueio de referências textuais com `javascript:` e entrega `inline`.
- **Recursos de interface (client-side):** modo de alto contraste com persistência no navegador, validação prévia de anexos, busca rápida na fila, indicadores por loja/categoria e aviso de mudança de status por navegador (`localStorage`).

## Stack

- **Linguagem e Framework:** Java 21 LTS + Spring Boot 3.x
- **Segurança:** Spring Security (`BCryptPasswordEncoder`, cabeçalhos HTTP/CSP e CSRF); autorização por perfil e unidade aplicada nas camadas de controle e serviço; validação de entradas com Bean Validation
- **Camada Web:** Spring MVC + Thymeleaf + CSS responsivo e acessível + JavaScript sem dependências externas
- **Persistência e Arquivos:** Repositório em memória com carga inicial de demonstração e armazenamento de evidências em disco (evolução planejada para PostgreSQL/JPA)
- **Qualidade, Cobertura e CI:** JUnit 5, Mockito, JaCoCo (`0.8.12`) e GitHub Actions
- **Deploy e Monitoramento:** Docker (`Dockerfile`), hospedagem na nuvem via Render e monitoramento de disponibilidade via UptimeRobot

## Estrutura do Projeto

```text
flores-tintas-portal-chamados/
├── .github/
│   └── workflows/
│       └── ci.yml               # Pipeline de Integração Contínua (CI - Testes e Cobertura)
├── Dockerfile                   # Build e execução da aplicação (Java 21) no Render
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/florestintas/chamados/
    │   │   ├── config/          # Configurações de segurança (BCrypt, CSP e cabeçalhos)
    │   │   ├── controller/      # Controladores MVC e tratamento global de exceções
    │   │   ├── model/           # Modelo de domínio e enums (Chamado, Unidade, Usuario, Histórico)
    │   │   ├── repository/      # Repositório em memória e dados iniciais de demonstração
    │   │   └── service/         # Regras de negócio, autenticação, autorização e evidências
    │   └── resources/
    │       ├── static/css/      # Folha de estilos com foco visível e contraste acessível
    │       ├── static/js/       # Alto contraste, validação de anexos, busca rápida e avisos de status
    │       └── templates/       # Telas Thymeleaf (login, abertura/fila e resultado/histórico)
    └── test/
        └── java/com/florestintas/chamados/  # Testes unitários (modelo, serviço, repositório, controller) e teste de inicialização da aplicação
```

## Como Executar Localmente

### Pré-requisitos
- **Java 21 (JDK 21 LTS)**
- **Apache Maven**

### Passos para execução

1. Clone o repositório e acesse a pasta raiz do projeto:

   ```bash
   git clone https://github.com/jbirkheuer/flores-tintas-portal-chamados.git
   cd flores-tintas-portal-chamados
   ```

2. Inicie a aplicação com o Maven:

   ```bash
   mvn spring-boot:run
   ```

3. Acesse no navegador:

   ```text
   http://localhost:8080/
   ```

4. Execute a suíte de testes e gere o relatório de cobertura do JaCoCo:

   ```bash
   mvn clean test jacoco:report
   ```

### Variáveis de ambiente opcionais

| Variável | Padrão | Descrição |
|---|---|---|
| `PORT` | `8080` | Porta HTTP da aplicação |
| `EVIDENCIAS_DIR` | `uploads/evidencias` | Diretório de armazenamento dos anexos |

> **Atenção:** os dados ficam em memória e os anexos em disco local do contêiner. Reinicializações ou novos deploys restauram os dados de demonstração e podem remover os anexos enviados.

## Acessibilidade, ODS, Testes, CI e Operação

- **Alinhamento ao ODS 8 (Meta 8.2):** interface planejada para reduzir retrabalho operacional no balcão e frente de caixa, com alto contraste, suporte a movimento reduzido (`prefers-reduced-motion`), foco visível (`:focus-visible`), áreas de toque mínimas e indicação de status/urgência além da cor.
- **Testes Automatizados e Cobertura:** suíte com **65 testes** (JUnit 5 e Mockito) executada via `mvn clean test jacoco:report`, com relatório do **JaCoCo `0.8.12`** em `target/site/jacoco/` (**99,06% de cobertura de instruções** e **98,75% de linhas**).
- **Integração Contínua (GitHub Actions):** workflow **CI - Testes e Cobertura** (`.github/workflows/ci.yml`) configurado para compilar o projeto e rodar os testes automaticamente em `push` e `pull_request`.
- **Deploy e Monitoramento em Produção:** aplicação publicada na nuvem via **Render** (runtime Docker) e acompanhada quanto à disponibilidade (`UP`) por meio do **UptimeRobot**.

### Contas Fictícias de Demonstração

Estas contas existem apenas para avaliação e testes do MVP:

- **Perfil Colaborador (Loja 011):** usuário `loja011` | senha `Loja011@Demo`
- **Perfil Colaborador (Loja 105):** usuário `loja105` | senha `Loja105@Demo`
- **Perfil Analista de TI:** usuário `analista.ti` | senha `SuporteTi@Demo`

## Escopo do MVP e Evoluções Futuras

- Para viabilizar uma entrega estável e testada, o projeto utiliza repositório em memória, evidências em disco e contas de demonstração pré-configuradas (sem cadastro de usuários nesta etapa).
- **Limitações conhecidas:** a busca rápida, os indicadores e os avisos de mudança de status funcionam no navegador (sobre os chamados exibidos na tela e dados do `localStorage`), não no servidor; não há limite de tentativas de login nem regras de transição entre status.
- **Previstos para próximas evoluções:** persistência em PostgreSQL/Spring Data JPA, busca textual no servidor (título/descrição) e resumo consolidado de indicadores (`RF05`), notificações reais, testes de integração das rotas e integrações externas (AutCom/CITEL).
