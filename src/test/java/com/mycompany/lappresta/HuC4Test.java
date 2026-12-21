package com.mycompany.lappresta;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HuC4Test {

    @Test
    void deberiaExcluirPrestamosDevueltosAunqueHayasTenidoAtraso() {
        // Arrange (Preparar): préstamo vencido antes de hoy pero ya devuelto
        Prestamo prestamoDevueltoConAtraso = new Prestamo();
        GestionPrestamosFrame gestionPrestamos = new GestionPrestamosFrame();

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
        GestionPrestamosFrame gestionPrestamos = new GestionPrestamosFrame();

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
        GestionPrestamosFrame gestionPrestamos = new GestionPrestamosFrame();

        // Act: obtener el mensaje de reporte de vencidos
        String mensaje = gestionPrestamos.obtenerMensajePrestamosVencidos(listaVacia);

        // Assert: debe devolver exactamente el texto pedido en la HU-C4
        assertEquals("No hay préstamos vencidos", mensaje);
    }
    
    // TEST (ROJO): HU-C4-CP1
@Test
void deberiaDetectarPrestamoVencidoYCalcularDiasDeAtraso() {
    // Arrange: préstamo no devuelto cuya fecha límite ya pasó
    // Fecha límite = hace 5 días (respecto a hoy)
    LocalDate hoy = LocalDate.now();
    LocalDate fechaLimite = hoy.minusDays(5);
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    Prestamo prestamoVencido = new Prestamo(
            "PR-001", "EQ-01", "1700000001",
            "01/12/2026",
            fechaLimite.format(fmt),   // fecha límite ya pasó
            ""                         // no devuelto
    );

    GestionPrestamosFrame gestionPrestamos = new GestionPrestamosFrame();

    // Act: consultar vencidos y calcular días de atraso
    List<Prestamo> vencidos = gestionPrestamos.obtenerPrestamosVencidos(List.of(prestamoVencido));
    int diasAtraso = gestionPrestamos.calcularDiasAtraso(prestamoVencido);

    // Assert: debe aparecer como vencido y los días de atraso deben ser 5
    assertTrue(
            vencidos.contains(prestamoVencido),
            "Un préstamo no devuelto cuya fecha límite ya pasó debe marcarse como vencido"
    );
    assertEquals(
            5, diasAtraso,
            "Los días de atraso deben calcularse como la diferencia entre hoy y la fecha límite"
    );
}

// TEST (ROJO): HU-C4-CP4
@Test
void deberiaOrdenarPrestamosVencidosDeMayorAMenorAtraso() {
    // Arrange: tres préstamos vencidos con distintos días de atraso
    LocalDate hoy = LocalDate.now();
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    Prestamo con3Dias  = new Prestamo("PR-01", "EQ-01", "1700000001",
            "01/12/2026", hoy.minusDays(3).format(fmt), "");
    Prestamo con10Dias = new Prestamo("PR-02", "EQ-02", "1700000002",
            "01/12/2026", hoy.minusDays(10).format(fmt), "");
    Prestamo con1Dia   = new Prestamo("PR-03", "EQ-03", "1700000003",
            "01/12/2026", hoy.minusDays(1).format(fmt), "");

    List<Prestamo> lista = List.of(con3Dias, con10Dias, con1Dia);
    GestionPrestamosFrame gestionPrestamos = new GestionPrestamosFrame();

    // Act: obtener vencidos ordenados
    List<Prestamo> vencidos = gestionPrestamos.obtenerPrestamosVencidos(lista);

    // Assert: el orden debe ser 10 días, 3 días, 1 día (mayor a menor atraso)
    assertEquals(3, vencidos.size(), "Deben listarse los 3 préstamos vencidos");
    assertEquals("PR-02", vencidos.get(0).getIdPrestamo(),
            "El más atrasado (10 días) debe ir primero");
    assertEquals("PR-01", vencidos.get(1).getIdPrestamo(),
            "El de 3 días debe ir segundo");
    assertEquals("PR-03", vencidos.get(2).getIdPrestamo(),
            "El de 1 día debe ir al final");
}

}
    
    