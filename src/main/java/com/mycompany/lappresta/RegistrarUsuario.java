package com.mycompany.lappresta;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class RegistrarUsuario extends javax.swing.JFrame {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final Color COLOR_PRIMARIO   = new Color(50, 139, 97);
    private static final Color COLOR_FONDO      = new Color(245, 247, 246);
    private static final Color COLOR_TARJETA    = new Color(252, 252, 252);
    private static final Color COLOR_TEXTO      = new Color(40, 40, 40);
    private static final Color COLOR_ETIQUETA   = new Color(90, 90, 90);
    private static final Color COLOR_BORDE      = new Color(220, 226, 222);
    private static final Color COLOR_BTN_TEXTO  = Color.WHITE;
    private static final Color COLOR_BTN_HOVER  = new Color(38, 108, 75);
    private static final Color COLOR_FILA_PAR   = new Color(250, 252, 251);
    private static final Color COLOR_FILA_IMPAR = Color.WHITE;
    private static final Color COLOR_SELECCION  = new Color(206, 232, 218);

    private static final int ANCHO_VENTANA = 980;
    private static final int ALTO_VENTANA  = 620;
    private static final int GAP           = 12;
    private static final int PADDING       = 18;

    private static final Font FUENTE_TITULO   = new Font("Segoe UI", Font.BOLD, 26);
    private static final Font FUENTE_ETIQUETA = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FUENTE_CAMPO    = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FUENTE_BOTON    = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FUENTE_TABLA    = new Font("Segoe UI", Font.PLAIN, 13);

    private static final String[] TIPOS_USUARIO = { "Docente", "Estudiante" };
    private final ServicioPrestamos servicioPrestamos = new ServicioPrestamos();

    private JTextField LblCedula;
    private JComboBox<String> BoxTipoUsuario;
    private JTextField LblNombres;
    private JTextField LblNumeroTelefono;
    private JButton BtnRegistrarUsuario;
    private JButton BtnRetroceder;
    private JButton BtnVerBloqueo;
    private JTextField TxtBuscar;
    private JTable tblUsuarios;

    public RegistrarUsuario() {
        initComponents();
        configurarVentana();
        cargarTipos();
        actualizarTablaUsuarios("");
    }

    private void configurarVentana() {
        setTitle("Registrar Usuarios");
        setSize(ANCHO_VENTANA, ALTO_VENTANA);
        setMinimumSize(new Dimension(860, 540));
        setLocationRelativeTo(null);
        setBackground(COLOR_FONDO);
    }

    private void cargarTipos() {
        BoxTipoUsuario.removeAllItems();
        for (String t : TIPOS_USUARIO) {
            BoxTipoUsuario.addItem(t);
        }
    }

    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setBackground(COLOR_FONDO);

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

        JLabel titulo = new JLabel("Registrar Usuarios");
        titulo.setFont(FUENTE_TITULO);
        titulo.setForeground(Color.WHITE);

        BtnRetroceder = crearBotonSecundario("RETROCEDER", this::BtnRetrocederActionPerformed);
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

        LblCedula           = new JTextField();
        BoxTipoUsuario      = new JComboBox<>();
        LblNombres          = new JTextField();
        LblNumeroTelefono   = new JTextField();
        BtnRegistrarUsuario = crearBotonPrimario("AGREGAR USUARIO", this::BtnRegistrarUsuarioActionPerformed);

        estilizarCampo(LblCedula);
        estilizarCampo(LblNombres);
        estilizarCampo(LblNumeroTelefono);
        estilizarCombo(BoxTipoUsuario);

        int y = 0;
        agregarCampo(form, gbc, "CÉDULA",             LblCedula,         y++);
        agregarCampo(form, gbc, "TIPO",               BoxTipoUsuario,    y++);
        agregarCampo(form, gbc, "NOMBRE COMPLETO",    LblNombres,        y++);
        agregarCampo(form, gbc, "NÚMERO DE TELÉFONO", LblNumeroTelefono, y++);

        gbc.gridy = y * 2;
        gbc.insets = new Insets(18, 4, 4, 4);
        form.add(BtnRegistrarUsuario, gbc);

        gbc.gridy = y * 2 + 1;
        gbc.weighty = 1.0;
        form.add(Box.createVerticalGlue(), gbc);
        return form;
    }

    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout(0, GAP));
        panel.setBackground(COLOR_FONDO);

        JPanel panelBuscar = new JPanel(new BorderLayout(0, 4));
        panelBuscar.setBackground(COLOR_FONDO);
        JLabel lblBuscar = new JLabel("BUSCAR USUARIO");
        lblBuscar.setFont(FUENTE_ETIQUETA);
        lblBuscar.setForeground(COLOR_ETIQUETA);
        TxtBuscar = new JTextField();
        estilizarCampo(TxtBuscar);
        TxtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override public void keyReleased(java.awt.event.KeyEvent evt) {
                actualizarTablaUsuarios(TxtBuscar.getText());
            }
        });
        panelBuscar.add(lblBuscar, BorderLayout.NORTH);
        panelBuscar.add(TxtBuscar, BorderLayout.CENTER);

        tblUsuarios = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Cédula", "Nombre", "Tipo", "Teléfono", "Estado"}
        ) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        estilizarTabla(tblUsuarios);
        JScrollPane scroll = new JScrollPane(tblUsuarios);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1, true));

        BtnVerBloqueo = crearBotonPrimario("VER DETALLE DE BLOQUEO", e -> mostrarDetalleBloqueo());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pie.setBackground(COLOR_FONDO);
        pie.add(BtnVerBloqueo);

        panel.add(panelBuscar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }

    private void mostrarDetalleBloqueo() {
        int fila = tblUsuarios.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un usuario en la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String cedula = tblUsuarios.getValueAt(fila, 0).toString();
        Usuario seleccionado = null;
        for (Usuario u : UsuarioCSV.listarUsuarios()) {
            if (u.getCedula().equalsIgnoreCase(cedula)) { seleccionado = u; break; }
        }
        if (seleccionado == null) return;

        ServicioPrestamos.EstadoBloqueo estado =
                servicioPrestamos.evaluarBloqueo(seleccionado, PrestamoCSV.listarPrestamos(), LocalDate.now());
        String mensaje = estado.bloqueado()
                ? "BLOQUEADO\nMotivo: " + estado.motivo()
                  + "\nPuede volver a pedir desde: " + estado.fechaDesbloqueo().format(FMT)
                : "HABILITADO\n" + estado.motivo();
        JOptionPane.showMessageDialog(this, mensaje, "Estado - " + seleccionado.getNombre(),
                estado.bloqueado() ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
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

    private JButton crearBotonPrimario(String texto, ActionListener accion) {
        return crearBoton(texto, COLOR_PRIMARIO, COLOR_BTN_HOVER, COLOR_BTN_TEXTO, accion);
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

    private JButton crearBoton(String texto, Color fondo, Color hover,
                               Color textoColor, ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_BOTON);
        boton.setForeground(textoColor);
        boton.setBackground(fondo);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(240, 40));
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

    private void BtnRetrocederActionPerformed(java.awt.event.ActionEvent evt) {
        new Aplicacion().setVisible(true);
        this.dispose();
    }

    private void BtnRegistrarUsuarioActionPerformed(java.awt.event.ActionEvent evt) {
        String cedula = LblCedula.getText().trim();
        String tipo = (String) BoxTipoUsuario.getSelectedItem();
        String nombre = LblNombres.getText().trim();
        String telefono = LblNumeroTelefono.getText().trim();

        if (cedula.isEmpty() || !cedula.matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "La cédula debe tener 10 dígitos.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (nombre.isEmpty() || telefono.isEmpty() || !telefono.matches("09\\d{8}")) {
            JOptionPane.showMessageDialog(this, "Ingresa nombre y teléfono válido (09XXXXXXXX).",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (UsuarioCSV.existeCedula(cedula)) {
            JOptionPane.showMessageDialog(this, "Ya existe un usuario con esa cédula.",
                    "Duplicado", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (UsuarioCSV.guardarUsuario(new Usuario(cedula, nombre, tipo, telefono))) {
            LblCedula.setText("");
            LblNombres.setText("");
            LblNumeroTelefono.setText("");
            actualizarTablaUsuarios("");
        }
    }

    private void actualizarTablaUsuarios(String criterio) {
        DefaultTableModel modelo = (DefaultTableModel) tblUsuarios.getModel();
        modelo.setRowCount(0);
        List<Prestamo> prestamos = PrestamoCSV.listarPrestamos();
        LocalDate hoy = LocalDate.now();
        for (Usuario u : UsuarioCSV.buscarUsuarios(criterio)) {
            ServicioPrestamos.EstadoBloqueo estado = servicioPrestamos.evaluarBloqueo(u, prestamos, hoy);
            String estadoTxt = estado.bloqueado()
                    ? "Bloqueado (" + estado.fechaDesbloqueo().format(FMT) + ")"
                    : "Habilitado";
            modelo.addRow(new Object[]{u.getCedula(), u.getNombre(), u.getTipo(), u.getTelefono(), estadoTxt});
        }
    }

    public static void main(String args[]) {
        EventQueue.invokeLater(() -> new RegistrarUsuario().setVisible(true));
    }
}