package br.ufpi.multaja.notificacao.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "multaja.notificacao.encerrar-vencidas.habilitado", havingValue = "true")
public class EncerrarVencidasJob {

    private static final Logger log = LoggerFactory.getLogger(EncerrarVencidasJob.class);

    private final NotificacaoService notificacaoService;

    public EncerrarVencidasJob(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @Scheduled(cron = "${multaja.notificacao.encerrar-vencidas.cron:0 5 0 * * *}", zone = "America/Sao_Paulo")
    public void executar() {
        int total = notificacaoService.encerrarVencidas();
        if (total > 0) {
            log.info("{} notificação(ões) passaram para ENCERRADA por prazo vencido", total);
        }
    }
}
