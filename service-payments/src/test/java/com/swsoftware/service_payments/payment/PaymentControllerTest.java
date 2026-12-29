package com.swsoftware.service_payments.payment;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.util.ExceptionCollector;
import org.springframework.test.web.servlet.MockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.web.servlet.ResultActions;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@SpringBootTest
@AutoConfigureMockMvc
public class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PaymentRepository repository;

    @BeforeEach
    void cleanTable(){
        repository.deleteAll();
    }

    private ResultActions postPayment(long orderId, String amount) throws Exception {
        String body = """
                {"order_id": %d, "amount": "%s"}
                """.formatted(orderId, amount);
        return mockMvc.perform(post("/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));   
    }

    private ResultActions postJson(String json) throws Exception {
    return mockMvc.perform(post("/payments")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json));
    }

    @Test
    void aprovaPagamentoDentroDolimite() throws Exception {
        mockMvc.perform(post("/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                    {"order_id": 1, "amount": "150.00"}
                                 """))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.id").isNumber())
                        .andExpect(jsonPath("$.order_id").value(1))
                        .andExpect(jsonPath("$.amount").value("150.00"))
                        .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void aprovaPagamentoNoLimiteExato() throws Exception {
        postPayment(2, "1000.00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value("1000.00"))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void rejeitaPagamentoAcimaDoLimite() throws Exception {
        postPayment(3, "1000.01")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value("1000.01"))
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"150.0", "150", "abc", "-10.00", "0.00", "", "10000000000.00"})
    void rejeitaValorForaDoContrato(String amount) throws Exception {
        postPayment(10, amount)
                .andExpect(status().isUnprocessableEntity());
        assertEquals(0, repository.findAll().size());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{\"amount\": \"150.00\"}",
        "{\"order_id\": null, \"amount\": \"150.00\"}",
        "{\"order_id\": 0, \"amount\": \"150.00\"}",
        "{\"order_id\": -1, \"amount\": \"150.00\"}",
        "{\"order_id\": 1}",
        "{\"order_id\": 1, \"amount\": null}"
    })
    void rejeitaCamposAusentesOuInvalidos(String json) throws Exception {
        postJson(json).andExpect(status().isUnprocessableEntity());

        assertEquals(0, repository.findAll().size());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"order_id\": 1, \"amount\": \"150.00\"",
            "isto não é json",
            ""
    })
    void rejeitaCorpoQueNaoEJson(String corpo) throws Exception {
        postJson(corpo).andExpect(status().isBadRequest());

        assertEquals(0, repository.findAll().size());
    }
    @Test
    void aceitaValorNoMaximoSuportadoPeloBanco() throws Exception {
        postPayment(1, "9999999999.99")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status" ).value("REJECTED"));
    }

}
