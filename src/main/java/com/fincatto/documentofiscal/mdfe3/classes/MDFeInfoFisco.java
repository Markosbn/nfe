package com.fincatto.documentofiscal.mdfe3.classes;

import com.fincatto.documentofiscal.DFBase;
import org.simpleframework.xml.Element;

/** Mensagem do fisco no protocolo do MDF-e (infFisco: cMsg e xMsg). */
public class MDFeInfoFisco extends DFBase {
    private static final long serialVersionUID = -1593017658237645021L;

    @Element(name = "cMsg")
    private String codigo;

    @Element(name = "xMsg")
    private String mensagem;

    public String getCodigo() {
        return this.codigo;
    }

    public String getMensagem() {
        return this.mensagem;
    }
}
