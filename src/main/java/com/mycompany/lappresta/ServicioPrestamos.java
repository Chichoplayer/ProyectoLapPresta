package com.mycompany.lappresta;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class ServicioPrestamos {

    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final String MENSAJE_SIN_VENCIDOS = "No hay préstamos vencidos";
    public static final int DIAS_BLOQUEO = 7;
    public static final int LIMITE_DEVOLUCIONES_TARDIAS = 2;

    public record EstadoBloqueo(boolean bloqueado, LocalDate fechaDesbloqueo, String motivo) {}

    /**
     * HU-C4-CP2 (Verde): un préstamo está vencido solo si NO está devuelto
     * y su fecha límite es estrictamente anterior a la fecha de referencia ("hoy").
     */
    public boolean estaVencido(Prestamo prestamo, LocalDate fechaReferencia) {
        if (prestamo == null || fechaReferencia == null || fueDevuelto(prestamo)) {
            return false;
        }
        LocalDate fechaLimite = parsearFecha(prestamo.getFechaLimite());
        return fechaLimite != null && fechaLimite.isBefore(fechaReferencia);
    }

    private boolean fueDevuelto(Prestamo prestamo) {
        String fechaDevolucion = prestamo.getFechaDevolucion();
        return fechaDevolucion != null && !fechaDevolucion.trim().isEmpty();
    }

    public int calcularDiasAtraso(Prestamo prestamo, LocalDate fechaReferencia) {
        if (!estaVencido(prestamo, fechaReferencia)) {
            return 0;
        }
        LocalDate fechaLimite = parsearFecha(prestamo.getFechaLimite());
        return (int) java.time.temporal.ChronoUnit.DAYS.between(fechaLimite, fechaReferencia);
    }

    public List<Prestamo> obtenerPrestamosVencidos(List<Prestamo> prestamos, LocalDate fechaReferencia) {
        if (prestamos == null || prestamos.isEmpty()) {
            return List.of();
        }
        List<Prestamo> vencidos = new ArrayList<>();
        for (Prestamo p : prestamos) {
            if (estaVencido(p, fechaReferencia)) {
                vencidos.add(p);
            }
        }
        vencidos.sort(Comparator.comparingInt(
                (Prestamo p) -> calcularDiasAtraso(p, fechaReferencia)
        ).reversed());
        return vencidos;
    }

    /**
     * HU-C4-CP5 (Verde): devuelve el mensaje exacto cuando no hay préstamos vencidos.
     */
    public String obtenerMensajePrestamosVencidos(List<Prestamo> prestamos, LocalDate fechaReferencia) {
        List<Prestamo> vencidos = obtenerPrestamosVencidos(prestamos, fechaReferencia);
        if (vencidos.isEmpty()) {
            return MENSAJE_SIN_VENCIDOS;
        }
        return "Préstamos vencidos: " + vencidos.size();
    }

    public List<LocalDate> obtenerFechasDevolucionesTardias(Usuario usuario, List<Prestamo> historial) {
        if (usuario == null || historial == null) {
            return List.of();
        }
        String cedula = usuario.getCedula() == null ? "" : usuario.getCedula().trim();
        List<LocalDate> fechasTardias = new ArrayList<>();

        for (Prestamo p : historial) {
            if (p == null) {
                continue;
            }
            String cedulaPrestamo = p.getCedulaUsuario() == null ? "" : p.getCedulaUsuario().trim();
            if (!cedula.equals(cedulaPrestamo)) {
                continue;
            }
            LocalDate limite = parsearFecha(p.getFechaLimite());
            LocalDate devolucion = parsearFecha(p.getFechaDevolucion());
            if (limite != null && devolucion != null && devolucion.isAfter(limite)) {
                fechasTardias.add(devolucion);
            }
        }
        fechasTardias.sort(LocalDate::compareTo);
        return fechasTardias;
    }

    public EstadoBloqueo evaluarBloqueo(Usuario usuario, List<Prestamo> historial, LocalDate fechaConsulta) {
        Objects.requireNonNull(fechaConsulta, "fechaConsulta no puede ser nula");
        List<LocalDate> tardias = obtenerFechasDevolucionesTardias(usuario, historial);
        if (!tieneSuficientesDevolucionesTardias(tardias)) {
            return new EstadoBloqueo(false, null, "Sin bloqueo");
        }
        
        LocalDate ultimaTardia = obtenerUltimaFechaTardia(tardias);
        LocalDate fechaDesbloqueo = ultimaTardia.plusDays(DIAS_BLOQUEO);
        boolean bloqueado = fechaConsulta.isBefore(fechaDesbloqueo);
        String motivo = bloqueado
                ? "Bloqueado por atrasos hasta " + fechaDesbloqueo.format(FORMATO_FECHA)
                : "Bloqueo cumplido";
        return new EstadoBloqueo(bloqueado, fechaDesbloqueo, motivo);
    }

    /**
     * HU-C5-CP3 (Verde): habilita el préstamo a partir de la fecha de desbloqueo
     * (es decir, cuando fechaConsulta >= fechaDesbloqueo).
     */
    public boolean puedeSolicitarPrestamo(Usuario usuario, List<Prestamo> historial, LocalDate fechaConsulta) {
        return !evaluarBloqueo(usuario, historial, fechaConsulta).bloqueado();
    }

    public LocalDate calcularFechaFinBloqueo(Usuario usuario, List<Prestamo> historial) {
        List<LocalDate> tardias = obtenerFechasDevolucionesTardias(usuario, historial);
       if (!tieneSuficientesDevolucionesTardias(tardias)) {
            return null;
        }
        return obtenerUltimaFechaTardia(tardias).plusDays(DIAS_BLOQUEO);
    }

    private LocalDate parsearFecha(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim(), FORMATO_FECHA);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
    private boolean tieneSuficientesDevolucionesTardias(List<LocalDate> tardias) {
        int totalTardias = tardias == null ? 0 : tardias.size();
        return totalTardias >= LIMITE_DEVOLUCIONES_TARDIAS;
    }
    private LocalDate obtenerUltimaFechaTardia(List<LocalDate> tardias) {
        return tardias.stream()
                .max(LocalDate::compareTo)
                .orElse(null);
    }
}