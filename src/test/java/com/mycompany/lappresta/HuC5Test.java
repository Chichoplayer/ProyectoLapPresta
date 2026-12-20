package com.mycompany.lappresta;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HuC5Test {

    @Test
    void deberiaPermitirPrestamoConUnaSolaDevolucionTardia() {
        Usuario usuario = new Usuario("1700000001", "Carlos Condor", "Estudiante", "0991234567");
        Equipo equipo = new Equipo("EQ-01", "Laptop", "Dell Latitude", "Disponible");

        assertEquals("1700000001", usuario.getCedula());
        assertEquals("Disponible", equipo.getEstado());
        // Pendiente de conectar cuando exista puedeSolicitarPrestamo(Usuario) en GestionPrestamos
        fail("GestionPrestamos no expone aún puedeSolicitarPrestamo(Usuario) (paso ROJO TDD)");
    }

    @Test
    void deberiaContarLosSieteDiasDesdeLaDevolucionTardiaMasReciente() {
        Usuario usuario = new Usuario("1700000001", "Carlos Condor", "Estudiante", "0991234567");

        assertEquals("Estudiante", usuario.getTipo());
        // Pendiente de conectar cuando exista calcularFechaFinBloqueo(Usuario) en GestionPrestamos
        fail("GestionPrestamos no expone aún calcularFechaFinBloqueo(Usuario) (paso ROJO TDD)");
    }

    // PARTE (ROJO): HU-C5-CP3
    @Test
    void deberiaPermitirPrestamoAlCumplirseLos7DiasDeBloqueo() {
        Usuario usuario = new Usuario("1700000001", "Carlos Condor", "Estudiante", "0991234567");
        Prestamo p1 = new Prestamo("PR-001", "EQ-01", "1700000001", "01/12/2026", "02/12/2026", "03/12/2026");
        Prestamo p2 = new Prestamo("PR-002", "EQ-02", "1700000001", "05/12/2026", "06/12/2026", "10/12/2026");
        List<Prestamo> historial = List.of(p1, p2);
        LocalDate fechaDesbloqueo = LocalDate.of(2026, 12, 17);

        assertEquals(2, historial.size());
        assertEquals(LocalDate.of(2026, 12, 17), fechaDesbloqueo);
        assertEquals(usuario.getCedula(), p1.getCedulaUsuario());
        // Pendiente de conectar cuando exista puedeSolicitarPrestamo(Usuario, List<Prestamo>, LocalDate)
        fail("GestionPrestamos no expone aún puedeSolicitarPrestamo(usuario, historial, fecha) (paso ROJO TDD)");
    }

    // TEST (ROJO): HU-C5-CP2
    @Test
    void deberiaBloquearPor7DiasYMostrarFechaDisponibleTrasSegundoAtraso() {
        Usuario usuario = new Usuario("1700000001", "Carlos Condor", "Estudiante", "0991234567");
        Prestamo p1 = new Prestamo("PR-001", "EQ-01", "1700000001",
                "01/12/2026", "02/12/2026", "03/12/2026");
        Prestamo p2 = new Prestamo("PR-002", "EQ-02", "1700000001",
                "05/12/2026", "06/12/2026", "10/12/2026");
        List<Prestamo> historial = List.of(p1, p2);
        LocalDate fechaConsulta = LocalDate.of(2026, 12, 12);

        assertEquals(2, historial.size());
        assertTrue(fechaConsulta.isBefore(LocalDate.of(2026, 12, 17)));
        assertEquals(usuario.getCedula(), p2.getCedulaUsuario());
        // Pendiente de conectar cuando existan puedeSolicitarPrestamo y calcularFechaFinBloqueo
        fail("GestionPrestamos no expone aún bloqueo/fechaFinBloqueo por historial (paso ROJO TDD)");
    }

    // TEST (ROJO): HU-C5-CP5
    @Test
    void deberiaMantenerPrestamosYDevolucionesNormalesEnOtrosUsuarios() {
        Usuario usuarioNormal = new Usuario("1700000009", "Ana Pérez", "Estudiante", "0990000009");
        Prestamo p1 = new Prestamo("PR-010", "EQ-10", "1700000009",
                "01/12/2026", "02/12/2026", "02/12/2026");
        Prestamo p2 = new Prestamo("PR-011", "EQ-11", "1700000009",
                "05/12/2026", "06/12/2026", "06/12/2026");
        List<Prestamo> historial = List.of(p1, p2);

        Usuario usuarioBloqueado = new Usuario("1700000001", "Carlos Condor", "Estudiante", "0991234567");
        Prestamo t1 = new Prestamo("PR-001", "EQ-01", "1700000001",
                "01/12/2026", "02/12/2026", "03/12/2026");
        Prestamo t2 = new Prestamo("PR-002", "EQ-02", "1700000001",
                "05/12/2026", "06/12/2026", "10/12/2026");

        assertNotEquals(usuarioNormal.getCedula(), usuarioBloqueado.getCedula());
        assertEquals(2, historial.size());
        assertEquals("PR-001", t1.getId());
        assertEquals("PR-002", t2.getId());
        // Pendiente de conectar cuando exista aislamiento de bloqueo en GestionPrestamos
        fail("GestionPrestamos no expone aún evaluación de bloqueo por usuario (paso ROJO TDD)");
    }
}