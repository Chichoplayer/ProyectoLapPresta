package com.mycompany.lappresta;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PrestamoService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final List<Prestamo> prestamos = new ArrayList<>();

    public List<Prestamo> obtenerPrestamosVencidos() {
        return obtenerPrestamosVencidos(prestamos);
    }

    public List<Prestamo> obtenerPrestamosVencidos(List<Prestamo> lista) {
        if (lista == null || lista.isEmpty()) return new ArrayList<>();
        LocalDate hoy = LocalDate.now();

        return lista.stream()
                .filter(p -> p.getFechaDevolucion() == null || p.getFechaDevolucion().isEmpty())
                .filter(p -> {
                    try {
                        return LocalDate.parse(p.getFechaLimite(), FMT).isBefore(hoy);
                    } catch (Exception e) {
                        return false;
                    }
                })
                .sorted(Comparator.comparingInt(this::calcularDiasAtraso).reversed())
                .toList();
    }

    public int calcularDiasAtraso(Prestamo prestamo) {
        if (prestamo == null || prestamo.getFechaLimite() == null
                || prestamo.getFechaLimite().isEmpty()) return 0;
        try {
            LocalDate limite = LocalDate.parse(prestamo.getFechaLimite(), FMT);
            long dias = ChronoUnit.DAYS.between(limite, LocalDate.now());
            return dias > 0 ? (int) dias : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    public String obtenerMensajePrestamosVencidos(List<Prestamo> lista) {
        return obtenerPrestamosVencidos(lista).isEmpty()
                ? "No hay préstamos vencidos"
                : "Hay préstamos vencidos";
    }
}