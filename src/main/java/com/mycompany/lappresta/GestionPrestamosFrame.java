package com.mycompany.lappresta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GestionPrestamosFrame extends javax.swing.JFrame {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Logger logger = Logger.getLogger(GestionPrestamosFrame.class.getName());

    // Componentes
    private JComboBox<String> CmbUsuario;
    private JComboBox<String> CmbEquipo;
    private JTextField txtFechaPrestamo;
    private JTextField txtFechaLimite;
    private JTable tblPrestamos;
    private DefaultTableModel modeloTabla;
    private JButton BtnRegistrarPrestamo;
    private JButton BtnRegistrarDevolucion;
    private JButton Retroceder;

    public GestionPrestamosFrame() {
        initComponents();
        configurarEventos();
        txtFechaLimite.setEditable(false);
        txtFechaPrestamo.setText(LocalDate.now().format(FMT));
        cargarCombos();
        actualizarTablaPrestamos();
        calcularFechaLimiteVista();
    }

    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("Gestión de Préstamos");
        setMinimumSize(new Dimension(900, 600));
        setPreferredSize(new Dimension(1100, 700));

        // ---- Cabecera ----
        JPanel jPanel2 = new JPanel(new BorderLayout());
        jPanel2.setBackground(new Color(0, 204, 51));
        jPanel2.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel jLabel1 = new JLabel("Registrar Préstamo", SwingConstants.CENTER);
        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 24));
        jLabel1.setForeground(Color.WHITE);
        jPanel2.add(jLabel1, BorderLayout.CENTER);

        // ---- Formulario (izquierda) ----
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel jLabel2 = new JLabel("Usuario Registrado");
        JLabel jLabel3 = new JLabel("Equipo disponible");
        JLabel jLabel4 = new JLabel("Fecha de Préstamo");
        JLabel jLabel5 = new JLabel("Fecha Límite");

        CmbUsuario = new JComboBox<>();
        CmbEquipo = new JComboBox<>();
        txtFechaPrestamo = new JTextField();
        txtFechaLimite = new JTextField();

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 1; formPanel.add(jLabel2, gbc);
        gbc.gridy = ++y; formPanel.add(CmbUsuario, gbc);
        gbc.gridy = ++y; formPanel.add(jLabel3, gbc);
        gbc.gridy = ++y; formPanel.add(CmbEquipo, gbc);
        gbc.gridy = ++y; formPanel.add(jLabel4, gbc);
        gbc.gridy = ++y; formPanel.add(txtFechaPrestamo, gbc);
        gbc.gridy = ++y; formPanel.add(jLabel5, gbc);
        gbc.gridy = ++y; formPanel.add(txtFechaLimite, gbc);

        // ---- Tabla (derecha) ----
        modeloTabla = new DefaultTableModel(
                new Object[][]{},
                new String[]{"ID Préstamo", "Usuario", "Equipo", "Fecha", "Estado"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblPrestamos = new JTable(modeloTabla);
        tblPrestamos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPrestamos.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblPrestamos.setFillsViewportHeight(true);
        tblPrestamos.getColumnModel().getColumn(0).setPreferredWidth(90);
        tblPrestamos.getColumnModel().getColumn(1).setPreferredWidth(120);
        tblPrestamos.getColumnModel().getColumn(2).setPreferredWidth(90);
        tblPrestamos.getColumnModel().getColumn(3).setPreferredWidth(100);
        tblPrestamos.getColumnModel().getColumn(4).setPreferredWidth(180);

        JScrollPane jScrollPane1 = new JScrollPane(tblPrestamos);

        // ---- Panel central: formulario + tabla ----
        JPanel centro = new JPanel(new GridBagLayout());
        GridBagConstraints c2 = new GridBagConstraints();
        c2.insets = new Insets(6, 6, 6, 6);
        c2.fill = GridBagConstraints.BOTH;
        c2.gridx = 0; c2.gridy = 0;
        c2.weightx = 0.0; c2.weighty = 1.0;
        centro.add(formPanel, c2);

        c2.gridx = 1; c2.weightx = 1.0;
        centro.add(jScrollPane1, c2);

        // ---- Botonera inferior ----
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        BtnRegistrarPrestamo = new JButton("Generar Préstamo");
        BtnRegistrarDevolucion = new JButton("Registrar Devolución");
        Retroceder = new JButton("Retroceder");

        BtnRegistrarPrestamo.setFont(new Font("Dialog", Font.BOLD, 12));
        BtnRegistrarDevolucion.setFont(new Font("Dialog", Font.BOLD, 12));
        Retroceder.setFont(new Font("Dialog", Font.BOLD, 12));

        botones.add(Retroceder);
        botones.add(BtnRegistrarPrestamo);
        botones.add(BtnRegistrarDevolucion);

        // ---- Layout raíz ----
        JPanel raiz = new JPanel(new BorderLayout(10, 10));
        raiz.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        raiz.add(jPanel2, BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(botones, BorderLayout.SOUTH);

        setContentPane(raiz);
        pack();
        setLocationRelativeTo(null);
    }

    private void configurarEventos() {
        CmbUsuario.addActionListener(e -> calcularFechaLimiteVista());
        txtFechaPrestamo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                calcularFechaLimiteVista();
            }
        });

        BtnRegistrarPrestamo.addActionListener(this::registrarPrestamo);
        BtnRegistrarDevolucion.addActionListener(this::registrarDevolucion);
        Retroceder.addActionListener(this::retroceder);
    }

    // ---------- Lógica de negocio ----------

    private void cargarCombos() {
        CmbUsuario.removeAllItems();
        for (Usuario u : UsuarioCSV.listarUsuarios()) {
            CmbUsuario.addItem(u.getCedula() + " - " + u.getNombre() + " (" + u.getTipo() + ")");
        }

        CmbEquipo.removeAllItems();
        for (Equipo eq : EquipoCSV.listarEquipos()) {
            if ("Disponible".equalsIgnoreCase(eq.getEstado())) {
                CmbEquipo.addItem(eq.getCodigo() + " - " + eq.getTipo() + " (" + eq.getDescripcion() + ")");
            }
        }
    }

    private void actualizarTablaPrestamos() {
        modeloTabla.setRowCount(0);
        LocalDate hoy = LocalDate.now();

        for (Prestamo p : PrestamoCSV.listarPrestamos()) {
            String dev = p.getFechaDevolucion() == null ? "" : p.getFechaDevolucion().trim();
            String estado;

            if (dev.isEmpty()) {
                estado = "Activo";
                try {
                    LocalDate limite = LocalDate.parse(p.getFechaLimite().trim(), FMT);
                    if (hoy.isAfter(limite)) estado = "Vencido";
                } catch (DateTimeParseException ignored) { }
            } else {
                estado = "Devuelto (" + dev + ")";
                try {
                    LocalDate limite = LocalDate.parse(p.getFechaLimite().trim(), FMT);
                    LocalDate fDev = LocalDate.parse(dev, FMT);
                    if (fDev.isAfter(limite)) estado = "Devuelto con atraso (" + dev + ")";
                } catch (DateTimeParseException ignored) { }
            }

            modeloTabla.addRow(new Object[]{
                    p.getId(), p.getCedulaUsuario(), p.getCodigoEquipo(),
                    p.getFechaPrestamo(), estado
            });
        }
        tblPrestamos.clearSelection();
    }

    private Usuario obtenerUsuarioActual() {
        if (CmbUsuario.getSelectedItem() == null) return null;
        String cedula = CmbUsuario.getSelectedItem().toString().split(" - ")[0].trim();
        for (Usuario u : UsuarioCSV.listarUsuarios()) {
            if (u.getCedula().equalsIgnoreCase(cedula)) return u;
        }
        return null;
    }

    private int diasPorTipoUsuario(Usuario u) {
        if (u != null && "Docente".equalsIgnoreCase(u.getTipo().trim())) return 3;
        return 1;
    }

    private void calcularFechaLimiteVista() {
        Usuario u = obtenerUsuarioActual();
        String textoFecha = txtFechaPrestamo.getText().trim();
        if (u == null || textoFecha.isEmpty()) {
            txtFechaLimite.setText("");
            return;
        }
        try {
            LocalDate fPrestamo = LocalDate.parse(textoFecha, FMT);
            LocalDate fLimite = fPrestamo.plusDays(diasPorTipoUsuario(u));
            txtFechaLimite.setText(fLimite.format(FMT));
        } catch (DateTimeParseException ex) {
            txtFechaLimite.setText("");
        }
    }

    private void registrarPrestamo(java.awt.event.ActionEvent evt) {
        Usuario usuarioSel = obtenerUsuarioActual();
        if (usuarioSel == null) {
            JOptionPane.showMessageDialog(this, "No hay usuarios registrados seleccionados.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (CmbEquipo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "No hay equipos disponibles para prestar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String textoFecha = txtFechaPrestamo.getText().trim();
        if (textoFecha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debes ingresar la fecha de préstamo (dd/MM/yyyy).",
                    "Campo vacío", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate fechaPrestamo;
        try {
            fechaPrestamo = LocalDate.parse(textoFecha, FMT);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Escribe una fecha válida con formato dd/MM/yyyy (ej. 22/11/2026).",
                    "Fecha inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String codigoEquipo = CmbEquipo.getSelectedItem().toString().split(" - ")[0].trim();

        Equipo equipoElegido = null;
        for (Equipo eq : EquipoCSV.listarEquipos()) {
            if (eq.getCodigo().equalsIgnoreCase(codigoEquipo)) { equipoElegido = eq; break; }
        }
        if (equipoElegido == null || !"Disponible".equalsIgnoreCase(equipoElegido.getEstado())) {
            JOptionPane.showMessageDialog(this, "Solo se pueden prestar equipos en estado Disponible.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            cargarCombos();
            return;
        }

        LocalDate fechaLimite = fechaPrestamo.plusDays(diasPorTipoUsuario(usuarioSel));
        String fechaLimiteStr = fechaLimite.format(FMT);
        txtFechaLimite.setText(fechaLimiteStr);

        String idPrestamo = generarSiguienteId();

        Prestamo nuevo = new Prestamo(
                idPrestamo, codigoEquipo, usuarioSel.getCedula(),
                fechaPrestamo.format(FMT), fechaLimiteStr, ""
        );

        if (PrestamoCSV.guardarPrestamo(nuevo)) {
            List<Equipo> equipos = EquipoCSV.listarEquipos();
            for (Equipo eq : equipos) {
                if (eq.getCodigo().equalsIgnoreCase(codigoEquipo)) {
                    eq.setEstado("Prestado");
                    break;
                }
            }
            EquipoCSV.actualizarLista(equipos);

            JOptionPane.showMessageDialog(this,
                    "Préstamo " + idPrestamo + " registrado. Fecha límite: " + fechaLimiteStr,
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);

            cargarCombos();
            actualizarTablaPrestamos();
            calcularFechaLimiteVista();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo guardar el préstamo.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String generarSiguienteId() {
        int max = 0;
        for (Prestamo p : PrestamoCSV.listarPrestamos()) {
            try {
                String num = p.getId().replaceAll("[^0-9]", "");
                if (!num.isEmpty()) max = Math.max(max, Integer.parseInt(num));
            } catch (NumberFormatException ignored) { }
        }
        return String.format("PR-%03d", max + 1);
    }

    private void registrarDevolucion(java.awt.event.ActionEvent evt) {
        int fila = tblPrestamos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un préstamo activo de la tabla para devolver.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idPrestamo = tblPrestamos.getValueAt(fila, 0).toString();
        String codigoEquipo = tblPrestamos.getValueAt(fila, 2).toString();
        String estadoActual = tblPrestamos.getValueAt(fila, 4).toString();

        if (!"Activo".equalsIgnoreCase(estadoActual) && !"Vencido".equalsIgnoreCase(estadoActual)) {
            JOptionPane.showMessageDialog(this, "Este préstamo ya fue devuelto anteriormente.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        LocalDate hoy = LocalDate.now();
        String fechaDevolucion = hoy.format(FMT);

        List<Prestamo> listaPrestamos = PrestamoCSV.listarPrestamos();
        for (Prestamo p : listaPrestamos) {
            if (p.getId().equalsIgnoreCase(idPrestamo)) {
                p.setFechaDevolucion(fechaDevolucion);
                break;
            }
        }
        PrestamoCSV.actualizarLista(listaPrestamos);

        List<Equipo> listaEquipos = EquipoCSV.listarEquipos();
        for (Equipo eq : listaEquipos) {
            if (eq.getCodigo().equalsIgnoreCase(codigoEquipo)) {
                eq.setEstado("Disponible");
                break;
            }
        }
        EquipoCSV.actualizarLista(listaEquipos);

        JOptionPane.showMessageDialog(this,
                "Devolución registrada con fecha " + fechaDevolucion +
                        ". Equipo " + codigoEquipo + " disponible nuevamente.",
                "Devolución Exitosa", JOptionPane.INFORMATION_MESSAGE);

        cargarCombos();
        actualizarTablaPrestamos();
        calcularFechaLimiteVista();
    }

    private void retroceder(java.awt.event.ActionEvent evt) {
        try {
            Aplicacion ventana1 = new Aplicacion();
            ventana1.setVisible(true);
            this.dispose();
        } catch (Exception ex) {
            logger.log(Level.SEVERE, "No se pudo abrir la ventana principal", ex);
            JOptionPane.showMessageDialog(this,
                    "No se pudo abrir la ventana principal: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String args[]) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ex) {
            logger.log(Level.SEVERE, null, ex);
        }

        EventQueue.invokeLater(() -> new GestionPrestamosFrame().setVisible(true));
    }
}