/*
 * ✏️  ARQUIVO DE PERSONALIZAÇÃO — é aqui que você muda tudo para um novo cliente.
 * O restante do site (index.html, styles.css, app.js) não precisa ser tocado.
 * O cardápio vem da API (banco de dados), então não fica aqui.
 */
window.SITE_CONFIG = {
  // URL da API (backend). Local: http://localhost:8080 — Produção: a URL do Render/Railway
  apiUrl: "http://localhost:8080",

  nome: "Sabor 84",
  tipo: "Restaurante & Pizzaria",
  slogan: "Sabor de família, do forno até a sua mesa.",
  descricao:
    "Receitas caseiras, ingredientes frescos e aquele ambiente acolhedor para jantar em família ou com os amigos. Abrimos à noite e nos fins de semana.",

  // Contato e localização (troque pelos dados reais do cliente)
  endereco: "Rua Exemplo, 84 - Centro, Sua Cidade",
  telefone: "(11) 99999-9999",
  whatsapp: "5511999999999", // só números, com DDI+DDD
  instagram: "", // ex.: "https://instagram.com/saborrestaurante" (deixe vazio para esconder)
  horarios: ["Seg a Sex: 18h às 23h", "Sáb e Dom: 17h à meia-noite"],

  // Opcional: cole aqui o link de "Incorporar mapa" do Google Maps.
  // Se ficar vazio, o mapa é gerado a partir do endereço acima.
  mapaEmbed: "",

  // Depoimentos. Os 3 abaixo são EXEMPLOS (aparecem com a etiqueta "exemplo").
  // Troque por depoimentos reais (com autorização do cliente) e remova a linha "exemplo: true".
  depoimentos: [
    { nome: "Nome do cliente", texto: "Escreva aqui o depoimento de um cliente real.", exemplo: true },
    { nome: "Nome do cliente", texto: "Outro depoimento real, de preferência curto e específico.", exemplo: true },
    { nome: "Nome do cliente", texto: "Mais um depoimento real do seu cliente.", exemplo: true },
  ],
};
