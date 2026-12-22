package com.mycompany.lappresta;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HuC4Test {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final ServicioPrestamos servicio = new ServicioPrestamos();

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

        assertFalse(servicio.estaVencido(prestamoDevueltoConAtraso, hoy));
        assertEquals(0, servicio.calcularDiasAtraso(prestamoDevueltoConAtraso, hoy));
        assertTrue(servicio.obtenerPrestamosVencidos(List.of(prestamoDevueltoConAtraso), hoy).isEmpty());
    }

    @Test
    void noMarcarComoVencidoSiLaFechaLimiteEsHoy() {
        LocalDate hoy = LocalDate.now();
        Prestamo prestamoVenceHoy = new Prestamo(
                "PR-002",
                "EQ-02",
                "1700000002",
                "10/12/2026",
                hoy.format(FMT),
                ""
        );

        List<Prestamo> vencidos = servicio.obtenerPrestamosVencidos(List.of(prestamoVenceHoy), hoy);
        assertTrue(vencidos.isEmpty());
        assertFalse(servicio.estaVencido(prestamoVenceHoy, hoy));
    }

    @Test
    void indicarQueNoHayPrestamosVencidosCuandoLaListaEstaVacia() {
        List<Prestamo> listaVacia = new ArrayList<>();

        String mensaje = servicio.obtenerMensajePrestamosVencidos(listaVacia, LocalDate.now());
        assertEquals(ServicioPrestamos.MENSAJE_SIN_VENCIDOS, mensaje);
    }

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

        List<Prestamo> vencidos = servicio.obtenerPrestamosVencidos(List.of(prestamoVencido), hoy);
        assertEquals(1, vencidos.size());
        assertEquals("PR-001", vencidos.get(0).getId());
        assertEquals(5, servicio.calcularDiasAtraso(prestamoVencido, hoy));
    }

    @Test
    void deberiaOrdenarPrestamosVencidosDeMayorAMenorAtraso() {
        LocalDate hoy = LocalDate.now();
        Prestamo con3Dias = new Prestamo("PR-01", "EQ-01", "1700000001",
                "01/12/2026", hoy.minusDays(3).format(FMT), "");
        Prestamo con10Dias = new Prestamo("PR-02", "EQ-02", "1700000002",
                "01/12/2026", hoy.minusDays(10).format(FMT), "");
        Prestamo con1Dia = new Prestamo("PR-03", "EQ-03", "1700000003",
                "01/12/2026", hoy.minusDays(1).format(FMT), "");

        List<Prestamo> ordenados = servicio.obtenerPrestamosVencidos(
                List.of(con3Dias, con10Dias, con1Dia), hoy);

        assertEquals(List.of("PR-02", "PR-01", "PR-03"),
                ordenados.stream().map(Prestamo::getId).toList());
    }
}