package com.fincatto.documentofiscal.mdfe3.webservices;

import com.fincatto.documentofiscal.DFLog;
import com.fincatto.documentofiscal.mdfe3.MDFeConfig;
import com.fincatto.documentofiscal.mdfe3.classes.nota.evento.MDFeDetalhamentoEvento;
import com.fincatto.documentofiscal.mdfe3.classes.nota.evento.MDFeEnviaEventoConfirmacaoServico;
import com.fincatto.documentofiscal.mdfe3.classes.nota.evento.MDFeEvento;
import com.fincatto.documentofiscal.mdfe3.classes.nota.evento.MDFeRetorno;
import com.fincatto.documentofiscal.utils.DFAssinaturaDigital;
import com.fincatto.documentofiscal.utils.DFHttpClient;

import java.math.BigDecimal;

/**
 * Evento 110117: confirmação do serviço de transporte pelo contratante (MOC 3.00b, 6.6).
 */
class WSConfirmacaoServico implements DFLog {

    static final String CODIGO_EVENTO = "110117";
    private static final BigDecimal VERSAO_LEIAUTE = new BigDecimal("3.00");
    private final MDFeConfig config;
    private final DFHttpClient httpClient;

    WSConfirmacaoServico(final MDFeConfig config, final DFHttpClient httpClient) {
        this.config = config;
        this.httpClient = httpClient;
    }

    MDFeRetorno confirmaAssinado(final String chaveAcesso, final String eventoAssinadoXml) throws Exception {
        final String xmlResultado = WSTransporteEvento.enviarEvento(this.httpClient, this.config, eventoAssinadoXml, chaveAcesso, WSConfirmacaoServico.VERSAO_LEIAUTE);
        return this.config.getPersister().read(MDFeRetorno.class, xmlResultado);
    }

    MDFeRetorno confirma(final String chaveAcesso, final String nProt, final int sequencia) throws Exception {
        final String xml = this.gerarDados(chaveAcesso, nProt, sequencia).toString();
        final String xmlAssinado = new DFAssinaturaDigital(this.config).assinarDocumento(xml);
        return this.confirmaAssinado(chaveAcesso, xmlAssinado);
    }

    MDFeEvento gerarDados(final String chaveAcesso, final String nProt, final int sequencia) {
        final MDFeEnviaEventoConfirmacaoServico confirmacao = new MDFeEnviaEventoConfirmacaoServico();
        confirmacao.setProtocoloAutorizacao(nProt);

        final MDFeDetalhamentoEvento detalhe = new MDFeDetalhamentoEvento();
        detalhe.setEnviaEventoConfirmacaoServico(confirmacao);
        detalhe.setVersaoEvento(WSConfirmacaoServico.VERSAO_LEIAUTE);
        return WSEventoMontagem.montar(this.config, chaveAcesso, WSConfirmacaoServico.CODIGO_EVENTO, sequencia, detalhe, WSConfirmacaoServico.VERSAO_LEIAUTE);
    }
}
