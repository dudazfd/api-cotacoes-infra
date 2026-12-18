package com.dudazfd.cotacoes.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Sobe a aplicação inteira com banco H2 em memória (modo MySQL) e as
 * migrations do Flyway, incluindo os dados de exemplo.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CotacaoApiIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private static String cotacaoJson(String desconto) {
        return """
                {
                  "clienteId": 1,
                  "margemPercentual": 20,
                  "descontoPercentual": %s,
                  "validade": "%s",
                  "itens": [
                    { "produtoId": 1, "quantidade": 2 },
                    { "produtoId": 6, "quantidade": 3 }
                  ]
                }
                """.formatted(desconto, LocalDate.now().plusDays(30));
    }

    @Test
    void listaProdutosDoCatalogo() throws Exception {
        mvc.perform(get("/api/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(7));
    }

    @Test
    void filtraProdutosPorCategoria() throws Exception {
        mvc.perform(get("/api/produtos").param("categoria", "SERVIDOR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void produtoInexistenteRetorna404() throws Exception {
        mvc.perform(get("/api/produtos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"));
    }

    @Test
    void validaCamposDoProduto() throws Exception {
        mvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "sku": "", "nome": "X", "fabricante": "Y", "categoria": "REDE", "precoCusto": 0 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.sku").exists())
                .andExpect(jsonPath("$.campos.precoCusto").exists());
    }

    @Test
    void rejeitaClienteComCnpjInvalido() throws Exception {
        mvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "razaoSocial": "Teste", "cnpj": "11.222.333/0001-82", "email": "a@b.com" }
                                """))
                .andExpect(status().is(422));
    }

    @Test
    void criaCotacaoECalculaTotais() throws Exception {
        // Custo: 2 x 85.000 + 3 x 9.500 = 198.500 | venda com 20%: 238.200 | desconto 5%: 11.910
        mvc.perform(post("/api/cotacoes").contentType(MediaType.APPLICATION_JSON).content(cotacaoJson("5")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("RASCUNHO"))
                .andExpect(jsonPath("$.itens.length()").value(2))
                .andExpect(jsonPath("$.resumo.custoTotal").value(198500.00))
                .andExpect(jsonPath("$.resumo.subtotal").value(238200.00))
                .andExpect(jsonPath("$.resumo.valorDesconto").value(11910.00))
                .andExpect(jsonPath("$.resumo.total").value(226290.00))
                .andExpect(jsonPath("$.resumo.lucroBruto").value(27790.00));
    }

    @Test
    void bloqueiaCotacaoComPrejuizo() throws Exception {
        mvc.perform(post("/api/cotacoes").contentType(MediaType.APPLICATION_JSON).content(cotacaoJson("30")))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("abaixo do custo")));
    }

    @Test
    void controlaCicloDeVidaDoStatus() throws Exception {
        String location = mvc.perform(post("/api/cotacoes").contentType(MediaType.APPLICATION_JSON)
                        .content(cotacaoJson("0")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
        String url = location.substring(location.indexOf("/api/cotacoes")) + "/status";

        mvc.perform(patch(url).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"APROVADA\"}"))
                .andExpect(status().is(422));

        mvc.perform(patch(url).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"ENVIADA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENVIADA"));

        mvc.perform(patch(url).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"APROVADA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APROVADA"));
    }

    @Test
    void statusInvalidoRetorna400() throws Exception {
        mvc.perform(get("/api/cotacoes").param("status", "INEXISTENTE"))
                .andExpect(status().isBadRequest());
    }
}
