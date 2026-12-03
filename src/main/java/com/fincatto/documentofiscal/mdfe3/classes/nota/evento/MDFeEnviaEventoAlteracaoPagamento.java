package com.fincatto.documentofiscal.mdfe3.classes.nota.evento;

import com.fincatto.documentofiscal.DFBase;
import com.fincatto.documentofiscal.mdfe3.classes.nota.MDFInfoModalRodoviarioInfPag;
import com.fincatto.documentofiscal.validadores.DFStringValidador;
import org.simpleframework.xml.Element;
import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Namespace;
import org.simpleframework.xml.Order;
import org.simpleframework.xml.Root;

import java.util.List;

/**
 * Evento 110118: alteração do pagamento do serviço de transporte. O autor é o emitente do MDF-e (MOC 3.00b, 6.7).
 */
@Root(name = "evAlteracaoPagtoServMDFe")
@Namespace(reference = "http://www.portalfiscal.inf.br/mdfe")
@Order(elements = {"descEvento", "nProt", "infPag"})
public class MDFeEnviaEventoAlteracaoPagamento extends DFBase {
    private static final long serialVersionUID = -2871390364507761528L;

    public static final String DESCRICAO = "Alteração Pagamento Serviço MDFe";
    private static final String DESCRICAO_SEM_ACENTO = "Alteracao Pagamento Servico MDFe";

    @Element(name = "descEvento")
    private String descricaoEvento = MDFeEnviaEventoAlteracaoPagamento.DESCRICAO;

    @Element(name = "nProt")
    private String protocoloAutorizacao;

    @ElementList(entry = "infPag", inline = true)
    private List<MDFInfoModalRodoviarioInfPag> infPag;

    public String getDescricaoEvento() {
        return this.descricaoEvento;
    }

    /** O XSD aceita a descrição com e sem acento. */
    public void setDescricaoEvento(final String descricaoEvento) {
        if (!MDFeEnviaEventoAlteracaoPagamento.DESCRICAO_SEM_ACENTO.equals(descricaoEvento)) {
            DFStringValidador.equals(MDFeEnviaEventoAlteracaoPagamento.DESCRICAO, descricaoEvento);
        }
        this.descricaoEvento = descricaoEvento;
    }

    public String getProtocoloAutorizacao() {
        return this.protocoloAutorizacao;
    }

    /** Número do protocolo de autorização do MDF-e. */
    public void setProtocoloAutorizacao(final String protocoloAutorizacao) {
        DFStringValidador.exatamente15N(protocoloAutorizacao, "Protocolo de Autorizacao");
        this.protocoloAutorizacao = protocoloAutorizacao;
    }

    public List<MDFInfoModalRodoviarioInfPag> getInfPag() {
        return this.infPag;
    }

    /** Ao menos um pagamento; o MOC descreve um (HP04 1-1), o XSD aceita vários. */
    public void setInfPag(final List<MDFInfoModalRodoviarioInfPag> infPag) {
        if (infPag == null || infPag.isEmpty()) {
            throw new IllegalArgumentException("Informe ao menos um pagamento (infPag)");
        }
        this.infPag = infPag;
    }
}
