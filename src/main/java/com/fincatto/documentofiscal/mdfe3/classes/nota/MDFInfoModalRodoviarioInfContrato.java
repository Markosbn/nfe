package com.fincatto.documentofiscal.mdfe3.classes.nota;

import com.fincatto.documentofiscal.validadores.DFBigDecimalValidador;
import com.fincatto.documentofiscal.validadores.DFStringValidador;
import org.simpleframework.xml.Element;

import java.math.BigDecimal;

/**
 * Created by Fagner Roger
 *
 * <h1>Grupo de informações do contrato entre transportador e contratante </h1>
 *
 */
public class MDFInfoModalRodoviarioInfContrato {

    /** Texto de 2 a 20 caracteres no XSD. */
    @Element(name = "NroContrato")
    private String numeroContrato;

    @Element(name = "vContratoGlobal")
    private BigDecimal valorContratoGlobal;

    public String getNumeroContratoTexto() {
        return this.numeroContrato;
    }

    /** Número do contrato do transportador com o contratante: texto de 2 a 20 caracteres. */
    public void setNumeroContratoTexto(final String numeroContrato) {
        this.numeroContrato = DFStringValidador.validaIntervalo(numeroContrato, 2, 20, "Numero do contrato");
    }

    /** @deprecated o XSD aceita texto; use {@link #getNumeroContratoTexto()}. */
    @Deprecated
    public Integer getNumeroContrato() {
        return this.numeroContrato == null ? null : Integer.valueOf(this.numeroContrato);
    }

    /** @deprecated o XSD aceita texto; use {@link #setNumeroContratoTexto(String)}. */
    @Deprecated
    public void setNumeroContrato(final Integer numeroContrato) {
        this.numeroContrato = numeroContrato == null ? null : String.valueOf(numeroContrato);
    }

    public BigDecimal getValorContratoGlobal() {
        return valorContratoGlobal;
    }

    public void setValorContratoGlobal(BigDecimal valorContratoGlobal) {
        DFBigDecimalValidador.tamanho13Com2CasasDecimais(valorContratoGlobal, "Valor do Contrato Global");
        this.valorContratoGlobal = valorContratoGlobal;
    }
}