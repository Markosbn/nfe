package com.fincatto.documentofiscal.mdfe3.classes.def;

/**
 * @Author FAGNER ROGER
 */
public enum MDFTipoValePedagio {

    TAG("01", "TAG"),
    /** @deprecated a NT 2025.001 deixou de aceitar o valor 02; mantido só para ler XML antigo. */
    @Deprecated
    CUPOM("02", "Cupom"),
    /** @deprecated a NT 2025.001 deixou de aceitar o valor 03; mantido só para ler XML antigo. */
    @Deprecated
    CARTAO("03", "Cart\u00E3o"),
    /** NT 2025.001: leitura de placa (pela placa de identificação veicular). */
    LEITURA_PLACA("04", "Leitura de placa");

    private final String codigo;
    private final String descricao;

    MDFTipoValePedagio(final String codigo, final String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public String getCodigo() {
        return this.codigo;
    }

    public static MDFTipoValePedagio valueOfCodigo(final String codigo) {
        for (MDFTipoValePedagio tipoEmitente : MDFTipoValePedagio.values()) {
            if (tipoEmitente.getCodigo().equalsIgnoreCase(codigo)) {
                return tipoEmitente;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return codigo + " - " + descricao;
    }
}
