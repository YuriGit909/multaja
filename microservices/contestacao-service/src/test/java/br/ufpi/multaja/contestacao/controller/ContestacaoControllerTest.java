package br.ufpi.multaja.contestacao.controller;

import br.ufpi.multaja.api.StatusContestacao;
import br.ufpi.multaja.contestacao.dto.ContestacaoDTO;
import br.ufpi.multaja.contestacao.dto.NovaContestacaoRequest;
import br.ufpi.multaja.contestacao.service.ContestacaoService;
import br.ufpi.multaja.util.Excecoes;
import br.ufpi.multaja.util.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ContestacaoControllerTest {

    @Mock
    private ContestacaoService servico;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders
                .standaloneSetup(new ContestacaoController(servico), new ProprietarioContestacaoController(servico))
                .setControllerAdvice(new GlobalExceptionHandler(), new ErrosContestacaoHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(
                        Jackson2ObjectMapperBuilder.json()
                                .featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                                .build()))
                .build();
    }

    @Test
    void contestarDevolve201ComLocation() throws Exception {
        when(servico.contestar(any(NovaContestacaoRequest.class), eq(2L))).thenReturn(
                new ContestacaoDTO(7L, 10L, 2L, "Viajando", StatusContestacao.AGUARDANDO_ANALISE,
                        LocalDateTime.of(2026, 12, 8, 16, 0), null, null));

        mvc.perform(post("/contestacoes").header("X-User-Id", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"notificacaoId\": 10, \"texto\": \"Viajando\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/contestacoes/7"))
                .andExpect(jsonPath("$.status").value("AGUARDANDO_ANALISE"));
    }

    @Test
    void semTextoDa400() throws Exception {
        mvc.perform(post("/contestacoes").header("X-User-Id", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"notificacaoId\": 10, \"texto\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        verifyNoInteractions(servico);
    }

    @Test
    void semHeaderDoGatewayDa400() throws Exception {
        mvc.perform(post("/contestacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"notificacaoId\": 10, \"texto\": \"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(containsString("Gateway")));
    }

    @Test
    void regraDeNegocioDa409() throws Exception {
        when(servico.contestar(any(NovaContestacaoRequest.class), eq(2L)))
                .thenThrow(new Excecoes.RegraNegocio("Esta notificação já foi contestada"));

        mvc.perform(post("/contestacoes").header("X-User-Id", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"notificacaoId\": 10, \"texto\": \"De novo\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("Esta notificação já foi contestada"));
    }
}