package com.fincatto.documentofiscal.mdfe3.classes.nota;

import com.fincatto.documentofiscal.DFBase;
import com.fincatto.documentofiscal.validadores.DFStringValidador;
import org.simpleframework.xml.Element;

/** NF-e entregue do CT-e relacionado, na prestação parcial (infNFePrestParcial, MOC 3.00b). */
public class MDFInfoInformacoesCTeNFePrestacaoParcial extends DFBase {
    private static final long serialVersionUID = -4106270312640578802L;

    @Element(name = "chNFe")
    private String chaveNFe;

    public MDFInfoInformacoesCTeNFePrestacaoParcial() {
    }

    public MDFInfoInformacoesCTeNFePrestacaoParcial(final String chaveNFe) {
        this.setChaveNFe(chaveNFe);
    }

    public String getChaveNFe() {
        return this.chaveNFe;
    }

    public void setChaveNFe(final String chaveNFe) {
        DFStringValidador.exatamente44(chaveNFe, "Chave da NF-e da prestacao parcial");
        this.chaveNFe = chaveNFe;
    }
}
