package com.fincatto.documentofiscal.mdfe3.classes.nota;

import com.fincatto.documentofiscal.DFBase;
import com.fincatto.documentofiscal.validadores.DFBigDecimalValidador;
import org.simpleframework.xml.Element;

import java.math.BigDecimal;

/** Entrega parcial do CT-e (infEntregaParcial, MOC 3.00b): quantidade total e quantidade parcial. */
public class MDFInfoInformacoesCTeEntregaParcial extends DFBase {
    private static final long serialVersionUID = 5419573086372845221L;

    @Element(name = "qtdTotal")
    private String quantidadeTotal;

    @Element(name = "qtdParcial")
    private String quantidadeParcial;

    public String getQuantidadeTotal() {
        return this.quantidadeTotal;
    }

    public void setQuantidadeTotal(final BigDecimal quantidadeTotal) {
        this.quantidadeTotal = DFBigDecimalValidador.tamanho11Com4CasasDecimais(quantidadeTotal, "Quantidade total da entrega parcial");
    }

    public String getQuantidadeParcial() {
        return this.quantidadeParcial;
    }

    public void setQuantidadeParcial(final BigDecimal quantidadeParcial) {
        this.quantidadeParcial = DFBigDecimalValidador.tamanho11Com4CasasDecimais(quantidadeParcial, "Quantidade parcial da entrega");
    }
}
