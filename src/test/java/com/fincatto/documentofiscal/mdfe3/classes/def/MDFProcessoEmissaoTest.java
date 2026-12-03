package com.fincatto.documentofiscal.mdfe3.classes.def;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class MDFProcessoEmissaoTest {

    @Test
    public void processoEmissao4_PAA() {
        Assertions.assertEquals("4", MDFProcessoEmissao.EMISSOR_PAA.getCodigo());
        Assertions.assertEquals(MDFProcessoEmissao.EMISSOR_PAA, MDFProcessoEmissao.valueOfCodigo("4"));
    }
}
