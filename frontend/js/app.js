/* Landing page do restaurante — lógica do front-end.
 * Dados do cliente ficam em js/config.js. Aqui só tem comportamento. */
(() => {
  "use strict";

  const C = window.SITE_CONFIG || {};
  const API = (C.apiUrl || "").replace(/\/$/, "");
  const $ = (sel, raiz = document) => raiz.querySelector(sel);
  const $$ = (sel, raiz = document) => [...raiz.querySelectorAll(sel)];
  const brl = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });
  const EMOJI = { pizzas: "🍕", massas: "🍝", bebidas: "🥤", sobremesas: "🍮" };

  // Cardápio de demonstração: só aparece se a API estiver fora do ar (ex.: site publicado sem backend).
  const CARDAPIO_DEMO = [
    ["Margherita", "Molho de tomate, muçarela, manjericão fresco e azeite.", 39.9, "Pizzas", "pizzas"],
    ["Calabresa", "Calabresa fatiada, cebola e azeitonas.", 42.9, "Pizzas", "pizzas"],
    ["Quatro Queijos", "Muçarela, provolone, parmesão e gorgonzola.", 46.9, "Pizzas", "pizzas"],
    ["Lasanha da Casa", "Camadas de massa, presunto, queijo e molho branco.", 38.9, "Massas", "massas"],
    ["Suco Natural 1L", "Laranja, limão ou maracujá.", 14.0, "Bebidas", "bebidas"],
    ["Pudim de Leite", "Receita tradicional com calda de caramelo.", 14.0, "Sobremesas", "sobremesas"],
  ].map(([nome, descricao, preco, categoria, categoriaSlug], i) =>
    ({ id: i + 1, nome, descricao, preco, categoria, categoriaSlug, disponivel: true }));

  const state = { produtos: [], filtro: "todos", carrinho: new Map() }; // carrinho: produtoId -> quantidade

  /* ---------- utilidades ---------- */
  // Cria elementos com textContent (nunca innerHTML) para não abrir brecha de XSS com dados vindos da API.
  function el(tag, props = {}, ...filhos) {
    const e = document.createElement(tag);
    Object.entries(props).forEach(([k, v]) => {
      if (k === "class") e.className = v;
      else if (k === "text") e.textContent = v;
      else if (k.startsWith("on")) e.addEventListener(k.slice(2), v);
      else e.setAttribute(k, v);
    });
    filhos.flat().forEach((f) => f != null && e.append(f));
    return e;
  }

  function toast(texto, tipo = "") {
    const t = el("div", { class: `toast ${tipo ? "toast--" + tipo : ""}`, text: texto });
    $("#toasts").append(t);
    setTimeout(() => t.remove(), 4500);
  }

  async function api(caminho, opcoes = {}) {
    let res;
    try {
      res = await fetch(API + caminho, { headers: { "Content-Type": "application/json" }, ...opcoes });
    } catch {
      throw new Error("Não foi possível falar com o servidor. Tente novamente em instantes.");
    }
    let dados = null;
    try { dados = await res.json(); } catch { /* resposta sem corpo */ }
    if (!res.ok) {
      const detalhes = dados && dados.erros ? Object.values(dados.erros).join(" · ") : "";
      throw new Error([(dados && dados.mensagem) || "Erro inesperado", detalhes].filter(Boolean).join(": "));
    }
    return dados;
  }

  function mascaraTelefone(input) {
    input.addEventListener("input", () => {
      const d = input.value.replace(/\D/g, "").slice(0, 11);
      input.value = d.length > 10 ? d.replace(/(\d{2})(\d{5})(\d{4})/, "($1) $2-$3")
        : d.length > 6 ? d.replace(/(\d{2})(\d{4})(\d{0,4})/, "($1) $2-$3")
        : d.length > 2 ? d.replace(/(\d{2})(\d{0,5})/, "($1) $2") : d;
    });
  }

  /* ---------- config do cliente ---------- */
  function aplicarConfig() {
    document.title = `${C.nome || "Restaurante"} | ${C.tipo || ""}`.replace(/ \| $/, "");
    $$("[data-cfg]").forEach((n) => { if (C[n.dataset.cfg]) n.textContent = C[n.dataset.cfg]; });
    const horarios = (C.horarios || []).join(" · ");
    $("#hero-horario").textContent = horarios;
    $("#local-horarios").textContent = (C.horarios || []).join(" | ");
    const tel = $("#local-tel");
    tel.textContent = C.telefone || "";
    tel.href = "tel:+" + String(C.whatsapp || "").replace(/\D/g, "");
    $("#local-whats").href = "https://wa.me/" + String(C.whatsapp || "").replace(/\D/g, "");
    $("#mapa").src = C.mapaEmbed ||
      `https://www.google.com/maps?q=${encodeURIComponent(C.endereco || "")}&output=embed`;
    if (C.instagram) { const i = $("#rodape-insta"); i.href = C.instagram; i.hidden = false; }
    $("#ano").textContent = new Date().getFullYear();

    const grid = $("#depoimentos-grid");
    (C.depoimentos || []).forEach((d) => {
      grid.append(el("article", { class: "depo" },
        el("p", { text: `“${d.texto}”` }),
        el("footer", {}, el("span", { text: d.nome }),
          d.exemplo ? el("span", { class: "etiqueta", text: "exemplo" }) : null)));
    });
    if (!grid.children.length) $("#depoimentos").hidden = true;
  }

  /* ---------- cardápio ---------- */
  async function carregarCardapio() {
    try {
      state.produtos = await api("/cardapio");
    } catch {
      state.produtos = CARDAPIO_DEMO;
      const aviso = $("#menu-aviso");
      aviso.textContent = "Cardápio de demonstração: o servidor está indisponível no momento, então pedidos não podem ser enviados.";
      aviso.hidden = false;
    }
    renderFiltros();
    renderMenu();
    renderSelectAdicionar();
  }

  function renderFiltros() {
    const box = $("#filtros");
    box.replaceChildren();
    const cats = [["todos", "Todos"], ...new Map(state.produtos.map((p) => [p.categoriaSlug, p.categoria]))];
    cats.forEach(([slug, nome]) => {
      box.append(el("button", {
        class: "chip", type: "button", "aria-pressed": String(state.filtro === slug), text: nome,
        onclick: () => { state.filtro = slug; renderFiltros(); renderMenu(); },
      }));
    });
  }

  function renderMenu() {
    const grid = $("#menu-grid");
    grid.replaceChildren();
    const lista = state.produtos.filter((p) => state.filtro === "todos" || p.categoriaSlug === state.filtro);
    if (!lista.length) { grid.append(el("p", { class: "carregando", text: "Nenhum item disponível nesta categoria." })); return; }
    lista.forEach((p) => {
      const btn = el("button", {
        class: "btn btn--primario", type: "button", text: p.disponivel ? "Peça Agora" : "Indisponível",
        onclick: () => { adicionar(p.id); abrirModal(); },
      });
      if (!p.disponivel) btn.disabled = true;
      grid.append(el("article", { class: "prato" },
        el("div", { class: "prato__img", "aria-hidden": "true", text: EMOJI[p.categoriaSlug] || "🍽️" }),
        el("div", { class: "prato__corpo" },
          el("span", { class: "prato__cat", text: p.categoria }),
          el("h3", { text: p.nome }),
          el("p", { text: p.descricao || "" }),
          el("div", { class: "prato__rodape" }, el("span", { class: "preco", text: brl.format(p.preco) }), btn))));
    });
  }

  /* ---------- carrinho / pedido ---------- */
  const produtoPorId = (id) => state.produtos.find((p) => p.id === id);

  function adicionar(id) {
    state.carrinho.set(id, Math.min((state.carrinho.get(id) || 0) + 1, 50));
    renderCarrinho();
  }

  function alterarQtd(id, delta) {
    const nova = (state.carrinho.get(id) || 0) + delta;
    if (nova <= 0) state.carrinho.delete(id); else state.carrinho.set(id, Math.min(nova, 50));
    renderCarrinho();
  }

  function totalCarrinho() {
    let total = 0;
    state.carrinho.forEach((q, id) => { const p = produtoPorId(id); if (p) total += p.preco * q; });
    return total;
  }

  function renderCarrinho() {
    const ul = $("#carrinho");
    ul.replaceChildren();
    state.carrinho.forEach((qtd, id) => {
      const p = produtoPorId(id);
      if (!p) return;
      ul.append(el("li", {},
        el("span", { class: "carrinho__nome" }, p.nome, el("small", { text: brl.format(p.preco) })),
        el("span", { class: "qtd" },
          el("button", { type: "button", "aria-label": `Diminuir ${p.nome}`, text: "−", onclick: () => alterarQtd(id, -1) }),
          el("span", { text: String(qtd) }),
          el("button", { type: "button", "aria-label": `Aumentar ${p.nome}`, text: "+", onclick: () => alterarQtd(id, 1) })),
        el("strong", { text: brl.format(p.preco * qtd) })));
    });
    $("#carrinho-vazio").hidden = state.carrinho.size > 0;
    $("#carrinho-total").textContent = brl.format(totalCarrinho());
    const itens = [...state.carrinho.values()].reduce((a, b) => a + b, 0);
    const cont = $("#contador");
    cont.textContent = itens;
    cont.hidden = itens === 0;
  }

  function renderSelectAdicionar() {
    const sel = $("#pedido-add");
    sel.replaceChildren(el("option", { value: "", text: "Escolha um item…" }));
    state.produtos.filter((p) => p.disponivel).forEach((p) =>
      sel.append(el("option", { value: String(p.id), text: `${p.nome} — ${brl.format(p.preco)}` })));
  }

  const modal = $("#pedido-modal");
  function abrirModal() {
    $("#pedido-form").hidden = false;
    $("#pedido-ok").hidden = true;
    $("#pedido-msg").textContent = "";
    renderCarrinho();
    if (!modal.open) modal.showModal();
  }

  async function enviarPedido(ev) {
    ev.preventDefault();
    const f = ev.target;
    const msg = $("#pedido-msg");
    msg.className = "form__msg erro";
    const nome = f.nomeCliente.value.trim();
    if (!state.carrinho.size) { msg.textContent = "Adicione pelo menos um item ao pedido."; return; }
    if (!nome) { msg.textContent = "Informe seu nome."; f.nomeCliente.focus(); return; }

    const payload = {
      nomeCliente: nome,
      itens: [...state.carrinho].map(([produtoId, quantidade]) => ({ produtoId, quantidade })),
    };
    if (f.telefone.value.trim()) payload.telefone = f.telefone.value.trim();
    if (f.observacao.value.trim()) payload.observacao = f.observacao.value.trim();

    const btn = $("#pedido-enviar");
    btn.disabled = true; btn.textContent = "Enviando…"; msg.textContent = "";
    try {
      const pedido = await api("/pedido", { method: "POST", body: JSON.stringify(payload) });
      $("#pedido-ok-id").textContent = "#" + pedido.id;
      $("#pedido-ok-total").textContent = brl.format(pedido.total);
      $("#pedido-form").hidden = true;
      $("#pedido-ok").hidden = false;
      state.carrinho.clear();
      f.reset();
      renderCarrinho();
      toast("Pedido enviado com sucesso!", "ok");
      carregarCardapio(); // atualiza disponibilidade (estoque mudou)
    } catch (e) {
      msg.textContent = e.message;
      toast(e.message, "erro");
    } finally {
      btn.disabled = false; btn.textContent = "Enviar pedido";
    }
  }

  /* ---------- reserva ---------- */
  function prepararReserva() {
    const campo = $("#reserva-data");
    const agora = new Date(Date.now() - new Date().getTimezoneOffset() * 60000);
    campo.min = agora.toISOString().slice(0, 16);

    $("#reserva-form").addEventListener("submit", async (ev) => {
      ev.preventDefault();
      const f = ev.target;
      const msg = $("#reserva-msg");
      msg.className = "form__msg erro";
      if (!f.nomeCliente.value.trim() || !f.telefone.value.trim() || !f.dataHora.value) {
        msg.textContent = "Preencha nome, telefone e data/hora."; return;
      }
      const btn = f.querySelector("button[type=submit]");
      btn.disabled = true; msg.textContent = "";
      try {
        const dataHora = f.dataHora.value.length === 16 ? f.dataHora.value + ":00" : f.dataHora.value;
        const r = await api("/reserva", {
          method: "POST",
          body: JSON.stringify({
            nomeCliente: f.nomeCliente.value.trim(),
            telefone: f.telefone.value.trim(),
            dataHora,
            quantidadePessoas: Number(f.quantidadePessoas.value),
          }),
        });
        msg.className = "form__msg ok";
        msg.textContent = `Reserva #${r.id} registrada! Entraremos em contato para confirmar.`;
        toast("Reserva registrada!", "ok");
        f.reset();
        f.quantidadePessoas.value = 2;
      } catch (e) {
        msg.textContent = e.message;
        toast(e.message, "erro");
      } finally {
        btn.disabled = false;
      }
    });
  }

  /* ---------- inicialização ---------- */
  function iniciar() {
    aplicarConfig();
    prepararReserva();
    $$("input[type=tel]").forEach(mascaraTelefone);

    $$("[data-abrir-pedido]").forEach((b) => b.addEventListener("click", abrirModal));
    $("#pedido-fechar").addEventListener("click", () => modal.close());
    $("#pedido-ok-fechar").addEventListener("click", () => modal.close());
    modal.addEventListener("click", (e) => { if (e.target === modal) modal.close(); }); // clique no fundo fecha
    $("#pedido-form").addEventListener("submit", enviarPedido);
    $("#pedido-add-btn").addEventListener("click", () => {
      const id = Number($("#pedido-add").value);
      if (id) { adicionar(id); $("#pedido-add").value = ""; }
    });

    const menuBtn = $("#menu-btn");
    const nav = $("#nav");
    menuBtn.addEventListener("click", () => {
      const aberto = nav.classList.toggle("aberto");
      menuBtn.setAttribute("aria-expanded", String(aberto));
    });
    nav.addEventListener("click", (e) => {
      if (e.target.tagName === "A") { nav.classList.remove("aberto"); menuBtn.setAttribute("aria-expanded", "false"); }
    });

    carregarCardapio();
  }

  document.addEventListener("DOMContentLoaded", iniciar);
})();
