<p align="center"><img src="docs/banner-restaurante.svg" alt="Restaurante — Landing Page e API REST" width="100%" /></p>

# Restaurante & Pizzaria — Landing Page + API

Base pronta para **restaurantes, pizzarias e lanchonetes** que querem um site bonito com **cardápio online, pedidos e reserva de mesa**. Pensada para ser reaproveitada: trocou os dados do cliente, subiu, entregou.

> Exemplo de marca usado no projeto: **Sabor 84** (restaurante familiar que abre à noite e nos fins de semana).

![Landing page do Sabor 84 — banner principal](docs/screenshot-hero.png)

---

## ✨ O que tem aqui

**Front-end (landing page)**
- Cabeçalho, banner, sobre, **cardápio com filtro por categoria**, depoimentos, **reserva de mesa**, localização com mapa e rodapé
- Botão **Peça Agora** com modal de pedido (carrinho, total automático, observações)
- Toasts de feedback, validação, menu mobile, acessível (foco, leitores de tela, `prefers-reduced-motion`)
- Cardápio carregado automaticamente da API — se a API estiver fora do ar, mostra um cardápio de demonstração com aviso
- **Todos os dados do cliente em um único arquivo:** [`frontend/js/config.js`](frontend/js/config.js)

**Back-end (API REST)**
- Java 17 + Spring Boot 3 + Spring Data JPA + PostgreSQL
- Pedido com **cálculo automático do total** e **baixa de estoque** (transacional e com trava, sem vender o que não tem)
- Reservas com validação (data no futuro, 1 a 20 pessoas)
- Login com **JWT** (senha com BCrypt) e rotas internas protegidas
- Relatório de **faturamento do dia**
- Erros padronizados em JSON, CORS configurável, Docker, testes de integração

---

## 🗂️ Estrutura

```
Restaurante-landing-page/
├── frontend/
│   ├── index.html
│   ├── css/styles.css
│   └── js/
│       ├── config.js        ← ✏️ personalização por cliente
│       └── app.js
├── backend/
│   ├── pom.xml
│   ├── Dockerfile
│   ├── docker-compose.yml
│   ├── .env.example
│   └── src/main/java/com/restaurante/
│       ├── controller/      "porta de entrada" da API (recebe as requisições HTTP)
│       ├── service/         "cérebro" (regras de negócio)
│       ├── repository/      "mão que mexe no banco"
│       ├── model/           "caixas de dados" (entidades/tabelas)
│       ├── dto/             "pacotinhos" de entrada e saída da API
│       ├── security/        JWT e proteção de rotas
│       └── config/          tratamento de erros e dados iniciais
└── README.md
```

---

## 🚀 Rodando local (3 minutos)

### 1) Back-end — o jeito mais rápido (sem instalar PostgreSQL)

Precisa de **Java 17+** e **Maven**.

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

O perfil `dev` usa um banco H2 em memória e já cria o cardápio de exemplo e o usuário admin. A API sobe em `http://localhost:8080`.

### 2) Front-end

```bash
cd frontend
python3 -m http.server 5500
```

Abra `http://localhost:5500`. 🎉

### Outras formas de rodar o back-end

<details>
<summary><strong>Com PostgreSQL instalado</strong></summary>

1. Crie o banco: `createdb restaurante`
2. (Opcional) ajuste as variáveis `DB_URL`, `DB_USER`, `DB_PASS`. Padrão: `jdbc:postgresql://localhost:5432/restaurante`, `postgres/postgres`
3. `cd backend && mvn spring-boot:run`
</details>

<details>
<summary><strong>Com Docker (API + PostgreSQL juntos)</strong></summary>

```bash
cd backend
cp .env.example .env     # ajuste JWT_SECRET e ADMIN_PASSWORD
docker compose up --build
```
</details>

### Testes

```bash
cd backend && mvn test
```

Cobrem: cardápio, cálculo de total, baixa de estoque, estoque insuficiente (nada é salvo), validações, reserva, login e proteção das rotas internas.

---

## 🎯 Entregando para um cliente novo

| O que mudar | Onde |
|---|---|
| Nome, slogan, endereço, telefone/WhatsApp, horários, Instagram, mapa, depoimentos, URL da API | `frontend/js/config.js` |
| Cores e fontes | variáveis no topo de `frontend/css/styles.css` (`:root`) |
| Cardápio inicial | lista em `backend/.../config/DataSeeder.java` (só roda com o banco vazio) |
| Senha do admin / chave JWT / origem do front | variáveis de ambiente (veja abaixo) |

**Depoimentos:** os do projeto são **exemplos** e aparecem com a etiqueta "exemplo". Troque por depoimentos reais (com autorização do cliente) e remova `exemplo: true`.

### Mudando o cardápio depois (sem mexer no código)

Enquanto não existe um CRUD administrativo, basta inserir no banco. Itens novos aparecem sozinhos no site, porque o front consome `/cardapio`:

```sql
INSERT INTO produto (nome, descricao, preco, estoque, ativo, categoria_id)
VALUES ('Pizza de Frango', 'Frango, milho e muçarela.', 44.90, 30, true, 1);
-- Para tirar um item do ar sem apagar: UPDATE produto SET ativo = false WHERE id = 7;
```

---

## 🔌 Endpoints

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| GET | `/cardapio` | público | Todos os itens ativos |
| GET | `/cardapio/{categoria}` | público | Itens de uma categoria (`pizzas`, `massas`, `bebidas`, `sobremesas`); `404` se não existir |
| POST | `/pedido` | público | Cria pedido: valida, soma o total e dá baixa no estoque |
| GET | `/pedido/{id}` | público | Consulta pedido (sem telefone, por privacidade) |
| POST | `/reserva` | público | Cria reserva |
| GET | `/reserva/dia/{data}` | 🔒 admin | Reservas de um dia (`YYYY-MM-DD`) |
| POST | `/auth/login` | público | Devolve o token JWT |
| GET | `/relatorios/faturamento-dia?data=YYYY-MM-DD` | 🔒 admin | Nº de pedidos e faturamento do dia (cancelados não contam) |

### Exemplos

```bash
# Cardápio
curl http://localhost:8080/cardapio

# Pedido  (telefone e observacao são opcionais)
curl -X POST http://localhost:8080/pedido \
  -H "Content-Type: application/json" \
  -d '{"nomeCliente":"Ana","itens":[{"produtoId":1,"quantidade":2}]}'

# Reserva
curl -X POST http://localhost:8080/reserva \
  -H "Content-Type: application/json" \
  -d '{"nomeCliente":"João","telefone":"11999999999","dataHora":"2026-12-05T20:30:00","quantidadePessoas":4}'

# Login → usa o token nas rotas internas
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","senha":"123456"}' | python3 -c "import sys,json;print(json.load(sys.stdin)['token'])")

curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/relatorios/faturamento-dia?data=2026-12-05"
```

### Erros

Todos seguem o mesmo formato:

```json
{ "status": 422, "mensagem": "Estoque insuficiente para Margherita (disponível: 1)", "erros": {}, "timestamp": "..." }
```

| Código | Quando |
|---|---|
| 400 | Dados inválidos (`erros` mostra o campo) ou JSON/data mal formados |
| 401 | Sem token, token expirado/inválido, ou login errado |
| 404 | Categoria, produto ou pedido inexistente |
| 422 | Regra de negócio: estoque insuficiente |

---

## ⚙️ Variáveis de ambiente

| Variável | Para quê | Padrão (só para desenvolvimento) |
|---|---|---|
| `DB_URL` | JDBC do PostgreSQL (precisa começar com `jdbc:postgresql://`) | `jdbc:postgresql://localhost:5432/restaurante` |
| `DB_USER` / `DB_PASS` | Usuário e senha do banco | `postgres` / `postgres` |
| `JWT_SECRET` | Chave que assina os tokens (**mín. 32 caracteres**) | chave de exemplo |
| `ADMIN_USER` / `ADMIN_PASSWORD` | Admin criado na primeira subida | `admin` / `123456` |
| `CORS_ORIGINS` | Endereços do front, separados por vírgula | `http://localhost:5500,http://127.0.0.1:5500` |
| `PORT` | Porta da API | `8080` |

---

## ☁️ Deploy

**Front-end** (GitHub Pages, Netlify ou Vercel): publique a pasta `frontend`. Antes, ajuste `apiUrl` em `frontend/js/config.js` para a URL da API.

**Back-end** (Render, Railway…):
- Build: `mvn clean package -DskipTests`
- Start: `java -jar target/backend-0.0.1-SNAPSHOT.jar`
- Variáveis: `DB_URL`, `DB_USER`, `DB_PASS`, `JWT_SECRET`, `ADMIN_PASSWORD`, `CORS_ORIGINS` (a URL do seu front)

**Banco na nuvem:** crie um PostgreSQL no Railway, Supabase ou Neon e copie host, porta, banco, usuário e senha para as variáveis acima. Se o provedor entregar uma URL `postgres://...`, converta para o formato `jdbc:postgresql://host:porta/banco`.

---

## ✅ Checklist antes de entregar ao cliente

- [ ] Trocou `ADMIN_PASSWORD` (a padrão `123456` é só de desenvolvimento)
- [ ] Gerou um `JWT_SECRET` novo e grande (`openssl rand -base64 48`)
- [ ] Ajustou `CORS_ORIGINS` para o domínio real do site
- [ ] Atualizou `config.js` (dados, contato, mapa, `apiUrl`)
- [ ] Trocou os depoimentos de exemplo por reais (ou removeu a seção)
- [ ] Cadastrou o cardápio e o estoque reais do cliente
- [ ] Testou um pedido e uma reserva de ponta a ponta no ambiente publicado

---

## 🛣️ Próximos passos (quando o cliente pedir)

- CRUD administrativo de produtos e categorias (hoje é via banco)
- Endpoint para atualizar o **status do pedido** (em preparo, saiu para entrega…)
- Painel admin simples para ver pedidos e reservas do dia
- Aviso de novo pedido por WhatsApp/e-mail
- Pagamento online (Pix)

---

## 🧰 Tecnologias

HTML5 · CSS3 (Flex/Grid) · JavaScript ES6+ · Java 17 · Spring Boot 3 · Spring Security + JWT · Spring Data JPA · PostgreSQL · Docker
