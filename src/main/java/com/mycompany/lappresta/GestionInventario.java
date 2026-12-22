package com.mycompany.lappresta;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * @author USUARIO
 */
public class GestionInventario extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(GestionInventario.class.getName());

    // ==================== PALETA (escalable) ====================
    private static final Color COLOR_PRIMARIO      = new Color(50, 139, 97);   // cabecera
    private static final Color COLOR_FONDO         = new Color(245, 247, 246);
    private static final Color COLOR_TARJETA       = new Color(252, 252, 252);
    private static final Color COLOR_TEXTO         = new Color(40, 40, 40);

    // Colores de botones (cambio mínimo respecto al original)
    private static final Color COLOR_BTN_MANT      = new Color(232, 163, 61);  // ámbar
    private static final Color COLOR_BTN_DISP      = new Color(46, 158, 91);   // verde
    private static final Color COLOR_BTN_BACK      = new Color(107, 114, 128); // gris
    private static final Color COLOR_BTN_TEXTO     = Color.WHITE;

    private static final Color COLOR_FILA_PAR      = new Color(250, 252, 251);
    private static final Color COLOR_FILA_IMPAR    = Color.WHITE;
    private static final Color COLOR_SELECCION     = new Color(206, 232, 218);

    // ==================== DIMENSIONES / FUENTES ====================
    private static final int ANCHO_VENTANA = 760;
    private static final int ALTO_VENTANA  = 560;
    private static final int GAP           = 14;
    private static final int PADDING       = 16;

    private static final Font FUENTE_TITULO   = new Font("Segoe UI", Font.BOLD, 30);
    private static final Font FUENTE_BOTON    = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FUENTE_TABLA    = new Font("Segoe UI", Font.PLAIN, 13);

    // ==================== COMPONENTES ====================
    private JPanel jPanel1;
    private JLabel jLabel1;
    private JScrollPane jScrollPane1;
    private JTable jTable1;
    private JButton jButton1;
    private JButton jButton2;
    private JButton jButton3;

    // ==================== CONSTRUCTOR ====================
    public GestionInventario() {
        initComponents();
        configurarVentana();
        cargarTablaEquipos();
        // Listeners se registran una sola vez (ver initComponents)
    }

    private void configurarVentana() {
        setSize(ANCHO_VENTANA, ALTO_VENTANA);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setBackground(COLOR_FONDO);
    }

    // ==================== LÓGICA (SIN CAMBIOS) ====================
    private void cargarTablaEquipos() {
        javax.swing.table.DefaultTableModel modelo =
                (javax.swing.table.DefaultTableModel) jTable1.getModel();
        modelo.setRowCount(0);

        for (Equipo eq : EquipoCSV.listarEquipos()) {
            modelo.addRow(new Object[]{
                eq.getCodigo(),
                eq.getTipo(),
                eq.getDescripcion(),
                eq.getEstado()
            });
        }
    }

    private void cambiarEstadoEquipoSeleccionado(String nuevoEstado) {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Selecciona un equipo de la tabla primero.",
                    "Aviso", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        String codigo = jTable1.getValueAt(fila, 0).toString().trim();
        String estadoActual = jTable1.getValueAt(fila, 3).toString().trim();

        if ("Prestado".equalsIgnoreCase(estadoActual)) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "El equipo está Prestado. Registra primero su devolución para cambiar su estado.",
                    "Equipo prestado", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (estadoActual.equalsIgnoreCase(nuevoEstado)) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "El equipo ya está en estado " + nuevoEstado + ".",
                    "Sin cambios", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        java.util.List<Equipo> lista = EquipoCSV.listarEquipos();
        for (Equipo eq : lista) {
            if (eq.getCodigo().equalsIgnoreCase(codigo)) {
                eq.setEstado(nuevoEstado);
                break;
            }
        }

        if (EquipoCSV.actualizarLista(lista)) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Equipo " + codigo + " actualizado a estado: " + nuevoEstado + ".",
                    "Éxito", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            cargarTablaEquipos();
        } else {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "No se pudo actualizar el estado en el archivo CSV.",
                    "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== CONSTRUCCIÓN DE UI ====================
    private void initComponents() {
        jPanel1 = crearCabecera();

        // --- Tabla ---
        jTable1 = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Código", "Tipo", "Descripción", "Estado"}
        ));
        estilizarTabla(jTable1);

        jScrollPane1 = new JScrollPane(jTable1);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(new Color(220, 226, 222), 1, true));
        jScrollPane1.getViewport().setBackground(COLOR_TARJETA);

        // --- Botones (mismo orden y textos originales) ---
        jButton1 = crearBoton("Mantenimiento", COLOR_BTN_MANT, this::jButton1ActionPerformed);
        jButton2 = crearBoton("Disponible",    COLOR_BTN_DISP, this::jButton2ActionPerformed);
        jButton3 = crearBoton("Retroceder",    COLOR_BTN_BACK, this::jButton3ActionPerformed);

        // --- Panel de acciones (2 botones arriba, uno abajo) ---
        JPanel panelAcciones = new JPanel(new GridLayout(2, 1, 0, GAP));
        panelAcciones.setBackground(COLOR_FONDO);

        JPanel filaBotones = new JPanel(new GridLayout(1, 2, GAP, 0));
        filaBotones.setBackground(COLOR_FONDO);
        filaBotones.add(jButton1);
        filaBotones.add(jButton2);

        JPanel filaBack = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        filaBack.setBackground(COLOR_FONDO);
        jButton3.setPreferredSize(new Dimension(160, 42));
        filaBack.add(jButton3);

        panelAcciones.add(filaBotones);
        panelAcciones.add(filaBack);

        // --- Panel central (tabla) ---
        JPanel panelCentro = new JPanel(new BorderLayout(0, GAP));
        panelCentro.setBackground(COLOR_FONDO);
        panelCentro.setBorder(new EmptyBorder(GAP, PADDING, PADDING, PADDING));
        panelCentro.add(jScrollPane1, BorderLayout.CENTER);
        panelCentro.add(panelAcciones, BorderLayout.SOUTH);

        // --- Contenedor raíz ---
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(COLOR_FONDO);
        raiz.add(jPanel1, BorderLayout.NORTH);
        raiz.add(panelCentro, BorderLayout.CENTER);

        setContentPane(raiz);
    }

    /** Cabecera verde con título. */
    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(COLOR_PRIMARIO);
        cabecera.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
        cabecera.setPreferredSize(new Dimension(ANCHO_VENTANA, 70));

        jLabel1 = new JLabel("Gestión de Inventario");
        jLabel1.setFont(FUENTE_TITULO);
        jLabel1.setForeground(Color.WHITE);

        cabecera.add(jLabel1, BorderLayout.WEST);
        return cabecera;
    }

    /** Crea un botón estilizado reutilizable. */
    private JButton crearBoton(String texto, Color fondo, ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_BOTON);
        boton.setForeground(COLOR_BTN_TEXTO);
        boton.setBackground(fondo);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(180, 42));
        boton.addActionListener(accion);

        // Hover: oscurece ligeramente
        Color hover = fondo.darker();
        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                boton.setBackground(hover);
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                boton.setBackground(fondo);
            }
        });
        return boton;
    }

    /** Estiliza la tabla: fuente, filas alternas y selección suave. */
    private void estilizarTabla(JTable tabla) {
        tabla.setFont(FUENTE_TABLA);
        tabla.setRowHeight(30);
        tabla.setForeground(COLOR_TEXTO);
        tabla.setGridColor(new Color(232, 236, 233));
        tabla.setShowGrid(true);
        tabla.setSelectionBackground(COLOR_SELECCION);
        tabla.setSelectionForeground(COLOR_TEXTO);
        tabla.setFillsViewportHeight(true);

        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabla.getTableHeader().setBackground(new Color(236, 245, 240));
        tabla.getTableHeader().setForeground(COLOR_PRIMARIO);
        tabla.getTableHeader().setReorderingAllowed(false);

        // Filas alternas
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    c.setBackground(row % 2 == 0 ? COLOR_FILA_PAR : COLOR_FILA_IMPAR);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

    // ==================== EVENTOS ====================
    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {
        Aplicacion ventanaPrincipal = new Aplicacion();
        ventanaPrincipal.setVisible(true);
        this.dispose();
    }

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {
        cambiarEstadoEquipoSeleccionado("Disponible");
    }

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {
        cambiarEstadoEquipoSeleccionado("Mantenimiento");
    }

    // ==================== MAIN (sin cambios) ====================
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(() -> new GestionInventario().setVisible(true));
    }
}