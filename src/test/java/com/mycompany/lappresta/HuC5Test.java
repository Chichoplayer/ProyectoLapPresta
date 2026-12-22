package com.mycompany.lappresta;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HuC5Test {

    private final ServicioPrestamos servicio = new ServicioPrestamos();

    @Test
    void deberiaPermitirPrestamoConUnaSolaDevolucionTardia() {
        Usuario usuario = new Usuario("1700000001", "Carlos Condor", "Estudiante", "0991234567");
        Prestamo unicaTardia = new Prestamo(
                "PR-001", "EQ-01", "1700000001", "01/12/2026", "02/12/2026", "05/12/2026");

        assertTrue(servicio.puedeSolicitarPrestamo(usuario, List.of(unicaTardia), LocalDate.of(2026, 12, 6)));
        assertNull(servicio.calcularFechaFinBloqueo(usuario, List.of(unicaTardia)));
    }

    @Test
    void deberiaContarLosSieteDiasDesdeLaDevolucionTardiaMasReciente() {
        Usuario usuario = new Usuario("1700000001", "Carlos Condor", "Estudiante", "0991234567");
        Prestamo p1 = new Prestamo("PR-001", "EQ-01", "1700000001", "01/12/2026", "02/12/2026", "03/12/2026");
        Prestamo p2 = new Prestamo("PR-002", "EQ-02", "1700000001", "05/12/2026", "06/12/2026", "10/12/2026");

        LocalDate fechaFin = servicio.calcularFechaFinBloqueo(usuario, List.of(p1, p2));
        assertEquals(LocalDate.of(2026, 12, 17), fechaFin);
    }

    @Test
    void deberiaPermitirPrestamoAlCumplirseLos7DiasDeBloqueo() {
        Usuario usuario = new Usuario("1700000001", "Carlos Condor", "Estudiante", "0991234567");
        Prestamo p1 = new Prestamo("PR-001", "EQ-01", "1700000001", "01/12/2026", "02/12/2026", "03/12/2026");
        Prestamo p2 = new Prestamo("PR-002", "EQ-02", "1700000001", "05/12/2026", "06/12/2026", "10/12/2026");
        List<Prestamo> historial = List.of(p1, p2);
        LocalDate fechaDesbloqueo = LocalDate.of(2026, 12, 17);

        assertEquals(fechaDesbloqueo, servicio.calcularFechaFinBloqueo(usuario, historial));
        assertTrue(servicio.puedeSolicitarPrestamo(usuario, historial, fechaDesbloqueo));
    }

    @Test
    void deberiaBloquearPor7DiasYMostrarFechaDisponibleTrasSegundoAtraso() {
        Usuario usuario = new Usuario("1700000001", "Carlos Condor", "Estudiante", "0991234567");
        Prestamo p1 = new Prestamo("PR-001", "EQ-01", "1700000001",
                "01/12/2026", "02/12/2026", "03/12/2026");
        Prestamo p2 = new Prestamo("PR-002", "EQ-02", "1700000001",
                "05/12/2026", "06/12/2026", "10/12/2026");
        List<Prestamo> historial = List.of(p1, p2);
        LocalDate fechaConsulta = LocalDate.of(2026, 12, 12);

        ServicioPrestamos.EstadoBloqueo estado = servicio.evaluarBloqueo(usuario, historial, fechaConsulta);
        assertTrue(estado.bloqueado());
        assertEquals(LocalDate.of(2026, 12, 17), estado.fechaDesbloqueo());
        assertFalse(servicio.puedeSolicitarPrestamo(usuario, historial, fechaConsulta));
    }

    @Test
    void deberiaMantenerPrestamosYDevolucionesNormalesEnOtrosUsuarios() {
        Usuario usuarioNormal = new Usuario("1700000009", "Ana Pérez", "Estudiante", "0990000009");
        Prestamo p1 = new Prestamo("PR-010", "EQ-10", "1700000009",
                "01/12/2026", "02/12/2026", "02/12/2026");
        Prestamo p2 = new Prestamo("PR-011", "EQ-11", "1700000009",
                "05/12/2026", "06/12/2026", "06/12/2026");

        Usuario usuarioBloqueado = new Usuario("1700000001", "Carlos Condor", "Estudiante", "0991234567");
        Prestamo t1 = new Prestamo("PR-001", "EQ-01", "1700000001",
                "01/12/2026", "02/12/2026", "03/12/2026");
        Prestamo t2 = new Prestamo("PR-002", "EQ-02", "1700000001",
                "05/12/2026", "06/12/2026", "10/12/2026");

        List<Prestamo> historialConjunto = List.of(p1, p2, t1, t2);
        LocalDate fechaConsulta = LocalDate.of(2026, 12, 12);

        assertTrue(servicio.puedeSolicitarPrestamo(usuarioNormal, historialConjunto, fechaConsulta));
        assertFalse(servicio.puedeSolicitarPrestamo(usuarioBloqueado, historialConjunto, fechaConsulta));
    }
}