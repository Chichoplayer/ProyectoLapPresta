package com.mycompany.lappresta;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class RegistrarEquipo extends javax.swing.JFrame {

    private static final Color COLOR_PRIMARIO    = new Color(50, 139, 97);
    private static final Color COLOR_BTN_HOVER   = new Color(38, 108, 75);
    private static final Color COLOR_FONDO       = new Color(245, 247, 246);
    private static final Color COLOR_TARJETA     = new Color(252, 252, 252);
    private static final Color COLOR_TEXTO       = new Color(40, 40, 40);
    private static final Color COLOR_ETIQUETA    = new Color(90, 90, 90);
    private static final Color COLOR_BORDE       = new Color(220, 226, 222);
    private static final Color COLOR_BTN_MANT    = new Color(232, 163, 61);
    private static final Color COLOR_BTN_DISP    = new Color(46, 158, 91);
    private static final Color COLOR_BTN_PRESTAR = new Color(52, 120, 196);
    private static final Color COLOR_FILA_PAR    = new Color(250, 252, 251);
    private static final Color COLOR_FILA_IMPAR  = Color.WHITE;
    private static final Color COLOR_SELECCION   = new Color(206, 232, 218);

    private static final int ANCHO_VENTANA = 980;
    private static final int ALTO_VENTANA  = 620;
    private static final int GAP           = 12;
    private static final int PADDING       = 18;

    private static final Font FUENTE_TITULO   = new Font("Segoe UI", Font.BOLD, 26);
    private static final Font FUENTE_ETIQUETA = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FUENTE_CAMPO    = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FUENTE_BOTON    = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FUENTE_TABLA    = new Font("Segoe UI", Font.PLAIN, 13);

    private JTextField LblCodigo;
    private JComboBox<String> BoxTipo;
    private JTextField LblDescripcion;
    private JButton BtnRegistrarEquipo;
    private JButton BtnRetroceder;
    private JTable jTable1;

    public RegistrarEquipo() {
        initComponents();
        configurarVentana();
        cargarTipos();
        generarCodigoAutomatico();
        cargarTablaEquipos();
    }

    private void configurarVentana() {
        setTitle("Registrar Equipos");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(ANCHO_VENTANA, ALTO_VENTANA);
        setMinimumSize(new Dimension(860, 540));
        setResizable(true);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_FONDO);
    }

    private void cargarTipos() {
        BoxTipo.removeAllItems();
        BoxTipo.addItem("Laptop");
        BoxTipo.addItem("Proyector");
        BoxTipo.addItem("Kit Arduino");
        BoxTipo.addItem("Otro");
    }

    private void initComponents() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(COLOR_FONDO);
        raiz.add(crearCabecera(), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(GAP, 0));
        centro.setBackground(COLOR_FONDO);
        centro.setBorder(new EmptyBorder(GAP, PADDING, PADDING, PADDING));
        centro.add(crearFormulario(), BorderLayout.WEST);
        centro.add(crearPanelTabla(), BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);

        setContentPane(raiz);
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(COLOR_PRIMARIO);
        cabecera.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
        cabecera.setPreferredSize(new Dimension(ANCHO_VENTANA, 64));

        JLabel titulo = new JLabel("Registrar Equipos");
        titulo.setFont(FUENTE_TITULO);
        titulo.setForeground(Color.WHITE);

        BtnRetroceder = crearBotonSecundario("RETROCEDER", e -> {
            new Aplicacion().setVisible(true);
            this.dispose();
        });
        cabecera.add(titulo, BorderLayout.WEST);
        cabecera.add(BtnRetroceder, BorderLayout.EAST);
        return cabecera;
    }

    private JPanel crearFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(COLOR_TARJETA);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(PADDING, PADDING, PADDING, PADDING)));
        form.setPreferredSize(new Dimension(340, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        LblCodigo = new JTextField();
        LblCodigo.setEditable(false);
        LblCodigo.setFocusable(false);
        estilizarCampo(LblCodigo);
        LblCodigo.setBackground(new Color(240, 244, 242));

        BoxTipo = new JComboBox<>();
        estilizarCombo(BoxTipo);
        BoxTipo.addActionListener(e -> generarCodigoAutomatico());

        LblDescripcion = new JTextField();
        estilizarCampo(LblDescripcion);

        BtnRegistrarEquipo = crearBoton("AGREGAR EQUIPO", COLOR_PRIMARIO, COLOR_BTN_HOVER,
                this::BtnRegistrarEquipoActionPerformed);

        int y = 0;
        agregarCampo(form, gbc, "CÓDIGO",      LblCodigo,      y++);
        agregarCampo(form, gbc, "TIPO",        BoxTipo,        y++);
        agregarCampo(form, gbc, "DESCRIPCIÓN", LblDescripcion, y++);

        gbc.gridy = y * 2;
        gbc.insets = new Insets(18, 4, 4, 4);
        form.add(BtnRegistrarEquipo, gbc);

        gbc.gridy = y * 2 + 1;
        gbc.weighty = 1.0;
        form.add(Box.createVerticalGlue(), gbc);
        return form;
    }

    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout(0, GAP));
        panel.setBackground(COLOR_FONDO);

        jTable1 = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Código", "Tipo", "Descripción", "Estado"}
        ) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        estilizarTabla(jTable1);
        jTable1.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) prestarEquipoSeleccionado();
            }
        });

        JScrollPane scroll = new JScrollPane(jTable1);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1, true));

        JButton btnPrestar = crearBoton("PRESTAR", COLOR_BTN_PRESTAR, COLOR_BTN_PRESTAR.darker(),
                e -> prestarEquipoSeleccionado());
        JButton btnMant = crearBoton("MANTENIMIENTO", COLOR_BTN_MANT, COLOR_BTN_MANT.darker(),
                e -> cambiarEstadoEquipoSeleccionado("Mantenimiento"));
        JButton btnDisp = crearBoton("DISPONIBLE", COLOR_BTN_DISP, COLOR_BTN_DISP.darker(),
                e -> cambiarEstadoEquipoSeleccionado("Disponible"));

        JPanel filaBotones = new JPanel(new GridLayout(1, 3, GAP, 0));
        filaBotones.setBackground(COLOR_FONDO);
        filaBotones.add(btnPrestar);
        filaBotones.add(btnMant);
        filaBotones.add(btnDisp);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(filaBotones, BorderLayout.SOUTH);
        return panel;
    }

    private void agregarCampo(JPanel form, GridBagConstraints gbc,
                              String etiqueta, JComponent campo, int fila) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(FUENTE_ETIQUETA);
        lbl.setForeground(COLOR_ETIQUETA);
        gbc.gridy = fila * 2;
        gbc.weighty = 0;
        form.add(lbl, gbc);
        gbc.gridy = fila * 2 + 1;
        form.add(campo, gbc);
    }

    private void estilizarCampo(JTextField campo) {
        campo.setFont(FUENTE_CAMPO);
        campo.setForeground(COLOR_TEXTO);
        campo.setBackground(Color.WHITE);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(8, 10, 8, 10)));
    }

    private void estilizarCombo(JComboBox<String> combo) {
        combo.setFont(FUENTE_CAMPO);
        combo.setForeground(COLOR_TEXTO);
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1, true));
    }

    private JButton crearBotonSecundario(String texto, ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_BOTON);
        boton.setForeground(COLOR_PRIMARIO);
        boton.setBackground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(130, 34));
        boton.addActionListener(accion);
        return boton;
    }

    private JButton crearBoton(String texto, Color fondo, Color hover, ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_BOTON);
        boton.setForeground(Color.WHITE);
        boton.setBackground(fondo);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(140, 40));
        boton.addActionListener(accion);
        boton.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { boton.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e)  { boton.setBackground(fondo); }
        });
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
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabla.getTableHeader().setBackground(new Color(236, 245, 240));
        tabla.getTableHeader().setForeground(COLOR_PRIMARIO);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? COLOR_FILA_PAR : COLOR_FILA_IMPAR);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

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
                try {
                    int num = Integer.parseInt(cod.substring(prefijo.length() + 1));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) { }
            }
        }
        return prefijo + "-" + (max + 1);
    }

    private void generarCodigoAutomatico() {
        String tipo = (String) BoxTipo.getSelectedItem();
        LblCodigo.setText(tipo == null ? "" : calcularSiguienteCodigo(tipo));
    }

    private void cargarTablaEquipos() {
        DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();
        modelo.setRowCount(0);
        for (Equipo eq : EquipoCSV.listarEquipos()) {
            modelo.addRow(new Object[]{eq.getCodigo(), eq.getTipo(), eq.getDescripcion(), eq.getEstado()});
        }
    }

    private void cambiarEstadoEquipoSeleccionado(String nuevoEstado) {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un equipo primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String codigo = jTable1.getValueAt(fila, 0).toString().trim();
        String estadoActual = jTable1.getValueAt(fila, 3).toString().trim();
        if ("Prestado".equalsIgnoreCase(estadoActual)) {
            JOptionPane.showMessageDialog(this, "Registra primero su devolución.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        java.util.List<Equipo> lista = EquipoCSV.listarEquipos();
        for (Equipo eq : lista) {
            if (eq.getCodigo().equalsIgnoreCase(codigo)) { eq.setEstado(nuevoEstado); break; }
        }
        if (EquipoCSV.actualizarLista(lista)) {
            cargarTablaEquipos();
        }
    }

    private void prestarEquipoSeleccionado() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un equipo primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String codigo = jTable1.getValueAt(fila, 0).toString().trim();
        String estado = jTable1.getValueAt(fila, 3).toString().trim();
        if (!"Disponible".equalsIgnoreCase(estado)) {
            JOptionPane.showMessageDialog(this, "El equipo no está Disponible.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new GestionPrestamosFrame(codigo, false).setVisible(true);
        this.dispose();
    }

    private void BtnRegistrarEquipoActionPerformed(java.awt.event.ActionEvent evt) {
        String codigo = LblCodigo.getText().trim().toUpperCase();
        String tipo = (String) BoxTipo.getSelectedItem();
        String descripcion = LblDescripcion.getText().trim();
        if (codigo.isEmpty() || descripcion.isEmpty() || EquipoCSV.existeCodigo(codigo)) {
            JOptionPane.showMessageDialog(this, "Verifica el código y la descripción.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (EquipoCSV.guardarEquipo(new Equipo(codigo, tipo, descripcion, "Disponible"))) {
            LblDescripcion.setText("");
            generarCodigoAutomatico();
            cargarTablaEquipos();
        }
    }

    public static void main(String args[]) {
        EventQueue.invokeLater(() -> new RegistrarEquipo().setVisible(true));
    }
}