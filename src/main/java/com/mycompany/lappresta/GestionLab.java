package com.mycompany.lappresta;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GestionLab extends javax.swing.JFrame {

    // ==================== PALETA ====================
    private static final Color COLOR_PRIMARIO   = new Color(50, 139, 97);
    private static final Color COLOR_FONDO      = new Color(245, 247, 246);
    private static final Color COLOR_BTN_BACK   = new Color(107, 114, 128);
    private static final Color COLOR_BTN_TEXTO  = Color.WHITE;

    // ==================== DIMENSIONES ====================
    private static final int ANCHO_VENTANA = 1100;
    private static final int ALTO_VENTANA  = 700;
    private static final int GAP           = 12;
    private static final int PADDING       = 14;

    // ==================== COMPONENTES ====================
    private JTabbedPane tabs;
    private JButton btnRetroceder;

    private GestionInventario inventarioRef;
    private GestionPrestamosFrame prestamosRef;

    // ==================== CONSTRUCTOR ====================
    public GestionLab() {
        initComponents();
        configurarVentana();
    }

    private void configurarVentana() {
        setTitle("Gestión de Inventario y Préstamos");
        setSize(ANCHO_VENTANA, ALTO_VENTANA);
        setMinimumSize(new Dimension(920, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setBackground(COLOR_FONDO);
    }

    // ==================== CONSTRUCCIÓN DE UI ====================
    private void initComponents() {
        JPanel cabecera = crearCabecera();

        tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.setBackground(COLOR_FONDO);

        // --- Pestaña 1: Inventario ---
        inventarioRef = new GestionInventario();
        JPanel panelInventario = (JPanel) inventarioRef.getContentPane();
        panelInventario.setPreferredSize(new Dimension(ANCHO_VENTANA - 40, ALTO_VENTANA - 160));
        ocultarBotonPorTexto(panelInventario, "Retroceder");

        JPanel wrapperInventario = new JPanel(new BorderLayout());
        wrapperInventario.setBackground(COLOR_FONDO);
        wrapperInventario.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
        wrapperInventario.add(panelInventario, BorderLayout.CENTER);
        tabs.addTab("  Inventario  ", wrapperInventario);

        // --- Pestaña 2: Préstamos ---
        prestamosRef = new GestionPrestamosFrame();
        JPanel panelPrestamos = (JPanel) prestamosRef.getContentPane();
        panelPrestamos.setPreferredSize(new Dimension(ANCHO_VENTANA - 40, ALTO_VENTANA - 160));
        ocultarBotonPorTexto(panelPrestamos, "Retroceder");

        JPanel wrapperPrestamos = new JPanel(new BorderLayout());
        wrapperPrestamos.setBackground(COLOR_FONDO);
        wrapperPrestamos.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
        wrapperPrestamos.add(panelPrestamos, BorderLayout.CENTER);
        tabs.addTab("  Préstamos  ", wrapperPrestamos);

        // Enlazar refresco DESPUÉS de que el árbol esté completo
        enlazarRefrescoInventario(wrapperPrestamos);

        // Botón Retroceder único
        btnRetroceder = crearBoton("Retroceder", COLOR_BTN_BACK, this::retrocederActionPerformed);
        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, GAP));
        panelInferior.setBackground(COLOR_FONDO);
        panelInferior.add(btnRetroceder);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(COLOR_FONDO);
        raiz.add(cabecera, BorderLayout.NORTH);
        raiz.add(tabs, BorderLayout.CENTER);
        raiz.add(panelInferior, BorderLayout.SOUTH);

        setContentPane(raiz);

        // Forzar validación inicial
        revalidate();
        repaint();
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(COLOR_PRIMARIO);
        cabecera.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
        cabecera.setPreferredSize(new Dimension(ANCHO_VENTANA, 64));

        JLabel titulo = new JLabel("Gestión de Inventario y Préstamos");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(Color.WHITE);

        cabecera.add(titulo, BorderLayout.WEST);
        return cabecera;
    }

    // ==================== UTILIDADES SEGURAS CONTRA NULL ====================
    private void ocultarBotonPorTexto(Container contenedor, String texto) {
        if (contenedor == null) return;
        for (Component c : contenedor.getComponents()) {
            if (c instanceof JButton) {
                JButton b = (JButton) c;
                if (texto.equalsIgnoreCase(b.getText().trim())) {
                    b.setVisible(false);
                }
            } else if (c instanceof Container) {
                ocultarBotonPorTexto((Container) c, texto);
            }
        }
    }

    private JButton buscarBotonPorTexto(Container contenedor, String texto) {
        if (contenedor == null) return null;
        for (Component c : contenedor.getComponents()) {
            if (c instanceof JButton) {
                JButton b = (JButton) c;
                if (texto.equalsIgnoreCase(b.getText().trim())) return b;
            } else if (c instanceof Container) {
                JButton encontrado = buscarBotonPorTexto((Container) c, texto);
                if (encontrado != null) return encontrado;
            }
        }
        return null;
    }

    private void enlazarRefrescoInventario(Container wrapperPrestamos) {
        if (wrapperPrestamos == null) return;

        JButton btnPrestamo = buscarBotonPorTexto(wrapperPrestamos, "Generar Préstamo");
        JButton btnDevolucion = buscarBotonPorTexto(wrapperPrestamos, "Registrar Devolución");

        if (btnPrestamo != null) {
            for (ActionListener l : btnPrestamo.getActionListeners()) {
                btnPrestamo.removeActionListener(l);
                btnPrestamo.addActionListener(e -> {
                    l.actionPerformed(e);
                    refrescarInventario();
                });
            }
        }
        if (btnDevolucion != null) {
            for (ActionListener l : btnDevolucion.getActionListeners()) {
                btnDevolucion.removeActionListener(l);
                btnDevolucion.addActionListener(e -> {
                    l.actionPerformed(e);
                    refrescarInventario();
                });
            }
        }
    }

    private void refrescarInventario() {
        if (inventarioRef != null) {
            inventarioRef.refrescarTablaPublica();
        }
    }

    private JButton crearBoton(String texto, Color fondo, ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setForeground(COLOR_BTN_TEXTO);
        boton.setBackground(fondo);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(160, 40));
        boton.addActionListener(accion);

        Color hover = fondo.darker();
        boton.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { boton.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e)  { boton.setBackground(fondo); }
        });
        return boton;
    }

    // ==================== EVENTOS ====================
    private void retrocederActionPerformed(java.awt.event.ActionEvent evt) {
        Aplicacion app = new Aplicacion();
        app.setVisible(true);
        this.dispose();
    }

    // ==================== MAIN ====================
    public static void main(String args[]) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GestionLab.class.getName())
                    .log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(() -> new GestionLab().setVisible(true));
    }
}