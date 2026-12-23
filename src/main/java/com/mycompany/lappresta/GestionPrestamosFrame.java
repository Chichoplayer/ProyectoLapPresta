package com.mycompany.lappresta;

import java.awt.*;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class GestionPrestamosFrame extends javax.swing.JFrame {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Logger logger = Logger.getLogger(GestionPrestamosFrame.class.getName());

    private static final Color COLOR_PRIMARIO     = new Color(50, 139, 97);
    private static final Color COLOR_FONDO        = new Color(245, 247, 246);
    private static final Color COLOR_TARJETA      = new Color(252, 252, 252);
    private static final Color COLOR_TEXTO        = new Color(40, 40, 40);
    private static final Color COLOR_ETIQUETA     = new Color(90, 90, 90);
    private static final Color COLOR_BTN_PRESTAMO = new Color(50, 139, 97);
    private static final Color COLOR_BTN_DEVOL    = new Color(232, 163, 61);
    private static final Color COLOR_BTN_BACK     = new Color(107, 114, 128);
    private static final Color COLOR_BTN_TEXTO    = Color.WHITE;
    private static final Color COLOR_FILA_PAR     = new Color(250, 252, 251);
    private static final Color COLOR_FILA_IMPAR   = Color.WHITE;
    private static final Color COLOR_SELECCION    = new Color(206, 232, 218);
    private static final Color COLOR_BORDE        = new Color(220, 226, 222);

    private static final int ANCHO_VENTANA = 1020;
    private static final int ALTO_VENTANA  = 640;
    private static final int GAP           = 10;
    private static final int PADDING       = 14;

    private static final Font FUENTE_TITULO   = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font FUENTE_ETIQUETA = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FUENTE_CAMPO    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FUENTE_BOTON    = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FUENTE_TABLA    = new Font("Segoe UI", Font.PLAIN, 13);

    private final ServicioPrestamos servicioPrestamos = new ServicioPrestamos();
    private final String codigoEquipoPreseleccionado;

    private JTabbedPane pestanas;
    private JComboBox<String> CmbUsuario;
    private JComboBox<String> CmbEquipo;
    private JTextField txtFechaPrestamo;
    private JTextField txtFechaLimite;
    private JTextField txtFechaDevolucion;
    private JLabel lblAlertaBloqueo;
    private JTable tblPrestamos;
    private DefaultTableModel modeloTabla;

    private JTextField txtFechaReferenciaVencidos;
    private JLabel lblEstadoVencidos;
    private JTable tblVencidos;
    private DefaultTableModel modeloVencidos;

    private JButton BtnRegistrarPrestamo;
    private JButton BtnRegistrarDevolucion;
    private JButton Retroceder;

    public GestionPrestamosFrame() {
        this(null, false);
    }

    public GestionPrestamosFrame(String codigoEquipo) {
        this(codigoEquipo, false);
    }

    public GestionPrestamosFrame(String codigoEquipo, boolean abrirEnVencidos) {
        this.codigoEquipoPreseleccionado = codigoEquipo;
        initComponents();
        configurarEventos();
        txtFechaLimite.setEditable(false);
        String hoyStr = LocalDate.now().format(FMT);
        txtFechaPrestamo.setText(hoyStr);
        txtFechaReferenciaVencidos.setText(hoyStr);
        sincronizarCampoDevolucion();
        cargarCombos();
        actualizarTablaPrestamos();
        actualizarTablaVencidos();
        calcularFechaLimiteVista();
        actualizarEstadoBloqueoVista();
        if (abrirEnVencidos && pestanas.getTabCount() > 1) {
            pestanas.setSelectedIndex(1);
        }
    }

    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("Gestión de Préstamos");
        setSize(ANCHO_VENTANA, ALTO_VENTANA);
        setMinimumSize(new Dimension(880, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_FONDO);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(COLOR_PRIMARIO);
        cabecera.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
        cabecera.setPreferredSize(new Dimension(ANCHO_VENTANA, 64));

        JLabel titulo = new JLabel("Gestión de Préstamos", SwingConstants.CENTER);
        titulo.setFont(FUENTE_TITULO);
        titulo.setForeground(Color.WHITE);
        cabecera.add(titulo, BorderLayout.CENTER);

        pestanas = new JTabbedPane();
        pestanas.setFont(FUENTE_ETIQUETA);
        pestanas.addTab("Préstamos y Devoluciones", crearPanelPrestamos());
        pestanas.addTab("Préstamos Vencidos", crearPanelVencidos());

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(COLOR_FONDO);
        raiz.add(cabecera, BorderLayout.NORTH);
        raiz.add(pestanas, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private JPanel crearPanelPrestamos() {
        JPanel formPanel = crearPanelFormulario();
        formPanel.setPreferredSize(new Dimension(340, 0));

        modeloTabla = new DefaultTableModel(
                new Object[][]{},
                new String[]{"ID Préstamo", "Usuario", "Equipo", "Fecha", "Estado"}
        ) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tblPrestamos = new JTable(modeloTabla);
        estilizarTabla(tblPrestamos);
        JScrollPane scrollTabla = new JScrollPane(tblPrestamos);
        scrollTabla.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1, true));
        scrollTabla.getViewport().setBackground(COLOR_TARJETA);

        JPanel centro = new JPanel(new BorderLayout(GAP, 0));
        centro.setBackground(COLOR_FONDO);
        centro.setBorder(new EmptyBorder(GAP, PADDING, GAP, PADDING));
        centro.add(formPanel, BorderLayout.WEST);
        centro.add(scrollTabla, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, GAP));
        botones.setBackground(COLOR_FONDO);
        Retroceder             = crearBoton("Retroceder",           COLOR_BTN_BACK,     this::retroceder);
        BtnRegistrarPrestamo   = crearBoton("Generar Préstamo",     COLOR_BTN_PRESTAMO, this::registrarPrestamo);
        BtnRegistrarDevolucion = crearBoton("Registrar Devolución", COLOR_BTN_DEVOL,    this::registrarDevolucion);
        botones.add(Retroceder);
        botones.add(BtnRegistrarPrestamo);
        botones.add(BtnRegistrarDevolucion);

        JPanel tab = new JPanel(new BorderLayout());
        tab.setBackground(COLOR_FONDO);
        tab.add(centro, BorderLayout.CENTER);
        tab.add(botones, BorderLayout.SOUTH);
        return tab;
    }

    private JPanel crearPanelVencidos() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setBackground(COLOR_TARJETA);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(6, 10, 6, 10)));

        JLabel lblRef = new JLabel("Fecha de referencia (dd/MM/yyyy):");
        lblRef.setFont(FUENTE_ETIQUETA);
        txtFechaReferenciaVencidos = new JTextField(12);
        estilizarCampo(txtFechaReferenciaVencidos);

        JButton btnConsultar = crearBoton("Consultar Vencidos", COLOR_PRIMARIO, e -> actualizarTablaVencidos());
        lblEstadoVencidos = new JLabel("");
        lblEstadoVencidos.setFont(FUENTE_ETIQUETA);
        lblEstadoVencidos.setForeground(COLOR_TEXTO);

        top.add(lblRef);
        top.add(txtFechaReferenciaVencidos);
        top.add(btnConsultar);
        top.add(lblEstadoVencidos);

        modeloVencidos = new DefaultTableModel(
                new Object[][]{},
                new String[]{"Equipo", "Usuario", "Teléfono", "Días de atraso"}
        ) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tblVencidos = new JTable(modeloVencidos);
        estilizarTabla(tblVencidos);
        JScrollPane scroll = new JScrollPane(tblVencidos);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1, true));

        JButton btnRetrocederVencidos = crearBoton("Retroceder", COLOR_BTN_BACK, this::retroceder);
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, GAP));
        pie.setBackground(COLOR_FONDO);
        pie.add(btnRetrocederVencidos);

        JPanel tab = new JPanel(new BorderLayout(0, GAP));
        tab.setBackground(COLOR_FONDO);
        tab.setBorder(new EmptyBorder(GAP, PADDING, PADDING, PADDING));
        tab.add(top, BorderLayout.NORTH);
        tab.add(scroll, BorderLayout.CENTER);
        tab.add(pie, BorderLayout.SOUTH);
        return tab;
    }

    private JPanel crearPanelFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(COLOR_TARJETA);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(PADDING, PADDING, PADDING, PADDING)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        CmbUsuario         = new JComboBox<>();
        CmbEquipo          = new JComboBox<>();
        txtFechaPrestamo   = new JTextField();
        txtFechaLimite     = new JTextField();
        txtFechaDevolucion = new JTextField();
        lblAlertaBloqueo   = new JLabel("Estado: Habilitado");
        lblAlertaBloqueo.setFont(FUENTE_ETIQUETA);
        lblAlertaBloqueo.setForeground(COLOR_PRIMARIO);

        estilizarCampo(txtFechaPrestamo);
        estilizarCampo(txtFechaLimite);
        estilizarCampo(txtFechaDevolucion);
        estilizarCombo(CmbUsuario);
        estilizarCombo(CmbEquipo);

        int y = 0;
        agregarCampo(form, gbc, "Usuario Registrado",             CmbUsuario,         y++);
        agregarCampo(form, gbc, "Equipo disponible",              CmbEquipo,          y++);
        agregarCampo(form, gbc, "Fecha de Préstamo",              txtFechaPrestamo,   y++);
        agregarCampo(form, gbc, "Fecha Límite",                   txtFechaLimite,     y++);
        agregarCampo(form, gbc, "Fecha Devolución (al devolver)", txtFechaDevolucion, y++);

        gbc.gridy = y * 2;
        gbc.insets = new Insets(10, 4, 4, 4);
        form.add(lblAlertaBloqueo, gbc);

        gbc.gridy = y * 2 + 1;
        gbc.weighty = 1.0;
        form.add(Box.createVerticalGlue(), gbc);
        return form;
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
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(6, 8, 6, 8)));
        campo.setBackground(Color.WHITE);
    }

    private void estilizarCombo(JComboBox<String> combo) {
        combo.setFont(FUENTE_CAMPO);
        combo.setForeground(COLOR_TEXTO);
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1, true));
    }

    private JButton crearBoton(String texto, Color fondo, ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_BOTON);
        boton.setForeground(COLOR_BTN_TEXTO);
        boton.setBackground(fondo);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(190, 40));
        boton.addActionListener(accion);
        Color hover = fondo.darker();
        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { boton.setBackground(hover); }
            @Override public void mouseExited(java.awt.event.MouseEvent e) { boton.setBackground(fondo); }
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
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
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

    private void configurarEventos() {
        CmbUsuario.addActionListener(e -> {
            calcularFechaLimiteVista();
            actualizarEstadoBloqueoVista();
        });
        txtFechaPrestamo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusLost(java.awt.event.FocusEvent evt) {
                calcularFechaLimiteVista();
                actualizarEstadoBloqueoVista();
            }
        });
        tblPrestamos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                sincronizarCampoDevolucion();
            }
        });
    }

    private void sincronizarCampoDevolucion() {
        int fila = tblPrestamos.getSelectedRow();
        if (fila == -1) {
            txtFechaDevolucion.setText("");
            txtFechaDevolucion.setEditable(false);
            txtFechaDevolucion.setEnabled(false);
            return;
        }
        String estadoActual = tblPrestamos.getValueAt(fila, 4).toString().trim();
        boolean esDevolvible = "Activo".equalsIgnoreCase(estadoActual)
                || "Vencido".equalsIgnoreCase(estadoActual);
        if (!esDevolvible) {
            txtFechaDevolucion.setText("");
            txtFechaDevolucion.setEditable(false);
            txtFechaDevolucion.setEnabled(false);
            return;
        }
        txtFechaDevolucion.setEnabled(true);
        txtFechaDevolucion.setEditable(true);
        if (txtFechaDevolucion.getText().trim().isEmpty()) {
            txtFechaDevolucion.setText(LocalDate.now().format(FMT));
        }
    }

    private void cargarCombos() {
        CmbUsuario.removeAllItems();
        for (Usuario u : UsuarioCSV.listarUsuarios()) {
            CmbUsuario.addItem(u.getCedula() + " - " + u.getNombre() + " (" + u.getTipo() + ")");
        }
        CmbEquipo.removeAllItems();
        int indicePreseleccion = -1;
        int idx = 0;
        for (Equipo eq : EquipoCSV.listarEquipos()) {
            if ("Disponible".equalsIgnoreCase(eq.getEstado())) {
                CmbEquipo.addItem(eq.getCodigo() + " - " + eq.getTipo() + " (" + eq.getDescripcion() + ")");
                if (codigoEquipoPreseleccionado != null
                        && eq.getCodigo().equalsIgnoreCase(codigoEquipoPreseleccionado.trim())) {
                    indicePreseleccion = idx;
                }
                idx++;
            }
        }
        if (indicePreseleccion >= 0) {
            CmbEquipo.setSelectedIndex(indicePreseleccion);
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

    private void actualizarTablaVencidos() {
        modeloVencidos.setRowCount(0);
        LocalDate referencia;
        try {
            referencia = LocalDate.parse(txtFechaReferenciaVencidos.getText().trim(), FMT);
        } catch (DateTimeParseException ex) {
            lblEstadoVencidos.setText("Fecha inválida (dd/MM/yyyy)");
            return;
        }

        Map<String, Usuario> usuariosPorCedula = new HashMap<>();
        for (Usuario u : UsuarioCSV.listarUsuarios()) {
            usuariosPorCedula.put(u.getCedula().trim(), u);
        }

        List<FilaVencido> filas = new ArrayList<>();
        for (Prestamo p : PrestamoCSV.listarPrestamos()) {
            String dev = p.getFechaDevolucion() == null ? "" : p.getFechaDevolucion().trim();
            if (!dev.isEmpty()) {
                continue;
            }
            try {
                LocalDate limite = LocalDate.parse(p.getFechaLimite().trim(), FMT);
                long dias = ChronoUnit.DAYS.between(limite, referencia);
                if (dias > 0) {
                    Usuario u = usuariosPorCedula.get(p.getCedulaUsuario().trim());
                    String nombreUsuario = u != null ? u.getNombre() : p.getCedulaUsuario();
                    String telefono = u != null ? u.getTelefono() : "-";
                    filas.add(new FilaVencido(p.getCodigoEquipo(), nombreUsuario, telefono, dias));
                }
            } catch (DateTimeParseException ignored) { }
        }

        filas.sort(Comparator.comparingLong((FilaVencido f) -> f.diasAtraso).reversed());
        if (filas.isEmpty()) {
            lblEstadoVencidos.setText("No hay préstamos vencidos");
        } else {
            lblEstadoVencidos.setText("Vencidos encontrados: " + filas.size());
            for (FilaVencido f : filas) {
                modeloVencidos.addRow(new Object[]{f.equipo, f.usuario, f.telefono, f.diasAtraso});
            }
        }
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
            txtFechaLimite.setText(fPrestamo.plusDays(diasPorTipoUsuario(u)).format(FMT));
        } catch (DateTimeParseException ex) {
            txtFechaLimite.setText("");
        }
    }

    private void actualizarEstadoBloqueoVista() {
        Usuario u = obtenerUsuarioActual();
        if (u == null) {
            lblAlertaBloqueo.setText("Estado: Sin usuario");
            lblAlertaBloqueo.setForeground(COLOR_TEXTO);
            return;
        }
        LocalDate fecha;
        try {
            fecha = LocalDate.parse(txtFechaPrestamo.getText().trim(), FMT);
        } catch (DateTimeParseException ex) {
            fecha = LocalDate.now();
        }
        ServicioPrestamos.EstadoBloqueo estado =
                servicioPrestamos.evaluarBloqueo(u, PrestamoCSV.listarPrestamos(), fecha);
        if (estado.bloqueado()) {
            String fDisp = estado.fechaDesbloqueo() != null ? estado.fechaDesbloqueo().format(FMT) : "-";
            lblAlertaBloqueo.setText("BLOQUEADO hasta " + fDisp);
            lblAlertaBloqueo.setForeground(new Color(176, 36, 46));
        } else {
            lblAlertaBloqueo.setText("Estado: Habilitado");
            lblAlertaBloqueo.setForeground(COLOR_PRIMARIO);
        }
    }

    private void registrarPrestamo(java.awt.event.ActionEvent evt) {
        Usuario usuarioSel = obtenerUsuarioActual();
        if (usuarioSel == null || CmbEquipo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un usuario y un equipo disponible.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LocalDate fechaPrestamo;
        try {
            fechaPrestamo = LocalDate.parse(txtFechaPrestamo.getText().trim(), FMT);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Fecha inválida (dd/MM/yyyy).",
                    "Fecha inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ServicioPrestamos.EstadoBloqueo estadoBloqueo =
                servicioPrestamos.evaluarBloqueo(usuarioSel, PrestamoCSV.listarPrestamos(), fechaPrestamo);
        if (estadoBloqueo.bloqueado()) {
            String fechaDisp = estadoBloqueo.fechaDesbloqueo() != null
                    ? estadoBloqueo.fechaDesbloqueo().format(FMT) : "-";
            String motivo = estadoBloqueo.motivo() == null
                    ? "Usuario bloqueado por atrasos." : estadoBloqueo.motivo().trim();
            String mensaje = motivo.contains(fechaDisp)
                    ? motivo
                    : motivo + "\nPodrá volver a pedir desde: " + fechaDisp;
            JOptionPane.showMessageDialog(this, mensaje,
                    "Usuario bloqueado", JOptionPane.WARNING_MESSAGE);
            actualizarEstadoBloqueoVista();
            return;
        }

        String codigoEquipo = CmbEquipo.getSelectedItem().toString().split(" - ")[0].trim();
        Equipo equipoElegido = null;
        for (Equipo eq : EquipoCSV.listarEquipos()) {
            if (eq.getCodigo().equalsIgnoreCase(codigoEquipo)) { equipoElegido = eq; break; }
        }
        if (equipoElegido == null || !"Disponible".equalsIgnoreCase(equipoElegido.getEstado())) {
            JOptionPane.showMessageDialog(this, "Solo se pueden prestar equipos Disponibles.",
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
            actualizarTablaVencidos();
            sincronizarCampoDevolucion();
            calcularFechaLimiteVista();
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
            JOptionPane.showMessageDialog(this, "Selecciona un préstamo activo de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idPrestamo = tblPrestamos.getValueAt(fila, 0).toString();
        String codigoEquipo = tblPrestamos.getValueAt(fila, 2).toString();
        String estadoActual = tblPrestamos.getValueAt(fila, 4).toString();
        if (!"Activo".equalsIgnoreCase(estadoActual) && !"Vencido".equalsIgnoreCase(estadoActual)) {
            JOptionPane.showMessageDialog(this, "Este préstamo ya fue devuelto.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        LocalDate fechaDevolucion;
        try {
            fechaDevolucion = LocalDate.parse(txtFechaDevolucion.getText().trim(), FMT);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Fecha de devolución inválida (dd/MM/yyyy).",
                    "Fecha inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String fechaDevStr = fechaDevolucion.format(FMT);
        List<Prestamo> listaPrestamos = PrestamoCSV.listarPrestamos();
        for (Prestamo p : listaPrestamos) {
            if (p.getId().equalsIgnoreCase(idPrestamo)) {
                p.setFechaDevolucion(fechaDevStr);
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
                "Devolución registrada con fecha " + fechaDevStr + ".",
                "Devolución Exitosa", JOptionPane.INFORMATION_MESSAGE);
        cargarCombos();
        actualizarTablaPrestamos();
        actualizarTablaVencidos();
        sincronizarCampoDevolucion();
        actualizarEstadoBloqueoVista();
    }

    private void retroceder(java.awt.event.ActionEvent evt) {
        try {
            new Aplicacion().setVisible(true);
            this.dispose();
        } catch (Exception ex) {
            logger.log(Level.SEVERE, "No se pudo abrir la ventana principal", ex);
        }
    }

    private static final class FilaVencido {
        final String equipo;
        final String usuario;
        final String telefono;
        final long diasAtraso;

        FilaVencido(String equipo, String usuario, String telefono, long diasAtraso) {
            this.equipo = equipo;
            this.usuario = usuario;
            this.telefono = telefono;
            this.diasAtraso = diasAtraso;
        }
    }

    public static void main(String args[]) {
        EventQueue.invokeLater(() -> new GestionPrestamosFrame().setVisible(true));
    }
}