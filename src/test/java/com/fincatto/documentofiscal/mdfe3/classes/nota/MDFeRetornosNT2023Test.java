package com.fincatto.documentofiscal.mdfe3.classes.nota;

import com.fincatto.documentofiscal.mdfe3.FabricaDeObjetosFakeMDFe;
import com.fincatto.documentofiscal.mdfe3.classes.MDFProtocolo;
import com.fincatto.documentofiscal.mdfe3.classes.nota.consulta.MDFeNotaConsultaRetorno;
import com.fincatto.documentofiscal.utils.DFPersister;
import com.fincatto.documentofiscal.validadores.DFXMLValidador;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Arrays;

/** Retornos (NT 2023.002 e MOC: infFisco) e entrega/prestação parcial do CT-e (MOC 3.00b). */
public class MDFeRetornosNT2023Test {

    private static final String CHAVE = "43261299999999000191580010000000011000000010";

    private static final String INF_PROT = "<infProt><tpAmb>2</tpAmb><verAplic>RS20261201</verAplic><chMDFe>" + CHAVE + "</chMDFe>"
            + "<dhRecbto>2026-12-03T10:00:00-03:00</dhRecbto><nProt>943260000000001</nProt><cStat>100</cStat>"
            + "<xMotivo>Autorizado o uso do MDF-e</xMotivo></infProt>";

    private static String consulta(final String cStat, final String procInfraSA) {
        return "<retConsSitMDFe versao=\"3.00\" xmlns=\"http://www.portalfiscal.inf.br/mdfe\"><tpAmb>2</tpAmb><verAplic>RS20261201</verAplic>"
                + "<cStat>" + cStat + "</cStat><xMotivo>Consulta</xMotivo><cUF>43</cUF>"
                + "<protMDFe versao=\"3.00\">" + INF_PROT + "</protMDFe>" + procInfraSA + "</retConsSitMDFe>";
    }

    @Test
    public void consultaComProcInfraSA_lida() throws Exception {
        final MDFeNotaConsultaRetorno retorno = new DFPersister().read(MDFeNotaConsultaRetorno.class,
                consulta("100", "<procInfraSA><nProtDTe>943260000000999</nProtDTe><dhProt>2026-12-03T10:05:00-03:00</dhProt></procInfraSA>"));
        Assertions.assertNotNull(retorno.getInfraSA());
        Assertions.assertEquals("943260000000999", retorno.getInfraSA().getProtocoloDTe());
        Assertions.assertEquals(ZonedDateTime.parse("2026-12-03T10:05:00-03:00").toInstant(), retorno.getInfraSA().getDataHoraProtocolo().toInstant());
    }

    @Test
    public void consultaSemProcInfraSA_nulo() throws Exception {
        final MDFeNotaConsultaRetorno retorno = new DFPersister().read(MDFeNotaConsultaRetorno.class, consulta("100", ""));
        Assertions.assertNull(retorno.getInfraSA());
    }

    @Test
    public void cStatDe4Digitos_lido() throws Exception {
        final MDFeNotaConsultaRetorno retorno = new DFPersister().read(MDFeNotaConsultaRetorno.class, consulta("1001", ""));
        Assertions.assertEquals("1001", retorno.getStatus());
    }

    @Test
    public void protocoloComInfFisco_lido() throws Exception {
        final String xml = "<protMDFe versao=\"3.00\" xmlns=\"http://www.portalfiscal.inf.br/mdfe\">" + INF_PROT
                + "<infFisco><cMsg>201</cMsg><xMsg>Mensagem do fisco</xMsg></infFisco></protMDFe>";
        final MDFProtocolo protocolo = new DFPersister().read(MDFProtocolo.class, xml);
        Assertions.assertNotNull(protocolo.getInfoFisco());
        Assertions.assertEquals("201", protocolo.getInfoFisco().getCodigo());
        Assertions.assertEquals("Mensagem do fisco", protocolo.getInfoFisco().getMensagem());
    }

    private static String xml(final MDFInfoInformacoesCTe cte) throws Exception {
        final StringWriter writer = new StringWriter();
        new DFPersister().write(cte, writer);
        // a classe nao declara @Root: no MDF-e o elemento se chama infCTe
        return writer.toString().replaceAll(" xmlns=\"[^\"]*\"", "")
                .replaceFirst("^<[A-Za-z]+>", "<infCTe>").replaceFirst("</[A-Za-z]+>$", "</infCTe>");
    }

    @Test
    public void infCTeComEntregaEPrestacaoParcial_validaNoXsd() throws Exception {
        final MDFInfoInformacoesCTe cte = FabricaDeObjetosFakeMDFe.getMDFInfoInformacoesCTe();
        final MDFInfoInformacoesCTeEntregaParcial entrega = new MDFInfoInformacoesCTeEntregaParcial();
        entrega.setQuantidadeTotal(new BigDecimal("10.0000"));
        entrega.setQuantidadeParcial(new BigDecimal("4.0000"));
        cte.setEntregaParcial(entrega);
        cte.setChavesNFePrestacaoParcial(Arrays.asList(CHAVE.replace("58", "55"), "43261299999999000191550010000000021000000020"));
        final String xmlCte = xml(cte);
        Assertions.assertTrue(xmlCte.contains("</peri><infEntregaParcial><qtdTotal>10.0000</qtdTotal><qtdParcial>4.0000</qtdParcial></infEntregaParcial>"
                + "<indPrestacaoParcial>1</indPrestacaoParcial><infNFePrestParcial><chNFe>"), xmlCte);

        final String processado = FabricaDeObjetosFakeMDFe.getMDFProcessado().toString().replace("schemaLocation=\"\" ", "");
        final String original = xml(FabricaDeObjetosFakeMDFe.getMDFInfoInformacoesCTe());
        Assertions.assertTrue(processado.contains(original));
        Assertions.assertTrue(DFXMLValidador.validaMDFeProcessado(processado.replace(original, xmlCte)));
    }

    @Test
    public void semPrestacaoParcial_semIndicador() throws Exception {
        final MDFInfoInformacoesCTe cte = FabricaDeObjetosFakeMDFe.getMDFInfoInformacoesCTe();
        cte.setChavesNFePrestacaoParcial(null);
        Assertions.assertFalse(xml(cte).contains("indPrestacaoParcial"));
    }
}
