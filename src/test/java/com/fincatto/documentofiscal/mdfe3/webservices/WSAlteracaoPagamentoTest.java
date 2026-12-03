package com.fincatto.documentofiscal.mdfe3.webservices;

import com.fincatto.documentofiscal.mdfe3.FabricaDeObjetosFakeMDFe;
import com.fincatto.documentofiscal.mdfe3.MDFeConfigFake;
import com.fincatto.documentofiscal.mdfe3.classes.def.MDFTipoInfPag;
import com.fincatto.documentofiscal.mdfe3.classes.def.MDFTipoInfPagComp;
import com.fincatto.documentofiscal.mdfe3.classes.nota.MDFInfoModalRodoviarioInfPag;
import com.fincatto.documentofiscal.mdfe3.classes.nota.MDFInfoModalRodoviarioInfPagBanco;
import com.fincatto.documentofiscal.mdfe3.classes.nota.MDFInfoModalRodoviarioInfPagComp;
import com.fincatto.documentofiscal.mdfe3.classes.nota.MDFInfoModalRodoviarioInfPagPrazo;
import com.fincatto.documentofiscal.mdfe3.classes.nota.evento.MDFeEvento;
import com.fincatto.documentofiscal.utils.DFAssinaturaDigital;
import com.fincatto.documentofiscal.validadores.DFXMLValidador;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Evento 110118: alteração do pagamento do serviço de transporte pelo emitente (MOC 3.00b, 6.7). */
public class WSAlteracaoPagamentoTest {

    private static final String CHAVE = WSConfirmacaoServicoTest.CHAVE;
    private static final String PROTOCOLO = WSConfirmacaoServicoTest.PROTOCOLO;

    private final WSAlteracaoPagamento ws = new WSAlteracaoPagamento(new MDFeConfigFake(), null);

    private static MDFInfoModalRodoviarioInfPag aVistaComFreteEPix() {
        final MDFInfoModalRodoviarioInfPagComp frete = new MDFInfoModalRodoviarioInfPagComp();
        frete.setTpComp(MDFTipoInfPagComp.FRETE);
        frete.setVComp(new BigDecimal("1500.00"));
        final MDFInfoModalRodoviarioInfPagBanco pix = new MDFInfoModalRodoviarioInfPagBanco();
        pix.setPIX("financeiro@transportadora.com.br");
        final MDFInfoModalRodoviarioInfPag pagamento = new MDFInfoModalRodoviarioInfPag();
        pagamento.setCnpj("99999999999999");
        pagamento.setComp(Collections.singletonList(frete));
        pagamento.setVContrato(new BigDecimal("1500.00"));
        pagamento.setIndPag(MDFTipoInfPag.A_VISTA);
        pagamento.setInfBanc(pix);
        return pagamento;
    }

    private static MDFInfoModalRodoviarioInfPag aPrazoDuasParcelasComBanco() {
        final MDFInfoModalRodoviarioInfPag pagamento = FabricaDeObjetosFakeMDFe.getMDFInfoModalRodoviarioInfPag();
        final MDFInfoModalRodoviarioInfPagPrazo primeira = FabricaDeObjetosFakeMDFe.getMDFInfoModalRodoviarioInfPagPrazo();
        final MDFInfoModalRodoviarioInfPagPrazo segunda = new MDFInfoModalRodoviarioInfPagPrazo();
        segunda.setNParcela("002");
        segunda.setDVenc(LocalDate.of(2027, 1, 3));
        segunda.setVParcela(new BigDecimal("100.00"));
        pagamento.setInfPrazo(Arrays.asList(primeira, segunda));
        return pagamento;
    }

    @Test
    public void geraEventoComCodigoIdEDescricao() {
        final MDFeEvento evento = this.ws.gerarDados(CHAVE, PROTOCOLO, Collections.singletonList(aVistaComFreteEPix()), 3);
        Assertions.assertEquals("110118", evento.getInfoEvento().getCodigoEvento());
        Assertions.assertEquals("ID110118" + CHAVE + "03", evento.getInfoEvento().getId());
        Assertions.assertEquals("3.00", evento.getVersao());
        final String xml = evento.toString();
        Assertions.assertTrue(xml.contains("<descEvento>Alteração Pagamento Serviço MDFe</descEvento><nProt>" + PROTOCOLO + "</nProt><infPag>"), xml);
    }

    @Test
    public void aVistaComFreteEPix_validaNoXsdDoEvento() throws Exception {
        validaDetalhe(Collections.singletonList(aVistaComFreteEPix()));
    }

    @Test
    public void aPrazoComDuasParcelasEBanco_validaNoXsdDoEvento() throws Exception {
        validaDetalhe(Collections.singletonList(aPrazoDuasParcelasComBanco()));
    }

    private void validaDetalhe(final List<MDFInfoModalRodoviarioInfPag> pagamentos) throws Exception {
        final MDFeEvento evento = this.ws.gerarDados(CHAVE, PROTOCOLO, pagamentos, 1);
        final String detalhe = evento.getInfoEvento().getDetEvento().getEnviaEventoAlteracaoPagamento().toString();
        Assertions.assertTrue(DFXMLValidador.validaEventoAlteracaoPagamentoMDFe(detalhe));
    }

    @Test
    public void eventoAssinadoValidaNoXsd() throws Exception {
        final String xml = this.ws.gerarDados(CHAVE, PROTOCOLO, Collections.singletonList(aVistaComFreteEPix()), 1).toString();
        final String assinado = new DFAssinaturaDigital(new MDFeConfigFake()).assinarDocumento(xml);
        Assertions.assertTrue(DFXMLValidador.validaEventoMDFe(assinado));
    }

    @Test
    public void semPagamentoOuSequenciaInvalida_recusado() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.ws.gerarDados(CHAVE, PROTOCOLO, Collections.singletonList(aVistaComFreteEPix()), 0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.ws.gerarDados(CHAVE, PROTOCOLO, Collections.singletonList(aVistaComFreteEPix()), 100));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.ws.gerarDados(CHAVE, PROTOCOLO, Collections.emptyList(), 1));
    }
}
