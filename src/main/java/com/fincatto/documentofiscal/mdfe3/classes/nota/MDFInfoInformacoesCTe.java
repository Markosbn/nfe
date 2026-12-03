package com.fincatto.documentofiscal.mdfe3.classes.nota;

import com.fincatto.documentofiscal.validadores.DFStringValidador;
import org.simpleframework.xml.Element;
import org.simpleframework.xml.ElementList;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Eldevan Nery Junior on 06/11/17.
 *
 * Conhecimentos de Tranporte - usar este grupo quando for prestador de serviço de transporte.
 */
public class MDFInfoInformacoesCTe {

    /**
     * Conhecimento Eletrônico - Chave de Acesso
     */
    @Element(name = "chCTe" )
    private String chaveCTe;
    /**
     * Segundo código de barras
     */
    @Element(name = "SegCodBarra", required = false)
    private String segCodBarra;
    /**
     * Indicador de Reentrega
     */
    @Element(name = "indReentrega", required = false)
    private String indicadorReentrega;

    /**
     * Informações das Unidades de Transporte.
     */
    @ElementList(entry = "infUnidTransp", inline = true, required = false)
    private List<MDFInfoInformacoesDFeTipoUnidadeTransporte> informacoesUnidadeTransporte;

    /**
     * Preenchido quando for  transporte de produtos classificados pela ONU como perigosos.
     */
    @ElementList(entry = "peri", inline = true, required = false)
    private List<MDFInfoPerigosos> perigosos;

    /** Entrega parcial (MOC 3.00b). */
    @Element(name = "infEntregaParcial", required = false)
    private MDFInfoInformacoesCTeEntregaParcial entregaParcial;

    /** Indicador de prestação parcial: 1 quando há NF-e entregues do CT-e (infNFePrestParcial). */
    @Element(name = "indPrestacaoParcial", required = false)
    private String indicadorPrestacaoParcial;

    @ElementList(entry = "infNFePrestParcial", inline = true, required = false)
    private List<MDFInfoInformacoesCTeNFePrestacaoParcial> nfesPrestacaoParcial;

    public MDFInfoInformacoesCTeEntregaParcial getEntregaParcial() {
        return this.entregaParcial;
    }

    public void setEntregaParcial(final MDFInfoInformacoesCTeEntregaParcial entregaParcial) {
        this.entregaParcial = entregaParcial;
    }

    /** Chaves das NF-e entregues do CT-e na prestação parcial; vazio ou null retira o grupo e o indicador. */
    public List<String> getChavesNFePrestacaoParcial() {
        final List<String> chaves = new ArrayList<>();
        if (this.nfesPrestacaoParcial != null) {
            for (final MDFInfoInformacoesCTeNFePrestacaoParcial nfe : this.nfesPrestacaoParcial) {
                chaves.add(nfe.getChaveNFe());
            }
        }
        return chaves;
    }

    public void setChavesNFePrestacaoParcial(final List<String> chaves) {
        if (chaves == null || chaves.isEmpty()) {
            this.indicadorPrestacaoParcial = null;
            this.nfesPrestacaoParcial = null;
            return;
        }
        final List<MDFInfoInformacoesCTeNFePrestacaoParcial> nfes = new ArrayList<>();
        for (final String chave : chaves) {
            nfes.add(new MDFInfoInformacoesCTeNFePrestacaoParcial(chave));
        }
        this.indicadorPrestacaoParcial = "1";
        this.nfesPrestacaoParcial = nfes;
    }

    public String getChaveCTe() {
        return chaveCTe;
    }

    public void setChaveCTe(String chaveCTe) {
        DFStringValidador.exatamente44(chaveCTe, "Chave CT-e informações");
        this.chaveCTe = chaveCTe;
    }

    public String getSegCodBarra() {
        return segCodBarra;
    }

    public void setSegCodBarra(String segCodBarra) {
        this.segCodBarra = DFStringValidador.validador(segCodBarra, "Segundo codigo barras", 36, true, true);
    }

    public String getIndicadorReentrega() {
        return indicadorReentrega;
    }

    public void setIndicadorReentrega(String indicadorReentrega) {
        DFStringValidador.equals( "1", indicadorReentrega);
        this.indicadorReentrega = indicadorReentrega;
    }

    public List<MDFInfoInformacoesDFeTipoUnidadeTransporte> getInformacoesUnidadeTransporte() {
        return informacoesUnidadeTransporte;
    }

    public void setInformacoesUnidadeTransporte(List<MDFInfoInformacoesDFeTipoUnidadeTransporte> informacoesUnidadeTransporte) {
        this.informacoesUnidadeTransporte = informacoesUnidadeTransporte;
    }

    public List<MDFInfoPerigosos> getPerigosos() {
        return perigosos;
    }

    public void setPerigosos(List<MDFInfoPerigosos> perigosos) {
        this.perigosos = perigosos;
    }
}