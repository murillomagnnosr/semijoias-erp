# Gestão de Semijoias

Sistema ERP completo para a **gestão interna** de uma loja de semijoias, cobrindo
estoque, financeiro, vendas, clientes e gestão administrativa. O sistema **não possui
e-commerce** — é uma ferramenta de uso interno (back office) para a operação do negócio.

---

## Sobre o projeto

O **Gestão de Semijoias** centraliza toda a operação da loja em uma única plataforma web,
com API REST documentada e interface administrativa. Foi construído seguindo
**Clean Architecture** e princípios **SOLID**, com separação clara de responsabilidades
entre as camadas (entidade → repositório → serviço → DTO/mapper → controller).

Regras de negócio (como estoque mínimo, alertas, formas de pagamento e indicadores do
dashboard) são **parametrizáveis** pelo administrador, sem necessidade de alterar código.

---

## Funcionalidades

### Gestão e operação
- **Usuários e permissões (RBAC)** — perfis *Administrador* (acesso total) e *Operador*
  (acesso limitado), com cadastro, edição, bloqueio e exclusão lógica.
- **Categorias** — CRUD completo, com categorias padrão e estoque mínimo por categoria.
- **Produtos** — CRUD, busca por nome/categoria/código, preço de compra e venda,
  **custos adicionais** (frete, embalagem, taxas) e **cálculo automático do custo total**
  e do lucro unitário.
- **Clientes** — cadastro com CPF, telefone, WhatsApp, Instagram, e-mail e endereço.
- **Fornecedores** — cadastro e vínculo com produtos e contas a pagar.

### Estoque
- **Movimentações** de entrada, saída e ajuste, com histórico e consulta de saldo.
- **Inventário físico** — contagem, comparação com o sistema, identificação de
  divergências e **ajuste automático** de estoque ao concluir.
- Alertas de estoque baixo e sem estoque.

### Vendas
- Venda **avulsa** ou com **múltiplos itens**, para cliente cadastrado ou não identificado.
- **Formas de pagamento configuráveis** pelo administrador.
- **Baixa automática de estoque** e geração de lançamento financeiro ao confirmar;
  cancelamento estorna estoque e financeiro.

### Financeiro
- **Lançamentos** de entradas e saídas (vendas, recebimentos, compras, despesas, taxas, impostos).
- **Fluxo de caixa** por dia, semana, mês e ano (saldo inicial, entradas, saídas, saldo final).
- **Contas a pagar** e **contas a receber** com cadastro, edição, baixa e consulta.
- **Dashboard financeiro** — faturamento do dia/mês, receitas, despesas, lucro bruto e
  líquido, saldo atual, ticket médio, produtos e categorias mais vendidos.

### Relatórios, importação e exportação
- **Exportação para Excel (.xlsx)** de produtos, categorias, clientes, fornecedores,
  usuários, vendas, movimentações, contas a pagar/receber, inventários, lançamentos e configurações.
- **Importação** de planilhas **XLSX, XLS e CSV** (produtos, clientes, categorias, estoque),
  com validação de estrutura, campos obrigatórios e tipos, e relatório de erros por linha.
- **Modelos (templates)** de importação para download.

### Auditoria, logs e segurança
- **Auditoria** de todas as operações (usuário, data/hora, operação, valor anterior e novo).
- **Logs de negócio e técnicos** persistidos em banco (requisições da API, falhas de
  autenticação, erros e exceções).
- **Segurança** com Spring Security, autenticação **JWT** para a API, login por sessão para
  a interface web, senhas com **BCrypt** e controle de acesso por perfil.

### Interface
- Front-end em **Thymeleaf + Bootstrap 5** com identidade visual própria (branco e salmão),
  **tema claro e escuro**, dashboard com gráficos (**Chart.js**) e layout responsivo.

---

## Tecnologias utilizadas

### Backend
- **Java 21**
- **Spring Boot 3** (Web, Data JPA, Security, Validation, Thymeleaf)
- **Spring Security** + **JWT** (JJWT) + **BCrypt**
- **Hibernate** (JPA)
- **MapStruct** — mapeamento de objetos (entidade ↔ DTO)
- **Lombok** — redução de boilerplate
- **Flyway** — versionamento e migração do banco de dados

### Banco de dados
- **PostgreSQL 16**

### Frontend
- **Thymeleaf**
- **Bootstrap 5**
- **Chart.js**

### Documentação e integração
- **Swagger / OpenAPI** (springdoc) — documentação interativa da API REST
- **Apache POI** — exportação e importação de planilhas Excel

### Build e infraestrutura
- **Maven**
- **Docker** e **Docker Compose**

---

## Arquitetura

O projeto adota **Clean Architecture** e **SOLID**, organizado em camadas:

```
com.semijoiaserp
├── config/security   # Spring Security, JWT, filtros
├── controller        # Controllers REST (api) e Web (Thymeleaf)
├── service           # Regras de negócio
├── repository        # Acesso a dados (Spring Data JPA)
├── entity            # Entidades JPA
├── dto               # Objetos de transferência (request/response)
├── mapper            # Mapeadores MapStruct
├── dashboard         # Indicadores gerenciais
├── importacao        # Importação de planilhas
├── exportacao        # Exportação para Excel
├── audit / log       # Auditoria e logs
├── exception         # Tratamento global de erros
└── validation        # Validações customizadas
```

Recursos:

```
src/main/resources
├── templates         # Páginas Thymeleaf
├── static            # CSS, JavaScript e imagens
└── db/migration      # Scripts Flyway (versionamento do banco)
```

---

## Licença

Projeto distribuído sob a licença **Apache 2.0**.
