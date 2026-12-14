<p align="center"><img src="docs/banner-restaurante.svg" alt="Restaurante — Landing Page e API REST" width="640" /></p>

# Restaurante & Pizzaria — Landing Page + API

Projeto de portfólio full-stack: uma landing page em HTML/CSS/JavaScript puro consumindo uma API REST em Java/Spring Boot, com **cardápio online, registro de pedidos com baixa de estoque e reserva de mesa**.

> **Status:** projeto de estudo/portfólio, pensado para ser adaptado a um restaurante real — mas **não está em produção nem atende clientes hoje**. A marca de exemplo, **Sabor 84**, os dados de contato, o cardápio inicial e os depoimentos são fictícios/de demonstração.

[![CI](https://github.com/HernandesWolf/Restaurante-landing-page/actions/workflows/ci.yml/badge.svg)](https://github.com/HernandesWolf/Restaurante-landing-page/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16%20(Docker)-4169E1?logo=postgresql&logoColor=white)

![Landing page do Sabor 84 — banner principal](docs/screenshot-hero.png)

[O que está implementado](#o-que-está-implementado) · [Como rodar](#como-rodar-localmente) · [API](#api) · [Testes e CI](#testes-e-ci) · [Limitações e roadmap](#limitações-e-roadmap) · [Licença](#licença)

---

## O que está implementado

**Front-end (`frontend/`)**

- Página única com cabeçalho, banner, sobre, **cardápio com filtro por categoria**, depoimentos (marcados como exemplo), **formulário de reserva**, localização com mapa e rodapé.
- Botão **Peça Agora** com modal de pedido: carrinho, total calculado na tela e observações.
- Cardápio carregado da API; se a API estiver fora do ar, a página mostra um cardápio de demonstração com aviso.
- Menu mobile, toasts de feedback, validação no cliente e cuidados de acessibilidade (skip link, foco, `aria-live`).
- **Dados da marca em um único arquivo:** [`frontend/js/config.js`](frontend/js/config.js) (nome, slogan, contato, horários, mapa, depoimentos e URL da API).

**Back-end (`backend/`)**

- API REST com Java 17, Spring Boot 3.3.5, Spring Data JPA e PostgreSQL (H2 em memória no perfil `dev` e nos testes).
- **Pedido transacional:** valida itens, calcula o total no servidor e dá baixa no estoque com trava pessimista; se faltar estoque, nada é salvo (HTTP 422).
- **Reservas** com validação (data futura, 1 a 20 pessoas).
- **Login admin com JWT** (senha com BCrypt); rotas internas de reservas do dia e relatório protegidas por papel `ADMIN`. Todo o restante é negado por padrão.
- **Relatório de faturamento do dia** (pedidos cancelados não contam).
- Erros padronizados em JSON, CORS configurável por variável de ambiente e Docker multi-stage com usuário sem privilégios.

## Estrutura

```text
Restaurante-landing-page/
├── frontend/
│   ├── index.html
│   ├── css/styles.css
│   └── js/
│       ├── config.js        ← personalização da marca (dados de exemplo)
│       └── app.js
├── backend/
│   ├── pom.xml
│   ├── Dockerfile
│   ├── docker-compose.yml   ← API + PostgreSQL 16
│   ├── .env.example         ← nomes das variáveis (sem valores reais)
│   └── src/main/java/com/restaurante/
│       ├── controller/      entrada HTTP da API
│       ├── service/         regras de negócio
│       ├── repository/      acesso ao banco (Spring Data JPA)
│       ├── model/           entidades JPA
│       ├── dto/             records de entrada/saída
│       ├── security/        JWT, BCrypt e regras de acesso
│       └── config/          tratamento de erros e dados iniciais (seed)
├── docs/                    banner e screenshot
└── README.md
```

## Como rodar localmente

### 1) Back-end sem instalar PostgreSQL (perfil `dev`)

Requer **JDK 17+** e **Maven**. O perfil `dev` usa H2 em memória e cria o cardápio de exemplo e o usuário admin a partir das variáveis de ambiente (com padrões apenas de desenvolvimento — veja abaixo).

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

A API sobe em `http://localhost:8080`.

### 2) Front-end

```bash
cd frontend
python3 -m http.server 5500
```

Abra `http://localhost:5500`. A página chama a API na URL definida em `frontend/js/config.js` (`apiUrl`).

### Alternativas de back-end

**Com Docker (API + PostgreSQL 16):**

```bash
cd backend
cp .env.example .env   # defina valores próprios, principalmente JWT_SECRET e ADMIN_PASSWORD
docker compose up --build
```

**Com PostgreSQL local:** crie o banco `restaurante`, ajuste as variáveis `DB_URL`, `DB_USER` e `DB_PASS` e rode `mvn spring-boot:run` (sem perfil) dentro de `backend/`.

### Variáveis de ambiente

Apenas os nomes — valores reais ficam fora do repositório. Os padrões embutidos no código são **somente para desenvolvimento local** e precisam ser trocados em qualquer ambiente exposto:

| Variável | Uso |
|---|---|
| `DB_URL` | JDBC do PostgreSQL (`jdbc:postgresql://host:porta/banco`) |
| `DB_USER` / `DB_PASS` | Usuário e senha do banco |
| `JWT_SECRET` | Chave que assina os tokens (mínimo de 32 caracteres) |
| `ADMIN_USER` / `ADMIN_PASSWORD` | Admin criado na primeira subida (seed) |
| `CORS_ORIGINS` | Origens do front-end permitidas, separadas por vírgula |
| `PORT` | Porta da API |

## API

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| GET | `/cardapio` | público | Itens ativos do cardápio |
| GET | `/cardapio/{categoria}` | público | Itens de uma categoria (`pizzas`, `massas`, `bebidas`, `sobremesas` no seed); `404` se a categoria não existir |
| POST | `/pedido` | público | Cria pedido: valida, calcula o total e baixa o estoque |
| GET | `/pedido/{id}` | público | Consulta o pedido (a resposta não inclui telefone) |
| POST | `/reserva` | público | Registra uma reserva |
| GET | `/reserva/dia/{data}` | 🔒 admin | Reservas de um dia (`YYYY-MM-DD`) |
| POST | `/auth/login` | público | Autentica o admin e devolve o token JWT |
| GET | `/relatorios/faturamento-dia?data=YYYY-MM-DD` | 🔒 admin | Nº de pedidos e faturamento do dia |

Exemplos (com a API local no ar):

```bash
curl http://localhost:8080/cardapio

curl -X POST http://localhost:8080/pedido \
  -H "Content-Type: application/json" \
  -d '{"nomeCliente":"Ana","itens":[{"produtoId":1,"quantidade":2}]}'

# Login admin (use as credenciais definidas nas suas variáveis de ambiente)
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"<ADMIN_USER>","senha":"<ADMIN_PASSWORD>"}'
# Depois: curl -H "Authorization: Bearer <token>" "http://localhost:8080/relatorios/faturamento-dia?data=2026-12-14"
```

### Erros

Formato único: `{ "status": ..., "mensagem": "...", "erros": { ... }, "timestamp": "..." }`.

| Código | Quando |
|---|---|
| 400 | Dados inválidos (`erros` indica o campo) ou JSON/data malformados |
| 401 | Sem token, token inválido/expirado ou login incorreto |
| 404 | Categoria, produto ou pedido inexistente |
| 422 | Regra de negócio: estoque insuficiente |

## Personalização

| O que mudar | Onde |
|---|---|
| Nome, slogan, endereço, telefone/WhatsApp, horários, Instagram, mapa, depoimentos, `apiUrl` | `frontend/js/config.js` |
| Cores e fontes | variáveis `:root` em `frontend/css/styles.css` |
| Cardápio inicial | seed em `backend/src/main/java/com/restaurante/config/DataSeeder.java` (só roda com o banco vazio) |
| Credenciais/chaves/origens | variáveis de ambiente (tabela acima) |

Os depoimentos do projeto são exemplos identificados com a etiqueta "exemplo" na página. Para uso real, troque por depoimentos verdadeiros, com autorização de quem depôs.

Hoje **não há CRUD administrativo**: alterar o cardápio depois do seed é feito direto no banco (por exemplo, `UPDATE produto SET ativo = false WHERE id = ...` para tirar um item do ar sem apagar).

## Testes e CI

**6 testes de integração** (`MockMvc` + Spring Boot, perfil `dev`/H2) em `backend/src/test/java/com/restaurante/RestauranteApiTest.java`, cobrindo: cardápio e categoria inválida (404), cálculo de total com baixa de estoque, estoque insuficiente (422 sem alterar o estoque), pedido sem itens (400), reserva válida e no passado, e proteção das rotas internas com login JWT.

```bash
cd backend
mvn test     # roda a suíte
mvn verify   # o mesmo comando do CI
```

O workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) roda em push para `main` e em pull requests, com dois jobs: back-end (`mvn -B verify`, JDK 17) e front-end (checagem de sintaxe dos arquivos JS com `node --check`). Não há testes automatizados do front-end além dessa checagem de sintaxe.

## Limitações e roadmap

**Limitações da versão atual**

- Sem pagamento online: o pedido é apenas registrado (sem cobrança, Pix ou cartão).
- Sem painel administrativo, sem CRUD de produtos/categorias e sem endpoint para mudar o status do pedido — o status existe no modelo, mas não há fluxo de atualização.
- Sem notificações (WhatsApp/e-mail) e sem confirmação automática de reserva: o sistema registra; a confirmação é manual.
- `GET /pedido/{id}` é público (sem telefone na resposta), então quem souber um id consegue ver nome, itens e total daquele pedido.
- Sem migrações versionadas de banco (o esquema é gerenciado pelo Hibernate) e sem documentação OpenAPI/Swagger.
- Front-end e back-end são publicados separadamente; não há deploy configurado neste repositório.

**Roadmap (ainda não implementado)**

- [ ] CRUD administrativo de produtos e categorias + painel simples de pedidos/reservas do dia
- [ ] Atualização de status do pedido (em preparo, saiu para entrega…)
- [ ] Aviso de novo pedido/reserva (WhatsApp ou e-mail)
- [ ] Pagamento online (Pix)
- [ ] Migrações versionadas (Flyway) e documentação OpenAPI
- [ ] Testes automatizados do front-end

### Antes de qualquer uso real

- [ ] Definir `JWT_SECRET` próprio e longo e trocar `ADMIN_PASSWORD` (os padrões são só de desenvolvimento)
- [ ] Ajustar `CORS_ORIGINS` para o domínio real do front e `apiUrl` em `config.js` para a URL real da API
- [ ] Substituir dados de exemplo (marca, contato, cardápio, depoimentos) pelos dados reais
- [ ] Testar pedido e reserva de ponta a ponta no ambiente publicado

## Stack

HTML5 · CSS3 (Flex/Grid) · JavaScript puro · Java 17 · Spring Boot 3.3.5 (Web, Data JPA, Validation, Security) · JWT (jjwt 0.12.6) + BCrypt · PostgreSQL 16 / H2 · Docker e Docker Compose · GitHub Actions.

## Autor

**HernandesWolf** — [GitHub](https://github.com/HernandesWolf) · [LinkedIn](https://www.linkedin.com/in/ernandes-j-barboza-a455232b5/)

## Licença

Este repositório ainda **não tem arquivo de licença** — decisão pendente do autor. Até lá, nenhum direito de uso, cópia ou distribuição é concedido por este README.
