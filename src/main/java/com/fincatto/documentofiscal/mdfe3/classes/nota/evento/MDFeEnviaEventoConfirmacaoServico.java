package com.fincatto.documentofiscal.mdfe3.classes.nota.evento;

import com.fincatto.documentofiscal.DFBase;
import com.fincatto.documentofiscal.validadores.DFStringValidador;
import org.simpleframework.xml.Element;
import org.simpleframework.xml.Namespace;
import org.simpleframework.xml.Root;

/**
 * Evento 110117: confirmação do serviço de transporte. O autor é o contratante do MDF-e (MOC 3.00b, 6.6).
 */
@Root(name = "evConfirmaServMDFe")
@Namespace(reference = "http://www.portalfiscal.inf.br/mdfe")
public class MDFeEnviaEventoConfirmacaoServico extends DFBase {
    private static final long serialVersionUID = 2195843715473162481L;

    public static final String DESCRICAO = "Confirmação Serviço Transporte";
    private static final String DESCRICAO_SEM_ACENTO = "Confirmacao Servico Transporte";

    @Element(name = "descEvento")
    private String descricaoEvento = MDFeEnviaEventoConfirmacaoServico.DESCRICAO;

    @Element(name = "nProt")
    private String protocoloAutorizacao;

    public String getDescricaoEvento() {
        return this.descricaoEvento;
    }

    /** O XSD aceita a descrição com e sem acento. */
    public void setDescricaoEvento(final String descricaoEvento) {
        if (!MDFeEnviaEventoConfirmacaoServico.DESCRICAO_SEM_ACENTO.equals(descricaoEvento)) {
            DFStringValidador.equals(MDFeEnviaEventoConfirmacaoServico.DESCRICAO, descricaoEvento);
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
}
