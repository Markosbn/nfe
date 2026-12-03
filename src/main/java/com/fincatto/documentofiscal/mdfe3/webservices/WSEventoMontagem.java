package com.fincatto.documentofiscal.mdfe3.webservices;

import com.fincatto.documentofiscal.mdfe3.MDFeConfig;
import com.fincatto.documentofiscal.mdfe3.classes.nota.evento.MDFeDetalhamentoEvento;
import com.fincatto.documentofiscal.mdfe3.classes.nota.evento.MDFeEvento;
import com.fincatto.documentofiscal.mdfe3.classes.nota.evento.MDFeInfoEvento;
import com.fincatto.documentofiscal.mdfe3.classes.parsers.MDFChaveParser;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

/** Monta o envelope comum (eventoMDFe/infEvento) dos eventos novos do MDF-e. */
final class WSEventoMontagem {

    private WSEventoMontagem() {
    }

    /** nSeqEvento de 1 a 99 (MOC, regra K01, rejeição 636); o Id usa dois dígitos. */
    static MDFeEvento montar(final MDFeConfig config, final String chaveAcesso, final String codigoEvento, final int sequencia,
                             final MDFeDetalhamentoEvento detalhe, final BigDecimal versao) {
        if (sequencia < 1 || sequencia > 99) {
            throw new IllegalArgumentException("O numero sequencial do evento deve ser de 1 a 99: " + sequencia);
        }
        final MDFChaveParser chaveParser = new MDFChaveParser(chaveAcesso);
        final MDFeInfoEvento infoEvento = new MDFeInfoEvento();
        infoEvento.setAmbiente(config.getAmbiente());
        infoEvento.setChave(chaveAcesso);
        infoEvento.setCpf(chaveParser.getCpfEmitente());
        infoEvento.setCnpj(chaveParser.getCnpjEmitente());
        infoEvento.setDataHoraEvento(ZonedDateTime.now(config.getTimeZone().toZoneId()));
        infoEvento.setId(String.format("ID%s%s%02d", codigoEvento, chaveAcesso, sequencia));
        infoEvento.setNumeroSequencialEvento(sequencia);
        infoEvento.setOrgao(chaveParser.getNFUnidadeFederativa().getCodigoIbge());
        infoEvento.setCodigoEvento(codigoEvento);
        infoEvento.setDetEvento(detalhe);

        final MDFeEvento evento = new MDFeEvento();
        evento.setInfoEvento(infoEvento);
        evento.setVersao(versao);
        return evento;
    }
}
