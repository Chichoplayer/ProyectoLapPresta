package com.mycompany.lappresta;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class ServicioPrestamos {

    public static final String MENSAJE_SIN_VENCIDOS = "No hay préstamos vencidos";

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final int MINIMO_DEVOLUCIONES_TARDIAS_BLOQUEO = 2;
    private static final int DIAS_BLOQUEO = 7;

    public record EstadoBloqueo(boolean bloqueado, String motivo, LocalDate fechaDesbloqueo) { }

    // ==================== HU-C4: PRÉSTAMOS VENCIDOS ====================

    public boolean estaVencido(Prestamo prestamo, LocalDate fechaConsulta) {
        if (prestamo == null || fechaConsulta == null) {
            return false;
        }
        if (estaDevuelto(prestamo)) {
            return false;
        }
        LocalDate fechaLimite = parsearFecha(prestamo.getFechaLimite());
        return fechaLimite != null && fechaLimite.isBefore(fechaConsulta);
    }

    public long calcularDiasAtraso(Prestamo prestamo, LocalDate fechaConsulta) {
        if (!estaVencido(prestamo, fechaConsulta)) {
            return 0L;
        }
        LocalDate fechaLimite = parsearFecha(prestamo.getFechaLimite());
        long diasAtraso = ChronoUnit.DAYS.between(fechaLimite, fechaConsulta);
        return Math.max(0L, diasAtraso);
    }

    public List<Prestamo> obtenerPrestamosVencidos(List<Prestamo> prestamos, LocalDate fechaConsulta) {
        if (prestamos == null || prestamos.isEmpty() || fechaConsulta == null) {
            return List.of();
        }
        List<Prestamo> vencidos = new ArrayList<>();
        for (Prestamo prestamo : prestamos) {
            if (estaVencido(prestamo, fechaConsulta)) {
                vencidos.add(prestamo);
            }
        }
        return ordenarPorMayorAtraso(vencidos, fechaConsulta);
    }

    public String obtenerMensajePrestamosVencidos(List<Prestamo> prestamos, LocalDate fechaConsulta) {
        List<Prestamo> vencidos = obtenerPrestamosVencidos(prestamos, fechaConsulta);
        if (vencidos.isEmpty()) {
            return MENSAJE_SIN_VENCIDOS;
        }
        return "Préstamos vencidos: " + vencidos.size();
    }

    private List<Prestamo> ordenarPorMayorAtraso(List<Prestamo> vencidos, LocalDate fechaConsulta) {
        List<Prestamo> ordenados = new ArrayList<>(vencidos);
        ordenados.sort(Comparator.comparingLong(
                (Prestamo p) -> calcularDiasAtraso(p, fechaConsulta)).reversed());
        return ordenados;
    }

    private boolean estaDevuelto(Prestamo prestamo) {
        String devolucion = prestamo.getFechaDevolucion();
        return devolucion != null && !devolucion.isBlank();
    }

    // ==================== HU-C5: BLOQUEO POR ATRASOS ====================

    public LocalDate calcularFechaFinBloqueo(Usuario usuario, List<Prestamo> historial) {
        List<LocalDate> fechasTardias = obtenerFechasDevolucionesTardias(usuario, historial);
        if (fechasTardias.size() < MINIMO_DEVOLUCIONES_TARDIAS_BLOQUEO) {
            return null;
        }
        LocalDate ultimaDevolucionTardia = fechasTardias.get(fechasTardias.size() - 1);
        return calcularFechaHabilitacion(ultimaDevolucionTardia);
    }

    public EstadoBloqueo evaluarBloqueo(Usuario usuario, List<Prestamo> historial, LocalDate fechaConsulta) {
        LocalDate fechaReferencia = fechaConsulta != null ? fechaConsulta : LocalDate.now();
        if (usuario == null) {
            return new EstadoBloqueo(false, "Sin usuario seleccionado", null);
        }

        List<LocalDate> fechasTardias = obtenerFechasDevolucionesTardias(usuario, historial);
        if (fechasTardias.size() < MINIMO_DEVOLUCIONES_TARDIAS_BLOQUEO) {
            return new EstadoBloqueo(false, "Sin bloqueo por devoluciones tardías", null);
        }

        LocalDate fechaDesbloqueo = calcularFechaHabilitacion(fechasTardias.get(fechasTardias.size() - 1));
        if (fechaReferencia.isBefore(fechaDesbloqueo)) {
            String motivo = "Bloqueado por " + fechasTardias.size()
                    + " devoluciones tardías hasta " + fechaDesbloqueo.format(FORMATO_FECHA);
            return new EstadoBloqueo(true, motivo, fechaDesbloqueo);
        }

        return new EstadoBloqueo(false, "Bloqueo cumplido", fechaDesbloqueo);
    }

    public boolean puedeSolicitarPrestamo(Usuario usuario, List<Prestamo> historial, LocalDate fechaConsulta) {
        return !evaluarBloqueo(usuario, historial, fechaConsulta).bloqueado();
    }

    private LocalDate calcularFechaHabilitacion(LocalDate ultimaDevolucionTardia) {
        return ultimaDevolucionTardia.plusDays(DIAS_BLOQUEO);
    }

    private List<LocalDate> obtenerFechasDevolucionesTardias(Usuario usuario, List<Prestamo> historial) {
        if (usuario == null || historial == null || historial.isEmpty()) {
            return List.of();
        }
        String cedulaObjetivo = usuario.getCedula() == null ? "" : usuario.getCedula().trim();
        if (cedulaObjetivo.isEmpty()) {
            return List.of();
        }

        List<LocalDate> fechas = new ArrayList<>();
        for (Prestamo prestamo : historial) {
            if (prestamo == null) {
                continue;
            }
            String cedulaPrestamo = prestamo.getCedulaUsuario() == null
                    ? "" : prestamo.getCedulaUsuario().trim();
            if (!cedulaObjetivo.equalsIgnoreCase(cedulaPrestamo)) {
                continue;
            }
            if (prestamo.esDevolucionTardia()) {
                LocalDate fechaDevolucion = prestamo.getFechaDevolucionComoLocalDate();
                if (fechaDevolucion != null) {
                    fechas.add(fechaDevolucion);
                }
            }
        }
        fechas.sort(LocalDate::compareTo);
        return fechas;
    }

    private LocalDate parsearFecha(String textoFecha) {
        if (textoFecha == null || textoFecha.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(textoFecha.trim(), FORMATO_FECHA);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}