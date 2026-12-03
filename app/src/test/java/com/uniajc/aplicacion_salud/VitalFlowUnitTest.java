package com.uniajc.aplicacion_salud;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import com.uniajc.aplicacion_salud.util.DateUtils;
import com.uniajc.aplicacion_salud.util.HashUtils;

import org.junit.Test;

public class VitalFlowUnitTest {

    @Test
    public void sha256_producesStandardDigest() {
        // Known SHA-256 of "admin123"
        String hash = HashUtils.sha256("admin123");
        assertEquals(
                "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9",
                hash
        );
        assertEquals(64, hash.length());
        assertNotEquals("admin123", hash);
    }

    @Test
    public void dateUtils_formatsIsoAndValuesCorrectly() {
        assertEquals("03/12/2026", DateUtils.isoToDisplay("2026-12-03"));
        assertEquals("03/12", DateUtils.isoToShortChart("2026-12-03"));
        assertEquals("72.5", DateUtils.formatValue(72.50));
        assertEquals("98", DateUtils.formatValue(98.0));
    }
}
