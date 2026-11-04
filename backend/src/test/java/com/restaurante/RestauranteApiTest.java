package com.restaurante;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurante.model.Produto;
import com.restaurante.repository.ProdutoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class RestauranteApiTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired ProdutoRepository produtos;

    @Test
    void cardapioTemItensECategoriaInvalidaDa404() throws Exception {
        mvc.perform(get("/cardapio")).andExpect(status().isOk()).andExpect(jsonPath("$[0].nome").exists());
        mvc.perform(get("/cardapio/pizzas")).andExpect(status().isOk());
        mvc.perform(get("/cardapio/inexistente")).andExpect(status().isNotFound());
    }

    @Test
    void pedidoCalculaTotalEBaixaEstoque() throws Exception {
        Produto p = produtos.findAll().get(0);
        int antes = p.getEstoque();
        String body = "{\"nomeCliente\":\"Ana\",\"itens\":[{\"produtoId\":" + p.getId() + ",\"quantidade\":2}]}";

        mvc.perform(post("/pedido").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(p.getPreco().multiply(java.math.BigDecimal.valueOf(2)).doubleValue()));

        assertEquals(antes - 2, produtos.findById(p.getId()).orElseThrow().getEstoque());
    }

    @Test
    void estoqueInsuficienteDa422ENaoMexeNoEstoque() throws Exception {
        Produto p = produtos.findAll().get(1);
        int antes = p.getEstoque();
        String body = "{\"nomeCliente\":\"Ana\",\"itens\":[{\"produtoId\":" + p.getId() + ",\"quantidade\":50},"
                + "{\"produtoId\":" + p.getId() + ",\"quantidade\":50}]}";

        mvc.perform(post("/pedido").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnprocessableEntity());

        assertEquals(antes, produtos.findById(p.getId()).orElseThrow().getEstoque());
    }

    @Test
    void pedidoSemItensDa400() throws Exception {
        mvc.perform(post("/pedido").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomeCliente\":\"Ana\",\"itens\":[]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reservaValidaEPassadoRecusado() throws Exception {
        String ok = "{\"nomeCliente\":\"João\",\"telefone\":\"11999999999\",\"dataHora\":\""
                + LocalDateTime.now().plusDays(2).withNano(0) + "\",\"quantidadePessoas\":4}";
        String passado = ok.replace(LocalDateTime.now().plusDays(2).withNano(0).toString().substring(0, 10),
                LocalDate.now().minusDays(3).toString());

        mvc.perform(post("/reserva").contentType(MediaType.APPLICATION_JSON).content(ok)).andExpect(status().isCreated());
        mvc.perform(post("/reserva").contentType(MediaType.APPLICATION_JSON).content(passado)).andExpect(status().isBadRequest());
    }

    @Test
    void rotasInternasExigemTokenDeAdmin() throws Exception {
        String hoje = LocalDate.now().toString();
        mvc.perform(get("/relatorios/faturamento-dia?data=" + hoje)).andExpect(status().isUnauthorized());
        mvc.perform(get("/reserva/dia/" + hoje)).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"senha\":\"errada\"}")).andExpect(status().isUnauthorized());

        String resposta = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"senha\":\"123456\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode node = json.readTree(resposta);
        String token = node.get("token").asText();

        mvc.perform(get("/relatorios/faturamento-dia?data=" + hoje).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.faturamentoTotal").exists());
        mvc.perform(get("/reserva/dia/" + hoje).header("Authorization", "Bearer " + token)).andExpect(status().isOk());
    }
}
