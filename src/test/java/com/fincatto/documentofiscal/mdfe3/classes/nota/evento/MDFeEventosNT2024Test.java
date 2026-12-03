package com.fincatto.documentofiscal.mdfe3.classes.nota.evento;

import com.fincatto.documentofiscal.DFUnidadeFederativa;
import com.fincatto.documentofiscal.utils.DFPersister;
import com.fincatto.documentofiscal.validadores.DFXMLValidador;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

/** Eventos existentes: raiz do retorno, descEvento do pagamento e encerramento por terceiro (NT 2024.001). */
public class MDFeEventosNT2024Test {

    private static final String CHAVE = "43261299999999000191580010000000011000000010";

    private static final String RET_EVENTO = "<retEventoMDFe versao=\"3.00\" xmlns=\"http://www.portalfiscal.inf.br/mdfe\">"
            + "<infEvento Id=\"ID891260000000001\"><tpAmb>2</tpAmb><verAplic>RS20261201</verAplic><cOrgao>43</cOrgao>"
            + "<cStat>135</cStat><xMotivo>Evento registrado e vinculado a MDF-e</xMotivo><chMDFe>" + CHAVE + "</chMDFe>"
            + "<tpEvento>110112</tpEvento><xEvento>Encerramento</xEvento><nSeqEvento>1</nSeqEvento>"
            + "<dhRegEvento>2026-12-03T10:00:00-03:00</dhRegEvento><nProt>943260000000001</nProt></infEvento></retEventoMDFe>";

    @Test
    public void retornoLidoDoSoap_continuaFuncionando() throws Exception {
        final MDFeRetorno retorno = new DFPersister().read(MDFeRetorno.class, RET_EVENTO);
        Assertions.assertEquals(Integer.valueOf(135), retorno.getEventoRetorno().getCodigoStatus());
        Assertions.assertEquals("943260000000001", retorno.getEventoRetorno().getNumeroProtocolo());
    }

    @Test
    public void retornoSerializaComRaizRetEventoMDFe() throws Exception {
        final MDFeRetorno retorno = new DFPersister().read(MDFeRetorno.class, RET_EVENTO);
        Assertions.assertTrue(retorno.toString().startsWith("<retEventoMDFe"), retorno.toString());
    }

    @Test
    public void retornoDaConsultaSerializaComRaizRetEventoMDFe() throws Exception {
        final MDFeEventoRetorno retorno = new DFPersister().read(MDFeEventoRetorno.class, RET_EVENTO);
        Assertions.assertEquals("943260000000001", retorno.getInfoEventoRetorno().getNumeroProtocolo());
        Assertions.assertTrue(retorno.toString().startsWith("<retEventoMDFe"), retorno.toString());
    }

    @Test
    public void pagamentoSemAcento_aceito() {
        final MDFeEnviaEventoPagamento pagamento = new MDFeEnviaEventoPagamento();
        pagamento.setDescricaoEvento("Pagamento Operacao MDF-e");
        Assertions.assertEquals("Pagamento Operacao MDF-e", pagamento.getDescricaoEvento());
        pagamento.setDescricaoEvento("Pagamento Operação MDF-e");
        Assertions.assertThrows(IllegalStateException.class, () -> pagamento.setDescricaoEvento("Pagamento"));
    }

    private static MDFeEnviaEventoEncerramento encerramento() {
        final MDFeEnviaEventoEncerramento encerramento = new MDFeEnviaEventoEncerramento();
        encerramento.setProtocoloAutorizacao("943260000000001");
        encerramento.setDataEncerramento(LocalDate.of(2026, 12, 3));
        encerramento.setUf(DFUnidadeFederativa.RS);
        encerramento.setCodigoMunicipio("4314902");
        return encerramento;
    }

    @Test
    public void encerramentoPorTerceiro_indEncPorTerceiro1_validaNoXsd() throws Exception {
        final MDFeEnviaEventoEncerramento encerramento = encerramento();
        encerramento.setIndicadorEncerramentoTerceiro(Boolean.TRUE);
        Assertions.assertEquals(Boolean.TRUE, encerramento.getIndicadorEncerramentoTerceiro());
        final String xml = encerramento.toString();
        Assertions.assertTrue(xml.contains("<cMun>4314902</cMun><indEncPorTerceiro>1</indEncPorTerceiro>"), xml);
        Assertions.assertTrue(DFXMLValidador.validaEventoEncerramentoMDFe(xml));
    }

    @Test
    public void encerramentoSemIndicador_semElemento() throws Exception {
        final MDFeEnviaEventoEncerramento encerramento = encerramento();
        encerramento.setIndicadorEncerramentoTerceiro(Boolean.FALSE);
        final String xml = encerramento.toString();
        Assertions.assertFalse(xml.contains("indEncPorTerceiro"), xml);
        Assertions.assertTrue(DFXMLValidador.validaEventoEncerramentoMDFe(xml));
    }
}
