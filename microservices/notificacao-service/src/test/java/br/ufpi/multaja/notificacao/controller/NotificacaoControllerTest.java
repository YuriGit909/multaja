package br.ufpi.multaja.notificacao.controller;

import br.ufpi.multaja.api.NotificacaoDTO;
import br.ufpi.multaja.api.StatusNotificacao;
import br.ufpi.multaja.api.TipoInfracao;
import br.ufpi.multaja.notificacao.dto.FiltroNotificacoes;
import br.ufpi.multaja.notificacao.service.NotificacaoService;
import br.ufpi.multaja.util.Excecoes;
import br.ufpi.multaja.util.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class NotificacaoControllerTest {

    @Mock
    private NotificacaoService servico;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        ObjectMapper mapper = Jackson2ObjectMapperBuilder.json()
        .featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
        .build();

        mvc = MockMvcBuilders
                .standaloneSetup(
                        new NotificacaoController(servico),
                        new ProprietarioNotificacaoController(servico),
                        new NotificacaoInternaController(servico))
                .setControllerAdvice(new GlobalExceptionHandler(), new ErrosExtrasHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(mapper))
                .build();
    }

    @Test
    void registrarResponde201ComLocation() throws Exception {
        when(servico.registrar(any(), eq(1L))).thenReturn(dto(42L, StatusNotificacao.PENDENTE));

        mvc.perform(post("/notificacoes").header("X-User-Id", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"unidadeId": 1, "tipo": "BARULHO",
                                 "descricao": "Som alto", "dataOcorrencia": "2026-12-05"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/notificacoes/42"))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.tipo").value("BARULHO"))
                .andExpect(jsonPath("$.prazoContestacao").value("2026-12-11"));
    }

    @Test
    void corpoInvalidoVoltaNoFormatoDoGrupo() throws Exception {
        mvc.perform(post("/notificacoes").header("X-User-Id", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\": \"BARULHO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").exists());

        verifyNoInteractions(servico);
    }

    @Test
    void listarRepassaOsFiltros() throws Exception {
        when(servico.listar(any())).thenReturn(List.of(dto(1L, StatusNotificacao.CONTESTADA)));

        mvc.perform(get("/notificacoes").param("status", "CONTESTADA").param("emitidaDe", "2026-12-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("CONTESTADA"));

        verify(servico).listar(new FiltroNotificacoes(StatusNotificacao.CONTESTADA, null, null, null,
                LocalDate.of(2026, 12, 1), null));
    }

    @Test
    void statusDesconhecidoNoFiltroDa400() throws Exception {
        mvc.perform(get("/notificacoes").param("status", "XYZ"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(containsString("status")));

        verifyNoInteractions(servico);
    }

    @Test
    void minhasUsaOIdDoHeader() throws Exception {
        when(servico.listarDoProprietario(2L, null)).thenReturn(List.of());

        mvc.perform(get("/proprietario/notificacoes").header("X-User-Id", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void semOHeaderDoGatewayDa400() throws Exception {
        mvc.perform(get("/proprietario/notificacoes"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(containsString("X-User-Id")));

        verifyNoInteractions(servico);
    }

    @Test
    void notificacaoDeOutroProprietarioDa403() throws Exception {
        when(servico.detalharDoProprietario(42L, 3L))
                .thenThrow(new Excecoes.AcessoNegado("Esta notificação é de uma unidade que não é sua"));

        mvc.perform(get("/proprietario/notificacoes/42").header("X-User-Id", "3"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void transicaoInvalidaDa409() throws Exception {
        when(servico.alterarStatus(eq(42L), any()))
                .thenThrow(new Excecoes.RegraNegocio("Não é possível mudar o status de ENCERRADA para CONTESTADA"));

        mvc.perform(put("/internal/notificacoes/42/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"novoStatus\": \"CONTESTADA\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    private static NotificacaoDTO dto(Long id, StatusNotificacao status) {
        return new NotificacaoDTO(id, 1L, "Bloco A - 101", 2L, TipoInfracao.BARULHO, "Som alto",
                LocalDate.of(2026, 12, 5), LocalDateTime.of(2026, 12, 6, 10, 0),
                LocalDate.of(2026, 12, 11), status, status == StatusNotificacao.PENDENTE);
    }
}
