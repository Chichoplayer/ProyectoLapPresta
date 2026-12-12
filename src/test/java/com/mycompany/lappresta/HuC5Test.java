package com.mycompany.lappresta;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HuC5Test {

    @Test
    void deberiaPermitirPrestamoConUnaSolaDevolucionTardia() {
        // Arrange (Preparar): usuario con 1 devolución tardía
        Usuario usuario = new Usuario();
        GestionPrestamos gestionPrestamos = new GestionPrestamos();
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
        GestionPrestamos gestionPrestamos = new GestionPrestamos();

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
}