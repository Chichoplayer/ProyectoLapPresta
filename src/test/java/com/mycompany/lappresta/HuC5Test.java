package com.mycompany.lappresta;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HuC5Test {

    @Test
    void deberiaPermitirPrestamoConUnaSolaDevolucionTardia() {
        // Arrange (Preparar): usuario con 1 devolución tardía
        Usuario usuario = new Usuario();
        GestionPrestamosFrame gestionPrestamos = new GestionPrestamosFrame();
        Equipo equipo = new Equipo();

        // Act (Actuar): verificar si puede solicitar préstamo
        // Ajusta el método según el nombre real en GestionPrestamos
        boolean permitido = gestionPrestamos.puedeSolicitarPrestamo(usuario);

        // Assert (Verificar): 1 devolución tardía no bloquea el préstamo
        assertTrue(
                permitido,
                "El usuario debe poder pedir préstamo si solo tiene una devolución tardía"
        );
    }

    @Test
    void deberiaContarLosSieteDiasDesdeLaDevolucionTardiaMasReciente() {
        // Arrange (Preparar): usuario con 3 o más devoluciones tardías
        Usuario usuario = new Usuario();
        GestionPrestamosFrame gestionPrestamos = new GestionPrestamosFrame();

        // Act (Actuar): calcular fecha de fin de bloqueo desde la última devolución tardía
        // Ajusta el método según el nombre real en GestionPrestamos
        var fechaFinBloqueo = gestionPrestamos.calcularFechaFinBloqueo(usuario);

        // Assert (Verificar): debe existir fecha calculada a partir de la más reciente (+7 días)
        assertNotNull(
                fechaFinBloqueo,
                "Debe calcularse una fecha de fin de bloqueo a partir de la devolución tardía más reciente"
        );
        fail("Completar la fecha esperada exacta (+7 días desde la devolución tardía más reciente) según tu clase");
    }
    // PARTE (ROJO): HU-C5-CP3
    
    @Test
    void deberiaPermitirPrestamoAlCumplirseLos7DiasDeBloqueo() {
        // Arrange (Preparar): usuario con 2 devoluciones tardías, la última el 10/12/2026
        // Al cumplirse 7 días (17/12/2026) ya puede volver a pedir
        Usuario usuario = new Usuario("1700000001", "Carlos Condor", "Estudiante", "0991234567");
        Prestamo p1 = new Prestamo("PR-001", "EQ-01", "1700000001", "01/12/2026", "02/12/2026", "03/12/2026");
        Prestamo p2 = new Prestamo("PR-002", "EQ-02", "1700000001", "05/12/2026", "06/12/2026", "10/12/2026");
        List<Prestamo> historial = List.of(p1, p2);
        LocalDate fechaDesbloqueo = LocalDate.of(2026, 12, 17);

        GestionPrestamosFrame gestionPrestamos = new GestionPrestamosFrame();

        // Act (Actuar): verificar si puede pedir equipo el día 7 (17/12/2026)
        boolean permitido = gestionPrestamos.puedeSolicitarPrestamo(usuario, historial, fechaDesbloqueo);

        // Assert (Verificar): cumplidos los 7 días, el bloqueo ya no aplica
        assertTrue(
                permitido,
                "El usuario debe poder volver a pedir un equipo al cumplirse los 7 días desde su última devolución tardía"
        );
    }
    
    // TEST (ROJO): HU-C5-CP2
@Test
void deberiaBloquearPor7DiasYMostrarFechaDisponibleTrasSegundoAtraso() {
    // Arrange: usuario con 2 devoluciones tardías; la última fue el 10/12/2026
    Usuario usuario = new Usuario("1700000001", "Carlos Condor", "Estudiante", "0991234567");

    Prestamo p1 = new Prestamo("PR-001", "EQ-01", "1700000001",
            "01/12/2026", "02/12/2026", "03/12/2026"); // devolución tardía 1
    Prestamo p2 = new Prestamo("PR-002", "EQ-02", "1700000001",
            "05/12/2026", "06/12/2026", "10/12/2026"); // devolución tardía 2 (la más reciente)

    List<Prestamo> historial = List.of(p1, p2);
    GestionPrestamosFrame gestionPrestamos = new GestionPrestamosFrame();

    // Act: evaluar bloqueo en una fecha dentro de los 7 días (ej. 12/12/2026)
    LocalDate fechaConsulta = LocalDate.of(2026, 12, 12);
    boolean permitido = gestionPrestamos.puedeSolicitarPrestamo(usuario, historial, fechaConsulta);

    // Assert 1: no debe poder pedir préstamo (está bloqueado)
    assertFalse(permitido,
            "Con 2 devoluciones tardías el usuario debe quedar bloqueado");

    // Assert 2: debe existir una fecha de desbloqueo = última devolución tardía + 7 días
    LocalDate fechaDesbloqueo = gestionPrestamos.calcularFechaFinBloqueo(usuario, historial);
    assertEquals(
            LocalDate.of(2026, 12, 17),
            fechaDesbloqueo,
            "La fecha de desbloqueo debe ser la última devolución tardía (10/12/2026) + 7 días"
    );
}

// TEST (ROJO): HU-C5-CP5
@Test
void deberiaMantenerPrestamosYDevolucionesNormalesEnOtrosUsuarios() {
    // Arrange: usuario SIN devoluciones tardías
    Usuario usuarioNormal = new Usuario("1700000009", "Ana Pérez", "Estudiante", "0990000009");

    Prestamo p1 = new Prestamo("PR-010", "EQ-10", "1700000009",
            "01/12/2026", "02/12/2026", "02/12/2026"); // devuelto a tiempo
    Prestamo p2 = new Prestamo("PR-011", "EQ-11", "1700000009",
            "05/12/2026", "06/12/2026", "06/12/2026"); // devuelto a tiempo

    List<Prestamo> historial = List.of(p1, p2);
    GestionPrestamosFrame gestionPrestamos = new GestionPrestamosFrame();

    // Act: verificar que puede solicitar préstamo en cualquier fecha
    LocalDate fechaConsulta = LocalDate.of(2026, 12, 12);
    boolean permitido = gestionPrestamos.puedeSolicitarPrestamo(usuarioNormal, historial, fechaConsulta);

    // Assert: no debe estar bloqueado; el flujo normal no se ve afectado
    assertTrue(
            permitido,
            "Un usuario sin devoluciones tardías no debe verse afectado por el bloqueo de otros usuarios"
    );

    // Verificación adicional: el bloqueo de OTRO usuario no lo afecta
    Usuario usuarioBloqueado = new Usuario("1700000001", "Carlos Condor", "Estudiante", "0991234567");
    Prestamo t1 = new Prestamo("PR-001", "EQ-01", "1700000001",
            "01/12/2026", "02/12/2026", "03/12/2026");
    Prestamo t2 = new Prestamo("PR-002", "EQ-02", "1700000001",
            "05/12/2026", "06/12/2026", "10/12/2026");

    boolean bloqueado = gestionPrestamos.puedeSolicitarPrestamo(
            usuarioBloqueado, List.of(t1, t2), fechaConsulta);

    assertFalse(bloqueado,
            "El usuario con 2 tardanzas sigue bloqueado; esto no debe alterar a otros usuarios");
    assertTrue(permitido,
            "El usuario normal debe seguir habilitado aunque otro esté bloqueado");
}
}