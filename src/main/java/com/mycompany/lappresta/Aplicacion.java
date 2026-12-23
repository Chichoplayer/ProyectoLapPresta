package com.mycompany.lappresta;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Aplicacion extends javax.swing.JFrame {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final Color COLOR_PRIMARIO = new Color(50, 139, 97);
    private static final Color COLOR_FONDO    = new Color(245, 247, 246);
    private static final Color COLOR_TARJETA  = new Color(252, 252, 252);
    private static final Color COLOR_TITULO   = new Color(153, 153, 153);
    private static final Color COLOR_TEXTO    = new Color(40, 40, 40);

    private static final int ANCHO_VENTANA = 720;
    private static final int ALTO_VENTANA  = 620;
    private static final int GAP           = 14;
    private static final int PADDING       = 16;
    private static final int RADIO_TARJETA = 16;

    private static final Font FUENTE_TITULO   = new Font("Segoe UI", Font.BOLD, 32);
    private static final Font FUENTE_ETIQUETA = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FUENTE_VALOR    = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font FUENTE_BOTON    = new Font("Segoe UI", Font.BOLD, 13);

    private JTextField LblTotalEquipos;
    private JTextField LblEquiposDisponibles;
    private JTextField LblPrestamosAct;
    private JTextField LblNumUsuarios;
    private JPanel PanelColor;
    private JPanel Panel1;

    public Aplicacion() {
        setUndecorated(true);
        initComponents();
        configurarVentana();
        actualizarContadores();
    }

    private void configurarVentana() {
        setSize(ANCHO_VENTANA, ALTO_VENTANA);
        setLocationRelativeTo(null);
        setBackground(COLOR_FONDO);
        habilitarArrastre(PanelColor);
    }

    private void actualizarContadores() {
        LblTotalEquipos.setText(String.valueOf(EquipoCSV.contarTotal()));
        LblEquiposDisponibles.setText(String.valueOf(EquipoCSV.contarDisponibles()));

        int totalUsuarios = UsuarioCSV.contarTotal();
        int docentes = UsuarioCSV.contarDocentes();
        int estudiantes = UsuarioCSV.contarEstudiantes();
        LblNumUsuarios.setText(totalUsuarios + "  (" + docentes + " Docentes - "
                + estudiantes + " Estudiantes)");

        LocalDate hoy = LocalDate.now();
        int activos = 0;
        int vencidos = 0;
        List<Prestamo> prestamos = PrestamoCSV.listarPrestamos();
        for (Prestamo p : prestamos) {
            String dev = p.getFechaDevolucion() == null ? "" : p.getFechaDevolucion().trim();
            if (dev.isEmpty()) {
                activos++;
                try {
                    LocalDate limite = LocalDate.parse(p.getFechaLimite().trim(), FMT);
                    if (hoy.isAfter(limite)) {
                        vencidos++;
                    }
                } catch (DateTimeParseException ignored) { }
            }
        }
        LblPrestamosAct.setText(activos + "  (" + vencidos + " Vencidos)");
        LblPrestamosAct.setFont(new Font("Segoe UI", Font.BOLD, 20));
    }

    private void initComponents() {
        Panel1 = new JPanel(new BorderLayout());
        Panel1.setBackground(COLOR_FONDO);
        PanelColor = crearCabecera();

        JPanel contenedorTarjetas = new JPanel(new GridLayout(2, 2, GAP, GAP));
        contenedorTarjetas.setBackground(COLOR_FONDO);
        contenedorTarjetas.setBorder(new EmptyBorder(GAP, GAP, GAP, GAP));

        LblTotalEquipos = crearCampoValor();
        contenedorTarjetas.add(crearTarjeta(
                "TOTAL DE EQUIPOS", LblTotalEquipos,
                "REGISTRAR EQUIPO", this::BtnRegistrarEquipoActionPerformed));

        LblEquiposDisponibles = crearCampoValor();
        contenedorTarjetas.add(crearTarjeta(
                "EQUIPOS DISPONIBLES", LblEquiposDisponibles,
                "HACER PRESTAMO", this::BtnRealizarPrestamoActionPerformed));

        LblPrestamosAct = crearCampoValor();
        contenedorTarjetas.add(crearTarjeta(
                "PRESTAMOS ACTIVOS / VENCIDOS", LblPrestamosAct,
                null, null));

        LblNumUsuarios = crearCampoValor();
        LblNumUsuarios.setFont(new Font("Segoe UI", Font.BOLD, 18));
        contenedorTarjetas.add(crearTarjeta(
                "DOCENTES Y ESTUDIANTES", LblNumUsuarios,
                "REGISTRAR USUARIO", this::BtnRegistrarUsuarioActionPerformed));

        Panel1.add(PanelColor, BorderLayout.NORTH);
        Panel1.add(contenedorTarjetas, BorderLayout.CENTER);
        setContentPane(Panel1);
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(COLOR_PRIMARIO);
        cabecera.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
        cabecera.setPreferredSize(new Dimension(ANCHO_VENTANA, 70));

        JLabel titulo = new JLabel("LabPresta");
        titulo.setFont(FUENTE_TITULO);
        titulo.setForeground(Color.WHITE);

        JButton btnSalir = new JButton("x");
        btnSalir.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btnSalir.setForeground(COLOR_PRIMARIO);
        btnSalir.setBackground(Color.WHITE);
        btnSalir.setFocusPainted(false);
        btnSalir.setBorderPainted(false);
        btnSalir.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSalir.setPreferredSize(new Dimension(50, 36));
        btnSalir.addActionListener(this::BtnSalirActionPerformed);

        cabecera.add(titulo, BorderLayout.WEST);
        cabecera.add(btnSalir, BorderLayout.EAST);
        return cabecera;
    }

    private JPanel crearTarjeta(String titulo, JTextField campoValor,
                                String textoBoton, java.awt.event.ActionListener accion) {
        TarjetaPanel tarjeta = new TarjetaPanel();
        tarjeta.setLayout(new BorderLayout(0, 8));
        tarjeta.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
        tarjeta.setBackground(COLOR_TARJETA);

        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setFont(FUENTE_ETIQUETA);
        etiqueta.setForeground(COLOR_TITULO);
        tarjeta.add(etiqueta, BorderLayout.NORTH);
        tarjeta.add(campoValor, BorderLayout.CENTER);

        if (textoBoton != null && !textoBoton.trim().isEmpty()) {
            JButton boton = new JButton(textoBoton);
            boton.setFont(FUENTE_BOTON);
            boton.setForeground(COLOR_PRIMARIO);
            boton.setBackground(new Color(236, 245, 240));
            boton.setFocusPainted(false);
            boton.setBorderPainted(false);
            boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            boton.setPreferredSize(new Dimension(100, 38));
            boton.addActionListener(accion);
            boton.addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) {
                    boton.setBackground(new Color(215, 235, 225));
                }
                @Override public void mouseExited(MouseEvent e) {
                    boton.setBackground(new Color(236, 245, 240));
                }
            });
            tarjeta.add(boton, BorderLayout.SOUTH);
        }
        return tarjeta;
    }

    private JTextField crearCampoValor() {
        JTextField campo = new JTextField("0");
        campo.setEditable(false);
        campo.setFont(FUENTE_VALOR);
        campo.setForeground(COLOR_TEXTO);
        campo.setBackground(COLOR_TARJETA);
        campo.setBorder(null);
        campo.setHorizontalAlignment(JTextField.LEFT);
        return campo;
    }

    private static class TarjetaPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0, 0, 0, 18));
            g2.fillRoundRect(3, 4, getWidth() - 6, getHeight() - 6, RADIO_TARJETA, RADIO_TARJETA);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, RADIO_TARJETA, RADIO_TARJETA);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void habilitarArrastre(JComponent componente) {
        final Point[] origen = {null};
        componente.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { origen[0] = e.getPoint(); }
        });
        componente.addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                if (origen[0] != null) {
                    Point p = e.getLocationOnScreen();
                    setLocation(p.x - origen[0].x, p.y - origen[0].y);
                }
            }
        });
    }

    private void BtnRegistrarEquipoActionPerformed(java.awt.event.ActionEvent evt) {
        new RegistrarEquipo().setVisible(true);
        this.dispose();
    }

    private void BtnRealizarPrestamoActionPerformed(java.awt.event.ActionEvent evt) {
        new GestionPrestamosFrame(null, false).setVisible(true);
        this.dispose();
    }

    private void BtnSalirActionPerformed(java.awt.event.ActionEvent evt) {
        System.exit(0);
    }

    private void BtnRegistrarUsuarioActionPerformed(java.awt.event.ActionEvent evt) {
        new RegistrarUsuario().setVisible(true);
        this.dispose();
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new Aplicacion().setVisible(true));
    }
}