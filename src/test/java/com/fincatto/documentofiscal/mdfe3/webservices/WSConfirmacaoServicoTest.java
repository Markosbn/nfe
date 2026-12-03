package com.fincatto.documentofiscal.mdfe3.webservices;

import com.fincatto.documentofiscal.mdfe3.MDFeConfigFake;
import com.fincatto.documentofiscal.mdfe3.classes.nota.evento.MDFeEvento;
import com.fincatto.documentofiscal.utils.DFAssinaturaDigital;
import com.fincatto.documentofiscal.validadores.DFXMLValidador;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** Evento 110117: confirmação do serviço de transporte pelo contratante (MOC 3.00b, 6.6). */
public class WSConfirmacaoServicoTest {

    static final String CHAVE = "42261299999999000191580010000000011000000010";
    static final String PROTOCOLO = "942260000000001";

    private final WSConfirmacaoServico ws = new WSConfirmacaoServico(new MDFeConfigFake(), null);

    @Test
    public void geraEventoComCodigoIdEDescricao() {
        final MDFeEvento evento = this.ws.gerarDados(CHAVE, PROTOCOLO, 2);
        Assertions.assertEquals("110117", evento.getInfoEvento().getCodigoEvento());
        Assertions.assertEquals("ID110117" + CHAVE + "02", evento.getInfoEvento().getId());
        Assertions.assertEquals("3.00", evento.getVersao());
        final String xml = evento.toString();
        Assertions.assertTrue(xml.contains("<evConfirmaServMDFe><descEvento>Confirmação Serviço Transporte</descEvento><nProt>" + PROTOCOLO + "</nProt></evConfirmaServMDFe>")
                || xml.contains("<evConfirmaServMDFe xmlns=\"http://www.portalfiscal.inf.br/mdfe\"><descEvento>Confirmação Serviço Transporte</descEvento><nProt>" + PROTOCOLO + "</nProt></evConfirmaServMDFe>"), xml);
    }

    @Test
    public void detalheValidaNoXsdDoEvento() throws Exception {
        final MDFeEvento evento = this.ws.gerarDados(CHAVE, PROTOCOLO, 1);
        final String detalhe = evento.getInfoEvento().getDetEvento().getEnviaEventoConfirmacaoServico().toString();
        Assertions.assertTrue(DFXMLValidador.validaEventoConfirmacaoServicoMDFe(detalhe));
    }

    @Test
    public void eventoAssinadoValidaNoXsd() throws Exception {
        final String xml = this.ws.gerarDados(CHAVE, PROTOCOLO, 1).toString();
        final String assinado = new DFAssinaturaDigital(new MDFeConfigFake()).assinarDocumento(xml);
        Assertions.assertTrue(DFXMLValidador.validaEventoMDFe(assinado));
    }

    @Test
    public void sequenciaForaDe1a99_recusada() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.ws.gerarDados(CHAVE, PROTOCOLO, 0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.ws.gerarDados(CHAVE, PROTOCOLO, 100));
    }
}
