package com.mycompany.lappresta;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GestionPrestamosFrame extends javax.swing.JFrame {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Logger logger = Logger.getLogger(GestionPrestamosFrame.class.getName());

    // ==================== PALETA (escalable) ====================
    private static final Color COLOR_PRIMARIO      = new Color(50, 139, 97);
    private static final Color COLOR_FONDO         = new Color(245, 247, 246);
    private static final Color COLOR_TARJETA       = new Color(252, 252, 252);
    private static final Color COLOR_TEXTO         = new Color(40, 40, 40);
    private static final Color COLOR_ETIQUETA      = new Color(90, 90, 90);

    private static final Color COLOR_BTN_PRESTAMO  = new Color(50, 139, 97);   // verde
    private static final Color COLOR_BTN_DEVOL     = new Color(232, 163, 61);  // ámbar
    private static final Color COLOR_BTN_BACK      = new Color(107, 114, 128); // gris
    private static final Color COLOR_BTN_TEXTO     = Color.WHITE;

    private static final Color COLOR_FILA_PAR      = new Color(250, 252, 251);
    private static final Color COLOR_FILA_IMPAR    = Color.WHITE;
    private static final Color COLOR_SELECCION     = new Color(206, 232, 218);
    private static final Color COLOR_BORDE         = new Color(220, 226, 222);

    // ==================== DIMENSIONES / FUENTES ====================
    private static final int ANCHO_VENTANA = 960;
    private static final int ALTO_VENTANA  = 620;
    private static final int GAP           = 10;
    private static final int PADDING       = 14;

    private static final Font FUENTE_TITULO   = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font FUENTE_ETIQUETA = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FUENTE_CAMPO    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FUENTE_BOTON    = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FUENTE_TABLA    = new Font("Segoe UI", Font.PLAIN, 13);

    // ==================== COMPONENTES ====================
    private JComboBox<String> CmbUsuario;
    private JComboBox<String> CmbEquipo;
    private JTextField txtFechaPrestamo;
    private JTextField txtFechaLimite;
    private JTable tblPrestamos;
    private DefaultTableModel modeloTabla;
    private JButton BtnRegistrarPrestamo;
    private JButton BtnRegistrarDevolucion;
    private JButton Retroceder;

    // ==================== PRESELECCIÓN ====================
    /** Código de equipo a preseleccionar en el combo (puede ser null). */
    private final String codigoEquipoPreseleccionado;

    // ==================== CONSTRUCTORES ====================
    /** Constructor sin argumentos (flujo normal desde Aplicacion). */
    public GestionPrestamosFrame() {
        this(null);
    }

    /**
     * Constructor con código de equipo a preseleccionar.
     * @param codigoEquipo Código del equipo (ej. "LAP-1") o null.
     */
    public GestionPrestamosFrame(String codigoEquipo) {
        this.codigoEquipoPreseleccionado = codigoEquipo;
        initComponents();
        configurarEventos();
        txtFechaLimite.setEditable(false);
        txtFechaPrestamo.setText(LocalDate.now().format(FMT));
        cargarCombos();
        actualizarTablaPrestamos();
        calcularFechaLimiteVista();
    }

    // ==================== CONSTRUCCIÓN DE UI ====================
    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("Gestión de Préstamos");
        setSize(ANCHO_VENTANA, ALTO_VENTANA);
        setMinimumSize(new Dimension(820, 540));
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_FONDO);

        // ---- Cabecera ----
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(COLOR_PRIMARIO);
        cabecera.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
        cabecera.setPreferredSize(new Dimension(ANCHO_VENTANA, 64));

        JLabel titulo = new JLabel("Registrar Préstamo", SwingConstants.CENTER);
        titulo.setFont(FUENTE_TITULO);
        titulo.setForeground(Color.WHITE);
        cabecera.add(titulo, BorderLayout.CENTER);

        // ---- Formulario (izquierda) ----
        JPanel formPanel = crearPanelFormulario();
        formPanel.setPreferredSize(new Dimension(330, 0));

        // ---- Tabla (derecha) ----
        modeloTabla = new DefaultTableModel(
                new Object[][]{},
                new String[]{"ID Préstamo", "Usuario", "Equipo", "Fecha", "Estado"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblPrestamos = new JTable(modeloTabla);
        estilizarTabla(tblPrestamos);

        JScrollPane scrollTabla = new JScrollPane(tblPrestamos);
        scrollTabla.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1, true));
        scrollTabla.getViewport().setBackground(COLOR_TARJETA);

        // ---- Panel central: formulario + tabla ----
        JPanel centro = new JPanel(new BorderLayout(GAP, 0));
        centro.setBackground(COLOR_FONDO);
        centro.setBorder(new EmptyBorder(GAP, PADDING, GAP, PADDING));
        centro.add(formPanel, BorderLayout.WEST);
        centro.add(scrollTabla, BorderLayout.CENTER);

        // ---- Botonera inferior ----
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, GAP));
        botones.setBackground(COLOR_FONDO);

        BtnRegistrarPrestamo  = crearBoton("Generar Préstamo",     COLOR_BTN_PRESTAMO, this::registrarPrestamo);
        BtnRegistrarDevolucion = crearBoton("Registrar Devolución", COLOR_BTN_DEVOL,    this::registrarDevolucion);
        Retroceder            = crearBoton("Retroceder",           COLOR_BTN_BACK,      this::retroceder);

        botones.add(Retroceder);
        botones.add(BtnRegistrarPrestamo);
        botones.add(BtnRegistrarDevolucion);

        // ---- Layout raíz ----
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(COLOR_FONDO);
        raiz.add(cabecera, BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(botones, BorderLayout.SOUTH);

        setContentPane(raiz);
    }

    /** Construye el panel de formulario con campos estilizados. */
    private JPanel crearPanelFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(COLOR_TARJETA);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(PADDING, PADDING, PADDING, PADDING)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = 1;

        CmbUsuario      = new JComboBox<>();
        CmbEquipo       = new JComboBox<>();
        txtFechaPrestamo = new JTextField();
        txtFechaLimite   = new JTextField();

        estilizarCampo(txtFechaPrestamo);
        estilizarCampo(txtFechaLimite);
        estilizarCombo(CmbUsuario);
        estilizarCombo(CmbEquipo);

        int y = 0;
        agregarCampo(form, gbc, "Usuario Registrado",  CmbUsuario,       y++);
        agregarCampo(form, gbc, "Equipo disponible",   CmbEquipo,        y++);
        agregarCampo(form, gbc, "Fecha de Préstamo",   txtFechaPrestamo, y++);
        agregarCampo(form, gbc, "Fecha Límite",        txtFechaLimite,   y++);

        // Espaciador para empujar todo arriba
        gbc.gridy = y;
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

    /** Crea un botón estilizado reutilizable con hover. */
    private JButton crearBoton(String texto, Color fondo, ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_BOTON);
        boton.setForeground(COLOR_BTN_TEXTO);
        boton.setBackground(fondo);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(170, 40));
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
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tabla.setFillsViewportHeight(true);

        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabla.getTableHeader().setBackground(new Color(236, 245, 240));
        tabla.getTableHeader().setForeground(COLOR_PRIMARIO);
        tabla.getTableHeader().setReorderingAllowed(false);

        // Anchos preferidos (mismos del original)
        tabla.getColumnModel().getColumn(0).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(180);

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
    private void configurarEventos() {
        CmbUsuario.addActionListener(e -> calcularFechaLimiteVista());
        txtFechaPrestamo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                calcularFechaLimiteVista();
            }
        });
    }

    // ==================== LÓGICA DE NEGOCIO ====================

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