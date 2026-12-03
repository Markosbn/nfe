package com.fincatto.documentofiscal.validadores;

import com.fincatto.documentofiscal.mdfe3.FabricaDeObjetosFakeMDFe;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.xml.sax.SAXParseException;

/** Pacote PL_MDFe_300b_NT012025_1.05: CNPJ do infContratante deixa de aceitar vazio e procEmi aceita 4 (PAA). */
public class PacoteMdfe105Test {

    private static final String CONTRATANTE = "<infContratante><CNPJ>99999999999999</CNPJ></infContratante>";

    private static String mdfeProcessado() {
        return FabricaDeObjetosFakeMDFe.getMDFProcessado().toString().replace("schemaLocation=\"\" ", "");
    }

    @Test
    public void mdfeValidoPassaNoPacoteNovo() throws Exception {
        Assertions.assertTrue(DFXMLValidador.validaMDFeProcessado(mdfeProcessado()));
    }

    /** O infModal do MDF-e e xs:any (skip): o rodoviario so e validado no XSD do modal (MOC, regra F07). */
    private static String rodoviario() {
        final String rodo = FabricaDeObjetosFakeMDFe.getMDFInfoModalRodoviario().toString();
        return rodo.contains("xmlns=") ? rodo : rodo.replaceFirst("<rodo", "<rodo xmlns=\"http://www.portalfiscal.inf.br/mdfe\"");
    }

    @Test
    public void rodoviarioValidoPassaNoXsdDoModal() throws Exception {
        Assertions.assertTrue(DFXMLValidador.validaModalRodoviarioMDFe(rodoviario()));
    }

    @Test
    public void contratanteComCnpjVazio_recusadoNoXsd() {
        final String xml = rodoviario();
        Assertions.assertTrue(xml.contains(CONTRATANTE), xml);
        final String semCnpj = xml.replace(CONTRATANTE, "<infContratante><CNPJ></CNPJ></infContratante>");
        final SAXParseException erro = Assertions.assertThrows(SAXParseException.class, () -> DFXMLValidador.validaModalRodoviarioMDFe(semCnpj));
        Assertions.assertTrue(erro.getMessage().contains("CNPJ") || erro.getMessage().contains("pattern"), erro.getMessage());
    }

    @Test
    public void processoEmissaoPAA_aceitoNoXsd() throws Exception {
        final String xml = mdfeProcessado();
        Assertions.assertTrue(xml.contains("<procEmi>0</procEmi>"));
        // o Id/assinatura nao sao conferidos pelo XSD; so a enumeracao de procEmi interessa aqui
        Assertions.assertTrue(DFXMLValidador.validaMDFeProcessado(xml.replace("<procEmi>0</procEmi>", "<procEmi>4</procEmi>")));
    }
}
