package com.fincatto.documentofiscal.mdfe3.classes.nota.consulta;

import com.fincatto.documentofiscal.DFBase;
import org.simpleframework.xml.Element;

import java.time.ZonedDateTime;

/** NT 2023.002: compartilhamento do MDF-e com a InfraSA para geração do DT-e (procInfraSA). */
public class MDFeNotaConsultaRetornoInfraSA extends DFBase {
    private static final long serialVersionUID = 7354061298532740165L;

    @Element(name = "nProtDTe")
    private String protocoloDTe;

    @Element(name = "dhProt")
    private ZonedDateTime dataHoraProtocolo;

    public String getProtocoloDTe() {
        return this.protocoloDTe;
    }

    public ZonedDateTime getDataHoraProtocolo() {
        return this.dataHoraProtocolo;
    }
}
