package co.edu.sena.nomifacil;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import co.edu.sena.nomifacil.util.Formato;

import java.math.BigDecimal;

import org.junit.Test;

/**
 * Pruebas unitarias de la clase Formato: validan cómo se muestran
 * los números (dinero) y las fechas en la app NomiFácil.
 * Se ejecutan en el computador, sin emulador.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public class FormatoTest {

    // ===================== Números: dinero en pesos colombianos =====================

    @Test
    public void moneda_usaSignoPesoYPuntoComoSeparadorDeMiles() {
        String resultado = Formato.moneda(new BigDecimal("2746200"));
        assertTrue("Debe empezar con $", resultado.startsWith("$"));
        assertTrue("Debe usar punto para los miles", resultado.contains("2.746.200"));
    }

    @Test
    public void moneda_noMuestraDecimales() {
        String resultado = Formato.moneda(new BigDecimal("1794000.00"));
        assertTrue(resultado.contains("1.794.000"));
        assertFalse("No debe mostrar centavos", resultado.contains(",00"));
    }

    @Test
    public void moneda_valoresPequenosYCero() {
        assertTrue(Formato.moneda(new BigDecimal("500")).contains("500"));
        assertTrue(Formato.moneda(BigDecimal.ZERO).contains("0"));
    }

    @Test
    public void moneda_valoresGrandesDeMillones() {
        assertTrue(Formato.moneda(new BigDecimal("125000000")).contains("125.000.000"));
    }

    // ===================== Fechas =====================

    @Test
    public void nombrePeriodo_muestraMesEnEspanolYAnio() {
        assertEquals("Noviembre 2026", Formato.nombrePeriodo("2026-11-01"));
    }

    @Test
    public void nombrePeriodo_primerYUltimoMesDelAnio() {
        assertEquals("Enero 2027", Formato.nombrePeriodo("2027-01-01"));
        assertEquals("Diciembre 2026", Formato.nombrePeriodo("2026-12-01"));
    }

    @Test
    public void fechaCorta_muestraDiaMesAbreviadoYAnio() {
        assertEquals("30 nov 2026", Formato.fechaCorta("2026-11-30"));
    }

    @Test
    public void fechaCorta_quitaElCeroDelDia() {
        assertEquals("1 sep 2026", Formato.fechaCorta("2026-09-01"));
    }

    @Test
    public void fechaCorta_anioBisiesto() {
        assertEquals("29 feb 2028", Formato.fechaCorta("2028-02-29"));
    }
}
