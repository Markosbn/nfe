package com.fincatto.documentofiscal.mdfe3.classes.nota;

import com.fincatto.documentofiscal.mdfe3.FabricaDeObjetosFakeMDFe;
import com.fincatto.documentofiscal.mdfe3.classes.def.MDFTipoCargaProdutoPredominante;
import com.fincatto.documentofiscal.mdfe3.classes.def.MDFTipoValePedagio;
import com.fincatto.documentofiscal.utils.DFPersister;
import com.fincatto.documentofiscal.validadores.DFXMLValidador;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;

/** Rodoviário, produto e seguro conforme NTs 2021.001 e 2025.001 (pacote PL_MDFe_300b_NT012025_1.05). */
public class MDFInfoModalRodoviarioNT2025Test {

    private static String comNamespace(final String xml) {
        return xml.contains("xmlns=") ? xml : xml.replaceFirst("<rodo", "<rodo xmlns=\"http://www.portalfiscal.inf.br/mdfe\"");
    }

    private static void validaRodoviario(final MDFInfoModalRodoviario rodo) throws Exception {
        Assertions.assertTrue(DFXMLValidador.validaModalRodoviarioMDFe(comNamespace(rodo.toString())));
    }

    @Test
    public void tipoCarga12_serializa() {
        Assertions.assertEquals("12", MDFTipoCargaProdutoPredominante.GRANEL_PRESSURIZADA.getCodigo());
        Assertions.assertEquals(MDFTipoCargaProdutoPredominante.GRANEL_PRESSURIZADA, MDFTipoCargaProdutoPredominante.valueOfCodigo("12"));
        final MDFInfoProdutoPredominante produto = new MDFInfoProdutoPredominante();
        produto.setTpCarga(MDFTipoCargaProdutoPredominante.GRANEL_PRESSURIZADA);
        produto.setXProd("GAS LIQUEFEITO DE PETROLEO");
        Assertions.assertTrue(produto.toString().contains("<tpCarga>12</tpCarga>"), produto.toString());
    }

    @Test
    public void valePedagioLeituraPlaca_serializa04EValidaNoXsd() throws Exception {
        Assertions.assertEquals(MDFTipoValePedagio.LEITURA_PLACA, MDFTipoValePedagio.valueOfCodigo("04"));
        final MDFInfoModalRodoviario rodo = FabricaDeObjetosFakeMDFe.getMDFInfoModalRodoviario();
        final MDFInfoModalRodoviarioPedagioDisp disp = rodo.getMdfInfoModalRodoviarioANTT().getValePedagio().getDispositivos().get(0);
        disp.setTipoValePedagio(MDFTipoValePedagio.LEITURA_PLACA);
        Assertions.assertTrue(rodo.toString().contains("<tpValePed>04</tpValePed>"), rodo.toString());
        validaRodoviario(rodo);
    }

    @Test
    public void valePedagio02_xmlAntigo_lido() throws Exception {
        final MDFInfoModalRodoviarioPedagioDisp disp = FabricaDeObjetosFakeMDFe.getMDFInfoModalRodoviarioPedagioDisp();
        disp.setTipoValePedagio(MDFTipoValePedagio.CUPOM);
        final MDFInfoModalRodoviarioPedagioDisp lido = new DFPersister().read(MDFInfoModalRodoviarioPedagioDisp.class, disp.toString());
        Assertions.assertEquals(MDFTipoValePedagio.CUPOM, lido.getTipoValePedagio());
    }

    @Test
    public void ciotSemCodigo_semElementoCIOT() throws Exception {
        final MDFInfoModalRodoviarioInfCIOT ciot = new MDFInfoModalRodoviarioInfCIOT();
        ciot.setCpf("12345678909");
        Assertions.assertFalse(ciot.toString().contains("<CIOT>"), ciot.toString());
        final MDFInfoModalRodoviario rodo = FabricaDeObjetosFakeMDFe.getMDFInfoModalRodoviario();
        rodo.getMdfInfoModalRodoviarioANTT().setInfCIOT(Collections.singletonList(ciot));
        validaRodoviario(rodo);
    }

    @Test
    public void tracaoEReboqueSemUf_semElementoUF() throws Exception {
        final MDFInfoModalRodoviario rodo = FabricaDeObjetosFakeMDFe.getMDFInfoModalRodoviario();
        rodo.getVeiculoTracao().setUnidadeFederativa((String) null);
        rodo.getVeiculoReboques().get(0).setUnidadeFederativa((String) null);
        final String xml = rodo.toString();
        Assertions.assertFalse(xml.contains("</tpCar><UF>"), xml);
        validaRodoviario(rodo);
    }

    @Test
    public void contratoTexto_serializaEValidaNoXsd() throws Exception {
        final MDFInfoModalRodoviarioInfContrato contrato = new MDFInfoModalRodoviarioInfContrato();
        contrato.setNumeroContratoTexto("AB-12/2026");
        contrato.setValorContratoGlobal(new BigDecimal("100.00"));
        Assertions.assertEquals("AB-12/2026", contrato.getNumeroContratoTexto());
        final MDFInfoModalRodoviarioInfContratante contratante = new MDFInfoModalRodoviarioInfContratante();
        contratante.setCnpj("99999999999999");
        contratante.setInfContrato(contrato);
        final MDFInfoModalRodoviario rodo = FabricaDeObjetosFakeMDFe.getMDFInfoModalRodoviario();
        rodo.getMdfInfoModalRodoviarioANTT().setInfContratante(Collections.singletonList(contratante));
        Assertions.assertTrue(rodo.toString().contains("<NroContrato>AB-12/2026</NroContrato>"), rodo.toString());
        validaRodoviario(rodo);
    }

    @Test
    public void contratoTexto_foraDoTamanho_recusado() {
        final MDFInfoModalRodoviarioInfContrato contrato = new MDFInfoModalRodoviarioInfContrato();
        Assertions.assertThrows(IllegalStateException.class, () -> contrato.setNumeroContratoTexto("A"));
        Assertions.assertThrows(IllegalStateException.class, () -> contrato.setNumeroContratoTexto("123456789012345678901"));
    }

    @Test
    @SuppressWarnings("deprecation")
    public void contratoInteger_legado_continuaFuncionando() {
        final MDFInfoModalRodoviarioInfContrato contrato = new MDFInfoModalRodoviarioInfContrato();
        contrato.setNumeroContrato(123);
        Assertions.assertEquals(Integer.valueOf(123), contrato.getNumeroContrato());
        Assertions.assertEquals("123", contrato.getNumeroContratoTexto());
    }

    @Test
    public void seguroSemAverbacao_semNAver() {
        final MDFInfoSeguro seguro = FabricaDeObjetosFakeMDFe.getMDFInfoSeguro();
        seguro.setAverbacao(null);
        Assertions.assertFalse(seguro.toString().contains("<nAver>"), seguro.toString());
    }
}
