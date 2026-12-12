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
    //TEST  (ROJO): HU-C4-CP2
    @Test
    void noMarcarComoVencidoSiLaFechaLimiteEsHoy() {
        // Arrange: préstamo no devuelto ("") cuya fecha límite es exactamente hoy
        String hoyStr = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        Prestamo prestamoVenceHoy = new Prestamo(
                "PR-002", "EQ-02", "1700000002",
                "10/12/2026", hoyStr, ""
        );
        List<Prestamo> lista = List.of(prestamoVenceHoy);
        GestionPrestamos gestionPrestamos = new GestionPrestamos();

        // Act: consultar préstamos vencidos pasando la lista de prueba
        List<Prestamo> vencidos = gestionPrestamos.obtenerPrestamosVencidos(lista);

        // Assert: si la fecha límite es hoy, todavía no está vencido
        assertFalse(
                vencidos.contains(prestamoVenceHoy),
                "Un préstamo con fecha límite igual a hoy no debe marcarse como vencido"
        );
    }
    //  TEST (ROJO): HU-C4-CP5
   
    void indicarQueNoHayPrestamosVencidosCuandoLaListaEstaVacia() {
        // Arrange: lista sin préstamos
        List<Prestamo> listaVacia = new ArrayList<>();
        GestionPrestamos gestionPrestamos = new GestionPrestamos();

        // Act: obtener el mensaje de reporte de vencidos
        String mensaje = gestionPrestamos.obtenerMensajePrestamosVencidos(listaVacia);

        // Assert: debe devolver exactamente el texto pedido en la HU-C4
        assertEquals("No hay préstamos vencidos", mensaje);
    }
}
    
    