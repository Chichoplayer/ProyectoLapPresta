package com.mycompany.lappresta;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * @author PERSONAL
 */
public class RegistrarEquipo extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(RegistrarEquipo.class.getName());

    // ==================== PALETA (escalable) ====================
    private static final Color COLOR_PRIMARIO   = new Color(50, 139, 97);
    private static final Color COLOR_FONDO      = new Color(245, 247, 246);
    private static final Color COLOR_TARJETA    = new Color(252, 252, 252);
    private static final Color COLOR_TEXTO      = new Color(40, 40, 40);
    private static final Color COLOR_ETIQUETA   = new Color(90, 90, 90);
    private static final Color COLOR_BORDE      = new Color(220, 226, 222);
    private static final Color COLOR_BTN_TEXTO  = Color.WHITE;
    private static final Color COLOR_BTN_HOVER  = new Color(38, 108, 75);

    // ==================== DIMENSIONES / FUENTES ====================
    private static final int ANCHO_VENTANA = 520;
    private static final int ALTO_VENTANA  = 520;
    private static final int GAP           = 12;
    private static final int PADDING       = 18;

    private static final Font FUENTE_TITULO   = new Font("Segoe UI", Font.BOLD, 26);
    private static final Font FUENTE_ETIQUETA = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FUENTE_CAMPO    = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FUENTE_BOTON    = new Font("Segoe UI", Font.BOLD, 14);

    // ==================== TIPOS DE EQUIPO (escalable) ====================
    private static final String[] TIPOS_EQUIPO = {
        "Laptop", "Proyector", "Kit Arduino", "Otro"
    };

    // ==================== COMPONENTES ====================
    private JTextField LblCodigo;
    private JComboBox<String> BoxTipo;
    private JTextField LblDescripcion;
    private JButton BtnRegistrarEquipo;
    private JButton BtnRetroceder;

    // ==================== CONSTRUCTOR ====================
    public RegistrarEquipo() {
        setUndecorated(true);
        initComponents();
        configurarVentana();
        cargarTipos();
    }

    private void configurarVentana() {
        setSize(ANCHO_VENTANA, ALTO_VENTANA);
        setLocationRelativeTo(null);
        setBackground(COLOR_FONDO);
    }

    private void cargarTipos() {
        BoxTipo.removeAllItems();
        for (String t : TIPOS_EQUIPO) {
            BoxTipo.addItem(t);
        }
    }

    // ==================== CONSTRUCCIÓN DE UI ====================
    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setBackground(COLOR_FONDO);

        // ---- Cabecera ----
        JPanel cabecera = crearCabecera();

        // ---- Formulario ----
        JPanel formulario = crearFormulario();

        // ---- Layout raíz ----
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(COLOR_FONDO);
        raiz.add(cabecera, BorderLayout.NORTH);
        raiz.add(formulario, BorderLayout.CENTER);

        setContentPane(raiz);
    }

    /** Cabecera verde con título y botón Retroceder. */
    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(COLOR_PRIMARIO);
        cabecera.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
        cabecera.setPreferredSize(new Dimension(ANCHO_VENTANA, 64));

        JLabel titulo = new JLabel("Registrar Equipos");
        titulo.setFont(FUENTE_TITULO);
        titulo.setForeground(Color.WHITE);

        BtnRetroceder = crearBotonSecundario("RETROCEDER", this::BtnRetrocederActionPerformed);

        cabecera.add(titulo, BorderLayout.WEST);
        cabecera.add(BtnRetroceder, BorderLayout.EAST);

        // Arrastre de ventana desde la cabecera
        habilitarArrastre(cabecera);
        return cabecera;
    }

    /** Panel de formulario con los 3 campos + botón. */
    private JPanel crearFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(COLOR_TARJETA);
        form.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = 1;

        // Componentes
        LblCodigo      = new JTextField();
        BoxTipo        = new JComboBox<>();
        LblDescripcion = new JTextField();
        BtnRegistrarEquipo = crearBotonPrimario("AGREGAR EQUIPO", this::BtnRegistrarEquipoActionPerformed);

        estilizarCampo(LblCodigo);
        estilizarCampo(LblDescripcion);
        estilizarCombo(BoxTipo);

        // Agregar campos
        int y = 0;
        agregarCampo(form, gbc, "CÓDIGO:",      LblCodigo,      y++);
        agregarCampo(form, gbc, "TIPO:",        BoxTipo,        y++);
        agregarCampo(form, gbc, "DESCRIPCIÓN:", LblDescripcion, y++);

        // Botón al final
        gbc.gridy = y * 2;
        gbc.insets = new Insets(18, 4, 4, 4);
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 0;
        form.add(BtnRegistrarEquipo, gbc);

        // Espaciador para empujar todo arriba
        gbc.gridy = y * 2 + 1;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        form.add(Box.createVerticalGlue(), gbc);

        return form;
    }

    /** Añade una etiqueta + campo en la fila indicada. */
    private void agregarCampo(JPanel form, GridBagConstraints gbc,
                              String etiqueta, JComponent campo, int fila) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(FUENTE_ETIQUETA);
        lbl.setForeground(COLOR_ETIQUETA);

        gbc.gridy = fila * 2;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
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
        // Botón blanco con texto verde (para cabecera)
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_BOTON);
        boton.setForeground(COLOR_PRIMARIO);
        boton.setBackground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(130, 34));
        boton.addActionListener(accion);

        boton.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                boton.setBackground(new Color(236, 245, 240));
            }
            @Override public void mouseExited(MouseEvent e) {
                boton.setBackground(Color.WHITE);
            }
        });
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
        boton.setPreferredSize(new Dimension(190, 42));
        boton.addActionListener(accion);

        boton.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { boton.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e)  { boton.setBackground(fondo); }
        });
        return boton;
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

        // Validaciones
        if (codigo.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Debes ingresar un código para el equipo.",
                    "Campo vacío", javax.swing.JOptionPane.WARNING_MESSAGE);
            LblCodigo.requestFocus();
            return;
        }
        if (tipo == null || tipo.trim().isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Debes seleccionar un tipo de equipo.",
                    "Campo vacío", javax.swing.JOptionPane.WARNING_MESSAGE);
            BoxTipo.requestFocus();
            return;
        }

        if (descripcion.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Debes ingresar una descripción para el equipo.",
                    "Campo vacío", javax.swing.JOptionPane.WARNING_MESSAGE);
            LblDescripcion.requestFocus();
            return;
        }

        if (EquipoCSV.existeCodigo(codigo)) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Ya existe un equipo con el código \"" + codigo + "\".\nIngresa un código distinto.",
                    "Código duplicado", javax.swing.JOptionPane.ERROR_MESSAGE);
            LblCodigo.requestFocus();
            LblCodigo.selectAll();
            return;
        }

        // Crear y guardar
        Equipo nuevo = new Equipo(codigo, tipo, descripcion, "Disponible");
        boolean ok = EquipoCSV.guardarEquipo(nuevo);

        if (ok) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Equipo registrado correctamente.\nQueda marcado como Disponible.",
                    "Éxito", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            // Limpiar formulario
            LblCodigo.setText("");
            LblDescripcion.setText("");
            BoxTipo.setSelectedIndex(0);
            LblCodigo.requestFocus();
        } else {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el equipo. Revisa la consola para más detalles.",
                    "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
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