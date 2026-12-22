package com.mycompany.lappresta;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana unificada: registro de equipos + gestión de inventario.
 */
public class GestionInventario extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(GestionInventario.class.getName());

    // ==================== PALETA ====================
    private static final Color COLOR_PRIMARIO      = new Color(50, 139, 97);
    private static final Color COLOR_FONDO         = new Color(245, 247, 246);
    private static final Color COLOR_TARJETA       = new Color(252, 252, 252);
    private static final Color COLOR_TEXTO         = new Color(40, 40, 40);

    private static final Color COLOR_BTN_MANT      = new Color(232, 163, 61);
    private static final Color COLOR_BTN_DISP      = new Color(46, 158, 91);
    private static final Color COLOR_BTN_BACK      = new Color(107, 114, 128);
    private static final Color COLOR_BTN_REG       = new Color(50, 139, 97);
    private static final Color COLOR_BTN_TEXTO     = Color.WHITE;

    private static final Color COLOR_FILA_PAR      = new Color(250, 252, 251);
    private static final Color COLOR_FILA_IMPAR    = Color.WHITE;
    private static final Color COLOR_SELECCION     = new Color(206, 232, 218);

    // ==================== DIMENSIONES / FUENTES ====================
    private static final int ANCHO_VENTANA = 820;
    private static final int ALTO_VENTANA  = 680;
    private static final int GAP           = 14;
    private static final int PADDING       = 16;

    private static final Font FUENTE_TITULO   = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font FUENTE_BOTON    = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FUENTE_TABLA    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FUENTE_ETIQUETA = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FUENTE_CAMPO    = new Font("Segoe UI", Font.PLAIN, 14);

    // ==================== COMPONENTES ====================
    private JPanel jPanel1;
    private JLabel jLabel1;
    private JScrollPane jScrollPane1;
    private JTable jTable1;
    private JButton jButton1;   // Mantenimiento
    private JButton jButton2;   // Disponible
    private JButton jButton3;   // Retroceder

    // Formulario de registro integrado
    private JTextField txtCodigo;
    private JComboBox<String> boxTipo;
    private JTextField txtDescripcion;
    private JButton btnRegistrar;

    // ==================== CONSTRUCTOR ====================
    public GestionInventario() {
        initComponents();
        configurarVentana();
        cargarTablaEquipos();
        generarCodigoAutomatico();
    }

    private void configurarVentana() {
        setSize(ANCHO_VENTANA, ALTO_VENTANA);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setBackground(COLOR_FONDO);
    }

    // ==================== LÓGICA DE REGISTRO (antes RegistrarEquipo) ====================
    private String prefijoPorTipo(String tipo) {
        if (tipo == null) return "OT";
        switch (tipo.trim().toLowerCase()) {
            case "laptop":      return "LAP";
            case "proyector":   return "PRO";
            case "kit arduino": return "KIT";
            default:            return "OT";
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
        String tipo = (String) boxTipo.getSelectedItem();
        if (tipo == null || tipo.trim().isEmpty()) {
            txtCodigo.setText("");
            return;
        }
        txtCodigo.setText(calcularSiguienteCodigo(tipo));
    }

    private void registrarEquipo() {
        String codigo = txtCodigo.getText().trim().toUpperCase();
        String tipo = (String) boxTipo.getSelectedItem();
        String descripcion = txtDescripcion.getText().trim();

        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Debes ingresar un código para el equipo.",
                    "Campo vacío", JOptionPane.WARNING_MESSAGE);
            txtCodigo.requestFocus();
            return;
        }
        if (tipo == null || tipo.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Debes seleccionar un tipo de equipo.",
                    "Campo vacío", JOptionPane.WARNING_MESSAGE);
            boxTipo.requestFocus();
            return;
        }
        if (descripcion.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Debes ingresar una descripción para el equipo.",
                    "Campo vacío", JOptionPane.WARNING_MESSAGE);
            txtDescripcion.requestFocus();
            return;
        }
        if (EquipoCSV.existeCodigo(codigo)) {
            JOptionPane.showMessageDialog(this,
                    "Ya existe un equipo con el código \"" + codigo + "\".\nIngresa un código distinto.",
                    "Código duplicado", JOptionPane.ERROR_MESSAGE);
            txtCodigo.requestFocus();
            txtCodigo.selectAll();
            return;
        }

        Equipo nuevo = new Equipo(codigo, tipo, descripcion, "Disponible");
        if (EquipoCSV.guardarEquipo(nuevo)) {
            JOptionPane.showMessageDialog(this,
                    "Equipo registrado correctamente.\nQueda marcado como Disponible.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            txtDescripcion.setText("");
            boxTipo.setSelectedIndex(0);
            generarCodigoAutomatico();
            cargarTablaEquipos();
            txtDescripcion.requestFocus();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el equipo. Revisa la consola para más detalles.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== LÓGICA DE INVENTARIO ====================
    private void cargarTablaEquipos() {
        DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();
        modelo.setRowCount(0);
        for (Equipo eq : EquipoCSV.listarEquipos()) {
            modelo.addRow(new Object[]{
                eq.getCodigo(), eq.getTipo(), eq.getDescripcion(), eq.getEstado()
            });
        }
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

        // --- Formulario de registro integrado ---
        JPanel panelRegistro = crearPanelRegistro();

        // --- Botones de inventario ---
        jButton1 = crearBoton("Mantenimiento", COLOR_BTN_MANT, this::jButton1ActionPerformed);
        jButton2 = crearBoton("Disponible",    COLOR_BTN_DISP, this::jButton2ActionPerformed);
        jButton3 = crearBoton("Retroceder",    COLOR_BTN_BACK, this::jButton3ActionPerformed);

        JPanel filaBotones = new JPanel(new GridLayout(1, 2, GAP, 0));
        filaBotones.setBackground(COLOR_FONDO);
        filaBotones.add(jButton1);
        filaBotones.add(jButton2);

        JPanel filaBack = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        filaBack.setBackground(COLOR_FONDO);
        jButton3.setPreferredSize(new Dimension(160, 40));
        filaBack.add(jButton3);

        JPanel panelAcciones = new JPanel(new GridLayout(2, 1, 0, GAP));
        panelAcciones.setBackground(COLOR_FONDO);
        panelAcciones.add(filaBotones);
        panelAcciones.add(filaBack);

        // --- Panel central: formulario arriba, tabla en medio, acciones abajo ---
        JPanel panelCentro = new JPanel(new BorderLayout(0, GAP));
        panelCentro.setBackground(COLOR_FONDO);
        panelCentro.setBorder(new EmptyBorder(GAP, PADDING, PADDING, PADDING));
        panelCentro.add(panelRegistro, BorderLayout.NORTH);
        panelCentro.add(jScrollPane1, BorderLayout.CENTER);
        panelCentro.add(panelAcciones, BorderLayout.SOUTH);

        // --- Contenedor raíz ---
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(COLOR_FONDO);
        raiz.add(jPanel1, BorderLayout.NORTH);
        raiz.add(panelCentro, BorderLayout.CENTER);

        setContentPane(raiz);
    }

    /** Panel de registro de equipo (integrado). */
    private JPanel crearPanelRegistro() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(COLOR_TARJETA);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 222), 1, true),
                new EmptyBorder(PADDING, PADDING, PADDING, PADDING)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        // Fila 0: Código
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(crearEtiqueta("CÓDIGO:"), gbc);

        txtCodigo = crearCampo();
        txtCodigo.setEditable(false);
        txtCodigo.setFocusable(false);
        txtCodigo.setBackground(new Color(240, 244, 242));
        gbc.gridx = 1; gbc.gridy = 0; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(txtCodigo, gbc);

        // Fila 1: Tipo
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        panel.add(crearEtiqueta("TIPO:"), gbc);

        boxTipo = new JComboBox<>(new String[]{"Laptop", "Proyector", "Kit Arduino", "Otro"});
        boxTipo.setFont(FUENTE_CAMPO);
        boxTipo.setBackground(Color.WHITE);
        boxTipo.addActionListener(e -> generarCodigoAutomatico());
        gbc.gridx = 1; gbc.gridy = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(boxTipo, gbc);

        // Fila 2: Descripción
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        panel.add(crearEtiqueta("DESCRIPCIÓN:"), gbc);

        txtDescripcion = crearCampo();
        gbc.gridx = 1; gbc.gridy = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(txtDescripcion, gbc);

        // Fila 3: Botón registrar
        btnRegistrar = crearBoton("AGREGAR EQUIPO", COLOR_BTN_REG, e -> registrarEquipo());
        btnRegistrar.setPreferredSize(new Dimension(180, 40));
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 0;
        panel.add(btnRegistrar, gbc);

        return panel;
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FUENTE_ETIQUETA);
        lbl.setForeground(new Color(90, 90, 90));
        return lbl;
    }

    private JTextField crearCampo() {
        JTextField campo = new JTextField();
        campo.setFont(FUENTE_CAMPO);
        campo.setForeground(COLOR_TEXTO);
        campo.setBackground(Color.WHITE);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 222), 1, true),
                new EmptyBorder(6, 8, 6, 8)));
        return campo;
    }

    /** Cabecera verde con título. */
    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(COLOR_PRIMARIO);
        cabecera.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
        cabecera.setPreferredSize(new Dimension(ANCHO_VENTANA, 70));

        jLabel1 = new JLabel("Gestión de Inventario y Registro de Equipos");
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
        boton.setPreferredSize(new Dimension(180, 40));
        boton.addActionListener(accion);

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
        java.awt.EventQueue.invokeLater(() -> new GestionInventario().setVisible(true));
    }
}