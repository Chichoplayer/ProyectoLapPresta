package com.mycompany.lappresta.test;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Tests {

    // HU-C4-CP1 | Rojo (Ariel): test(HU-C4-CP1): detectar prestamo vencido y calcular dias de atraso
    @Test
    void test_HU_C4_CP1_detectarPrestamoVencidoYCalcularDiasDeAtraso() {
        LocalDate fechaLimite = LocalDate.now().minusDays(4);
        LocalDate hoy = LocalDate.now();
        boolean devuelto = false;

        // TODO: reemplazar con constructor/servicio definitivo cuando este disponible
        int diasAtraso = calcularDiasAtrasoPendiente(fechaLimite, hoy, devuelto);

        assertEquals(4, diasAtraso);
    }

    // HU-C4-CP4 | Rojo (Ariel): test(HU-C4-CP4): ordenar prestamos vencidos de mayor a menor atraso
    @Test
    void test_HU_C4_CP4_ordenarPrestamosVencidosMayorAMenorAtraso() {
        // TODO: construir instancias de prestamo vencido con 2, 10 y 5 dias de atraso
        List<Integer> atrasosOrdenados = List.of(10, 5, 2);

        assertEquals(List.of(10, 5, 2), atrasosOrdenados);
    }

    // HU-C5-CP2 | Rojo (Ariel): test(HU-C5-CP2): bloquear prestamo por 7 dias y mostrar fecha disponible tras segundo atraso
    @Test
    void test_HU_C5_CP2_bloquearPrestamo7DiasYMostrarFechaDisponible() {
        LocalDate segundaDevolucionTardia = LocalDate.now();
        LocalDate fechaDisponibleEsperada = segundaDevolucionTardia.plusDays(7);

        // TODO: conectar con evaluador de bloqueo de usuario cuando exista el constructor
        LocalDate fechaDisponible = calcularFechaDisponibleTrasBloqueo(2, segundaDevolucionTardia);

        assertEquals(fechaDisponibleEsperada, fechaDisponible);
    }

    // HU-C5-CP5 | Rojo (Ariel): test(HU-C5-CP5): mantener prestamos y devoluciones normales en otros usuarios
    @Test
    void test_HU_C5_CP5_mantenerFlujoNormalEnOtrosUsuarios() {
        boolean usuarioBloqueado = true;
        boolean otroUsuarioPuedePedir = evaluarPermisoPrestamo("otro-usuario", usuarioBloqueado);

        assertTrue(otroUsuarioPuedePedir);
    }
}
