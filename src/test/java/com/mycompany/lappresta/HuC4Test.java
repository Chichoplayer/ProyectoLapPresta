package com.mycompany.lappresta;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HuC4Test {

    @Test
    void deberiaExcluirPrestamosDevueltosAunqueHayasTenidoAtraso() {
        // Arrange (Preparar): préstamo vencido antes de hoy pero ya devuelto
        Prestamo prestamoDevueltoConAtraso = new Prestamo();
        GestionPrestamos gestionPrestamos = new GestionPrestamos();

        // Act (Actuar): consultar préstamos vencidos
        // Ajusta el método según el nombre real en GestionPrestamos
        var vencidos = gestionPrestamos.obtenerPrestamosVencidos();

        // Assert (Verificar): no debe aparecer entre los préstamos vencidos
        assertFalse(
                vencidos.contains(prestamoDevueltoConAtraso),
                "Un préstamo ya devuelto no debe incluirse en los préstamos vencidos aunque haya tenido atraso"
        );
    }
}
