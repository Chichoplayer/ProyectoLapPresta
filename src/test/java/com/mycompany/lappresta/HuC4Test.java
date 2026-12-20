package com.mycompany.lappresta;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HuC4Test {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Test
    void deberiaExcluirPrestamosDevueltosAunqueHayasTenidoAtraso() {
        LocalDate hoy = LocalDate.now();
        Prestamo prestamoDevueltoConAtraso = new Prestamo(
                "PR-099",
                "EQ-01",
                "1700000001",
                hoy.minusDays(10).format(FMT),
                hoy.minusDays(5).format(FMT),
                hoy.minusDays(2).format(FMT)
        );

        assertFalse(
                prestamoDevueltoConAtraso.getFechaDevolucion().trim().isEmpty(),
                "El préstamo ya fue devuelto y no debe considerarse pendiente/vencido"
        );
        // Pendiente de conectar cuando exista el método público en GestionPrestamos
        fail("GestionPrestamos no expone aún obtenerPrestamosVencidos() (paso ROJO TDD)");
    }

    // TEST (ROJO): HU-C4-CP2
    @Test
    void noMarcarComoVencidoSiLaFechaLimiteEsHoy() {
        String hoyStr = LocalDate.now().format(FMT);
        Prestamo prestamoVenceHoy = new Prestamo(
                "PR-002",
                "EQ-02",
                "1700000002",
                "10/12/2026",
                hoyStr,
                ""
        );
        List<Prestamo> lista = List.of(prestamoVenceHoy);

        assertEquals(1, lista.size());
        assertEquals("", lista.get(0).getFechaDevolucion());
        // Pendiente de conectar cuando exista obtenerPrestamosVencidos(List<Prestamo>) en GestionPrestamos
        fail("GestionPrestamos no expone aún obtenerPrestamosVencidos(List<Prestamo>) (paso ROJO TDD)");
    }

    // TEST (ROJO): HU-C4-CP5
    @Test
    void indicarQueNoHayPrestamosVencidosCuandoLaListaEstaVacia() {
        List<Prestamo> listaVacia = new ArrayList<>();

        assertTrue(listaVacia.isEmpty());
        // Pendiente de conectar cuando exista obtenerMensajePrestamosVencidos(List<Prestamo>) en GestionPrestamos
        fail("GestionPrestamos no expone aún obtenerMensajePrestamosVencidos(List<Prestamo>) (paso ROJO TDD)");
    }

    // TEST (ROJO): HU-C4-CP1
    @Test
    void deberiaDetectarPrestamoVencidoYCalcularDiasDeAtraso() {
        LocalDate hoy = LocalDate.now();
        LocalDate fechaLimite = hoy.minusDays(5);
        Prestamo prestamoVencido = new Prestamo(
                "PR-001",
                "EQ-01",
                "1700000001",
                "01/12/2026",
                fechaLimite.format(FMT),
                ""
        );

        assertEquals("PR-001", prestamoVencido.getId());
        assertEquals("", prestamoVencido.getFechaDevolucion());
        // Pendiente de conectar cuando existan obtenerPrestamosVencidos y calcularDiasAtraso en GestionPrestamos
        fail("GestionPrestamos no expone aún obtenerPrestamosVencidos/calcularDiasAtraso (paso ROJO TDD)");
    }

    // TEST (ROJO): HU-C4-CP4
    @Test
    void deberiaOrdenarPrestamosVencidosDeMayorAMenorAtraso() {
        LocalDate hoy = LocalDate.now();
        Prestamo con3Dias = new Prestamo("PR-01", "EQ-01", "1700000001",
                "01/12/2026", hoy.minusDays(3).format(FMT), "");
        Prestamo con10Dias = new Prestamo("PR-02", "EQ-02", "1700000002",
                "01/12/2026", hoy.minusDays(10).format(FMT), "");
        Prestamo con1Dia = new Prestamo("PR-03", "EQ-03", "1700000003",
                "01/12/2026", hoy.minusDays(1).format(FMT), "");

        List<Prestamo> lista = List.of(con3Dias, con10Dias, con1Dia);
        assertEquals("PR-01", lista.get(0).getId());
        assertEquals("PR-02", lista.get(1).getId());
        assertEquals("PR-03", lista.get(2).getId());
        // Pendiente de conectar cuando exista obtenerPrestamosVencidos(List<Prestamo>) en GestionPrestamos
        fail("GestionPrestamos no expone aún el ordenamiento de vencidos (paso ROJO TDD)");
    }
}