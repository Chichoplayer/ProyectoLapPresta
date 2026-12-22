package com.mycompany.lappresta;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana unificada: Registro de equipos + Gestión de inventario
 * (Prestar / Mantenimiento / Disponible) en la misma página.
 * @author PERSONAL
 */
public class RegistrarEquipo extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(RegistrarEquipo.class.getName());

    // ==================== PALETA ====================
    private static final Color COLOR_PRIMARIO      = new Color(50, 139, 97);
    private static final Color COLOR_FONDO         = new Color(245, 247, 246);
    private static final Color COLOR_TARJETA       = new Color(252, 252, 252);
    private static final Color COLOR_TEXTO         = new Color(40, 40, 40);

    private static final Color COLOR_BTN_MANT      = new Color(232, 163, 61);  // ámbar
    private static final Color COLOR_BTN_DISP      = new Color(46, 158, 91);   // verde
    private static final Color COLOR_BTN_PRESTAR   = new Color(52, 120, 196);  // azul
    private static final Color COLOR_BTN_BACK      = new Color(107, 114, 128); // gris
    private static final Color COLOR_BTN_TEXTO     = Color.WHITE;

    private static final Color COLOR_FILA_PAR      = new Color(250, 252, 251);
    private static final Color COLOR_FILA_IMPAR    = Color.WHITE;
    private static final Color COLOR_SELECCION     = new Color(206, 232, 218);

    // ==================== DIMENSIONES / FUENTES ====================
    private static final int ANCHO_VENTANA = 860;
    private static final int ALTO_VENTANA  = 700;
    private static final int GAP           = 14;
    private static final int PADDING       = 16;

    private static final Font FUENTE_TITULO   = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font FUENTE_BOTON    = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FUENTE_TABLA    = new Font("Segoe UI", Font.PLAIN, 13);

    // ==================== COMPONENTES ====================
    private JPanel jPanel1;
    private JLabel LabPresta1;
    private JButton BtnRetroceder;

    // Formulario
    private JPanel jPanel3;
    private JLabel jLabel1, jLabel2, jLabel3;
    private JTextField LblCodigo, LblDescripcion;
    private JComboBox<String> BoxTipo;
    private JButton BtnRegistrarEquipo;

    // Tabla de inventario
    private JTable jTable1;
    private JScrollPane jScrollPane1;
    private JButton BtnPrestar, BtnMantenimiento, BtnDisponible;

    // ==================== CONSTRUCTOR ====================
    public RegistrarEquipo() {
        setUndecorated(true);
        initComponents();
        aplicarEstilos();
        configurarVentana();

        // Tipos de equipo
        BoxTipo.removeAllItems();
        BoxTipo.addItem("Laptop");
        BoxTipo.addItem("Proyector");
        BoxTipo.addItem("Kit Arduino");
        BoxTipo.addItem("Otro");

        // Código de solo lectura
        LblCodigo.setEditable(false);
        LblCodigo.setFocusable(false);

        generarCodigoAutomatico();
        cargarTablaEquipos();
    }

    private void configurarVentana() {
        setSize(ANCHO_VENTANA, ALTO_VENTANA);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(COLOR_FONDO);
    }

    // ==================== ESTILOS ====================
    private void aplicarEstilos() {
        // Cabecera
        jPanel1.setBackground(COLOR_PRIMARIO);
        LabPresta1.setForeground(Color.WHITE);
        BtnRetroceder.setBackground(Color.WHITE);
        BtnRetroceder.setForeground(COLOR_PRIMARIO);
        BtnRetroceder.setFocusPainted(false);
        BtnRetroceder.setBorderPainted(false);
        BtnRetroceder.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Panel formulario
        jPanel3.setBackground(COLOR_TARJETA);
        jPanel3.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 222), 1, true),
                new EmptyBorder(14, 14, 14, 14)));

        estilizarEtiqueta(jLabel1);
        estilizarEtiqueta(jLabel2);
        estilizarEtiqueta(jLabel3);

        estilizarCampo(LblCodigo);
        estilizarCampo(LblDescripcion);
        LblCodigo.setBackground(new Color(240, 244, 242));
        BoxTipo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        BoxTipo.setBackground(Color.WHITE);

        estilizarBoton(BtnRegistrarEquipo, COLOR_PRIMARIO);
    }

    private void estilizarEtiqueta(JLabel lbl) {
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(90, 90, 90));
    }

    private void estilizarCampo(JTextField campo) {
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setForeground(COLOR_TEXTO);
        campo.setBackground(Color.WHITE);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 222), 1, true),
                new EmptyBorder(8, 10, 8, 10)));
    }

    private void estilizarBoton(JButton boton, Color fondo) {
        boton.setFont(FUENTE_BOTON);
        boton.setForeground(COLOR_BTN_TEXTO);
        boton.setBackground(fondo);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Color hover = fondo.darker();
        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                boton.setBackground(hover);
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                boton.setBackground(fondo);
            }
        });
    }

    // ==================== LÓGICA DE CÓDIGO AUTOMÁTICO ====================
    private String prefijoPorTipo(String tipo) {
        if (tipo == null) return "OT";
        switch (tipo.trim().toLowerCase()) {
            case "laptop":       return "LAP";
            case "proyector":    return "PRO";
            case "kit arduino":  return "KIT";
            default:             return "OT";
        }
    }

    private String calcularSiguienteCodigo(String tipo) {
        String prefijo = prefijoPorTipo(tipo);
        int max = 0;

        for (Equipo eq : EquipoCSV.listarEquipos()) {
            String cod = eq.getCodigo();
            if (cod == null) continue;
            cod = cod.trim().toUpperCase();

            if (cod.startsWith(prefijo + "-")) {
                String resto = cod.substring(prefijo.length() + 1);
                try {
                    int num = Integer.parseInt(resto);
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) { }
            }
        }
        return prefijo + "-" + (max + 1);
    }

    private void generarCodigoAutomatico() {
        String tipo = (String) BoxTipo.getSelectedItem();
        if (tipo == null || tipo.trim().isEmpty()) {
            LblCodigo.setText("");
            return;
        }
        LblCodigo.setText(calcularSiguienteCodigo(tipo));
    }

    // ==================== LÓGICA DE TABLA / INVENTARIO ====================
    private void cargarTablaEquipos() {
        DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();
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

    /** Devuelve el código del equipo seleccionado en la tabla, o null. */
    private String getCodigoSeleccionado() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) return null;
        return jTable1.getValueAt(fila, 0).toString().trim();
    }

    /** Devuelve el estado del equipo seleccionado en la tabla, o null. */
    private String getEstadoSeleccionado() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) return null;
        return jTable1.getValueAt(fila, 3).toString().trim();
    }

    private void cambiarEstadoEquipoSeleccionado(String nuevoEstado) {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un equipo de la tabla primero.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String codigo = jTable1.getValueAt(fila, 0).toString().trim();
        String estadoActual = jTable1.getValueAt(fila, 3).toString().trim();

        if ("Prestado".equalsIgnoreCase(estadoActual)) {
            JOptionPane.showMessageDialog(this,
                    "El equipo está Prestado. Registra primero su devolución para cambiar su estado.",
                    "Equipo prestado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (estadoActual.equalsIgnoreCase(nuevoEstado)) {
            JOptionPane.showMessageDialog(this,
                    "El equipo ya está en estado " + nuevoEstado + ".",
                    "Sin cambios", JOptionPane.INFORMATION_MESSAGE);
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
            JOptionPane.showMessageDialog(this,
                    "Equipo " + codigo + " actualizado a estado: " + nuevoEstado + ".",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarTablaEquipos();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo actualizar el estado en el archivo CSV.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Abre el flujo de préstamo con el equipo seleccionado preseleccionado. */
    private void prestarEquipoSeleccionado() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un equipo de la tabla primero.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String codigo = jTable1.getValueAt(fila, 0).toString().trim();
        String estado = jTable1.getValueAt(fila, 3).toString().trim();

        if ("Prestado".equalsIgnoreCase(estado)) {
            JOptionPane.showMessageDialog(this,
                    "El equipo " + codigo + " ya está Prestado.",
                    "Equipo prestado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("Mantenimiento".equalsIgnoreCase(estado)) {
            JOptionPane.showMessageDialog(this,
                    "El equipo " + codigo + " está en Mantenimiento y no puede prestarse.\n"
                    + "Cámbialo a Disponible primero.",
                    "Equipo en mantenimiento", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Abrir la ventana de préstamo pasando el código del equipo
        GestionPrestamosFrame ventanaPrestamos = new GestionPrestamosFrame(codigo);
        ventanaPrestamos.setVisible(true);
        this.dispose();
    }

    // ==================== CONSTRUCCIÓN DE UI ====================
    private void initComponents() {
        // --- Cabecera ---
        jPanel1 = new JPanel(new BorderLayout());
        jPanel1.setBackground(COLOR_PRIMARIO);
        jPanel1.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
        jPanel1.setPreferredSize(new Dimension(ANCHO_VENTANA, 70));

        LabPresta1 = new JLabel("Registrar Equipos");
        LabPresta1.setFont(FUENTE_TITULO);
        LabPresta1.setForeground(Color.WHITE);

        BtnRetroceder = new JButton("RETROCEDER");
        BtnRetroceder.setFont(new Font("Segoe UI", Font.BOLD, 14));
        BtnRetroceder.addActionListener(this::BtnRetrocederActionPerformed);

        jPanel1.add(LabPresta1, BorderLayout.WEST);
        jPanel1.add(BtnRetroceder, BorderLayout.EAST);

        // --- Formulario (jPanel3) ---
        jPanel3 = new JPanel();
        jPanel3.setBackground(COLOR_TARJETA);

        jLabel1 = new JLabel("CÓDIGO:");
        jLabel2 = new JLabel("TIPO:");
        jLabel3 = new JLabel("DESCRIPCIÓN:");

        LblCodigo = new JTextField();
        BoxTipo = new JComboBox<>();
        LblDescripcion = new JTextField();
        LblDescripcion.addActionListener(this::LblDescripcionActionPerformed);
        BoxTipo.addActionListener(this::BoxTipoActionPerformed);

        BtnRegistrarEquipo = new JButton("AGREGAR EQUIPO");
        BtnRegistrarEquipo.addActionListener(this::BtnRegistrarEquipoActionPerformed);

        GroupLayout jPanel3Layout = new GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(jPanel3Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(LblCodigo, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(BoxTipo, GroupLayout.PREFERRED_SIZE, 160, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(LblDescripcion, GroupLayout.PREFERRED_SIZE, 260, GroupLayout.PREFERRED_SIZE)
                    .addComponent(BtnRegistrarEquipo))
                .addContainerGap(23, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel1)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(LblCodigo, GroupLayout.PREFERRED_SIZE, 42, GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jLabel2)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(BoxTipo, GroupLayout.PREFERRED_SIZE, 42, GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jLabel3)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(LblDescripcion, GroupLayout.PREFERRED_SIZE, 42, GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(BtnRegistrarEquipo)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        // --- Tabla de inventario ---
        jTable1 = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Código", "Tipo", "Descripción", "Estado"}
        ));
        estilizarTabla(jTable1);

        // Doble clic sobre una fila = prestar ese equipo
        jTable1.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    prestarEquipoSeleccionado();
                }
            }
        });

        jScrollPane1 = new JScrollPane(jTable1);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(new Color(220, 226, 222), 1, true));
        jScrollPane1.getViewport().setBackground(COLOR_TARJETA);

        // --- Botones de gestión ---
        BtnPrestar = crearBotonEstado("PRESTAR", COLOR_BTN_PRESTAR,
                this::BtnPrestarActionPerformed);
        BtnMantenimiento = crearBotonEstado("MANTENIMIENTO", COLOR_BTN_MANT,
                this::BtnMantenimientoActionPerformed);
        BtnDisponible = crearBotonEstado("DISPONIBLE", COLOR_BTN_DISP,
                this::BtnDisponibleActionPerformed);

        JPanel filaBotones = new JPanel(new GridLayout(1, 3, GAP, 0));
        filaBotones.setBackground(COLOR_FONDO);
        filaBotones.add(BtnPrestar);
        filaBotones.add(BtnMantenimiento);
        filaBotones.add(BtnDisponible);

        // --- Panel derecho: tabla + botones ---
        JPanel panelInventario = new JPanel(new BorderLayout(0, GAP));
        panelInventario.setBackground(COLOR_FONDO);
        panelInventario.add(jScrollPane1, BorderLayout.CENTER);
        panelInventario.add(filaBotones, BorderLayout.SOUTH);

        // --- Panel central: formulario (izq) + inventario (der) ---
        JPanel panelCentral = new JPanel(new GridLayout(1, 2, GAP, 0));
        panelCentral.setBackground(COLOR_FONDO);
        panelCentral.setBorder(new EmptyBorder(GAP, PADDING, PADDING, PADDING));
        panelCentral.add(jPanel3);
        panelCentral.add(panelInventario);

        // --- Raíz ---
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(COLOR_FONDO);
        raiz.add(jPanel1, BorderLayout.NORTH);
        raiz.add(panelCentral, BorderLayout.CENTER);

        setContentPane(raiz);
        pack();
    }

    private JButton crearBotonEstado(String texto, Color fondo, ActionListener accion) {
        JButton boton = new JButton(texto);
        estilizarBoton(boton, fondo);
        boton.addActionListener(accion);
        return boton;
    }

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
    private void BtnRetrocederActionPerformed(java.awt.event.ActionEvent evt) {
        Aplicacion ventana1 = new Aplicacion();
        ventana1.setVisible(true);
        this.dispose();
    }

    private void BtnRegistrarEquipoActionPerformed(java.awt.event.ActionEvent evt) {
        String codigo = LblCodigo.getText().trim().toUpperCase();
        String tipo = (String) BoxTipo.getSelectedItem();
        String descripcion = LblDescripcion.getText().trim();

        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Debes ingresar un código para el equipo.",
                    "Campo vacío", JOptionPane.WARNING_MESSAGE);
            LblCodigo.requestFocus();
            return;
        }
        if (tipo == null || tipo.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Debes seleccionar un tipo de equipo.",
                    "Campo vacío", JOptionPane.WARNING_MESSAGE);
            BoxTipo.requestFocus();
            return;
        }
        if (descripcion.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Debes ingresar una descripción para el equipo.",
                    "Campo vacío", JOptionPane.WARNING_MESSAGE);
            LblDescripcion.requestFocus();
            return;
        }
        if (EquipoCSV.existeCodigo(codigo)) {
            JOptionPane.showMessageDialog(this,
                    "Ya existe un equipo con el código \"" + codigo + "\".\nIngresa un código distinto.",
                    "Código duplicado", JOptionPane.ERROR_MESSAGE);
            LblCodigo.requestFocus();
            LblCodigo.selectAll();
            return;
        }

        Equipo nuevo = new Equipo(codigo, tipo, descripcion, "Disponible");
        boolean ok = EquipoCSV.guardarEquipo(nuevo);

        if (ok) {
            JOptionPane.showMessageDialog(this,
                    "Equipo registrado correctamente.\nQueda marcado como Disponible.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            LblDescripcion.setText("");
            BoxTipo.setSelectedIndex(0);
            generarCodigoAutomatico();
            cargarTablaEquipos();   // refresca la tabla al instante
            LblDescripcion.requestFocus();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el equipo. Revisa la consola para más detalles.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void BoxTipoActionPerformed(java.awt.event.ActionEvent evt) {
        generarCodigoAutomatico();
    }

    private void LblDescripcionActionPerformed(java.awt.event.ActionEvent evt) {
        // Sin acción
    }

    private void BtnPrestarActionPerformed(java.awt.event.ActionEvent evt) {
        prestarEquipoSeleccionado();
    }

    private void BtnMantenimientoActionPerformed(java.awt.event.ActionEvent evt) {
        cambiarEstadoEquipoSeleccionado("Mantenimiento");
    }

    private void BtnDisponibleActionPerformed(java.awt.event.ActionEvent evt) {
        cambiarEstadoEquipoSeleccionado("Disponible");
    }

    // ==================== MAIN ====================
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
        java.awt.EventQueue.invokeLater(() -> new RegistrarEquipo().setVisible(true));
    }
}