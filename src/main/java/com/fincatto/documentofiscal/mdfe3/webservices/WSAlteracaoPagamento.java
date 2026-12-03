package com.fincatto.documentofiscal.mdfe3.webservices;

import com.fincatto.documentofiscal.DFLog;
import com.fincatto.documentofiscal.mdfe3.MDFeConfig;
import com.fincatto.documentofiscal.mdfe3.classes.nota.MDFInfoModalRodoviarioInfPag;
import com.fincatto.documentofiscal.mdfe3.classes.nota.evento.MDFeDetalhamentoEvento;
import com.fincatto.documentofiscal.mdfe3.classes.nota.evento.MDFeEnviaEventoAlteracaoPagamento;
import com.fincatto.documentofiscal.mdfe3.classes.nota.evento.MDFeEvento;
import com.fincatto.documentofiscal.mdfe3.classes.nota.evento.MDFeRetorno;
import com.fincatto.documentofiscal.utils.DFAssinaturaDigital;
import com.fincatto.documentofiscal.utils.DFHttpClient;

import java.math.BigDecimal;
import java.util.List;

/**
 * Evento 110118: alteração do pagamento do serviço de transporte pelo emitente (MOC 3.00b, 6.7).
 */
class WSAlteracaoPagamento implements DFLog {

    static final String CODIGO_EVENTO = "110118";
    private static final BigDecimal VERSAO_LEIAUTE = new BigDecimal("3.00");
    private final MDFeConfig config;
    private final DFHttpClient httpClient;

    WSAlteracaoPagamento(final MDFeConfig config, final DFHttpClient httpClient) {
        this.config = config;
        this.httpClient = httpClient;
    }

    MDFeRetorno alteraAssinado(final String chaveAcesso, final String eventoAssinadoXml) throws Exception {
        final String xmlResultado = WSTransporteEvento.enviarEvento(this.httpClient, this.config, eventoAssinadoXml, chaveAcesso, WSAlteracaoPagamento.VERSAO_LEIAUTE);
        return this.config.getPersister().read(MDFeRetorno.class, xmlResultado);
    }

    MDFeRetorno altera(final String chaveAcesso, final String nProt, final List<MDFInfoModalRodoviarioInfPag> pagamentos, final int sequencia) throws Exception {
        final String xml = this.gerarDados(chaveAcesso, nProt, pagamentos, sequencia).toString();
        final String xmlAssinado = new DFAssinaturaDigital(this.config).assinarDocumento(xml);
        return this.alteraAssinado(chaveAcesso, xmlAssinado);
    }

    MDFeEvento gerarDados(final String chaveAcesso, final String nProt, final List<MDFInfoModalRodoviarioInfPag> pagamentos, final int sequencia) {
        final MDFeEnviaEventoAlteracaoPagamento alteracao = new MDFeEnviaEventoAlteracaoPagamento();
        alteracao.setProtocoloAutorizacao(nProt);
        alteracao.setInfPag(pagamentos);

        final MDFeDetalhamentoEvento detalhe = new MDFeDetalhamentoEvento();
        detalhe.setEnviaEventoAlteracaoPagamento(alteracao);
        detalhe.setVersaoEvento(WSAlteracaoPagamento.VERSAO_LEIAUTE);
        return WSEventoMontagem.montar(this.config, chaveAcesso, WSAlteracaoPagamento.CODIGO_EVENTO, sequencia, detalhe, WSAlteracaoPagamento.VERSAO_LEIAUTE);
    }
}
