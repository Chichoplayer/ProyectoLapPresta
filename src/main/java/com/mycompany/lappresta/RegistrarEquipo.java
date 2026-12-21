package com.mycompany.lappresta;

/**
 *
 * @author PERSONAL
 */
public class RegistrarEquipo extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(RegistrarEquipo.class.getName());

    /**
     * Creates new form RegistrarEquipo
     */
    public RegistrarEquipo() {
        setUndecorated(true);
        initComponents();
        
        // Aplicar estilos sin romper el diseñador
        aplicarEstilos();
        
        java.awt.Dimension screenSize = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        this.setLocation((screenSize.width - this.getWidth()) / 2, 0);
        
        // Cargar tipos de equipo
        BoxTipo.removeAllItems();
        BoxTipo.addItem("Laptop");
        BoxTipo.addItem("Proyector");
        BoxTipo.addItem("Kit Arduino");
        BoxTipo.addItem("Otro");
        
        // El código no se escribe a mano: se genera automáticamente
        LblCodigo.setEditable(false);
        LblCodigo.setFocusable(false);
        
        // Generar el primer código según el tipo seleccionado
        generarCodigoAutomatico();
    }

    /** Aplica estilos a los componentes ya creados por el diseñador. */
    private void aplicarEstilos() {
        getContentPane().setBackground(new java.awt.Color(245, 247, 246));
        
        // Cabecera
        jPanel1.setBackground(new java.awt.Color(50, 139, 97));
        LabPresta1.setForeground(java.awt.Color.WHITE);
        BtnRetroceder.setBackground(java.awt.Color.WHITE);
        BtnRetroceder.setForeground(new java.awt.Color(50, 139, 97));
        BtnRetroceder.setFocusPainted(false);
        BtnRetroceder.setBorderPainted(false);
        BtnRetroceder.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        
        // Panel formulario
        jPanel3.setBackground(java.awt.Color.WHITE);
        jPanel3.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 226, 222), 1, true),
                new javax.swing.border.EmptyBorder(14, 14, 14, 14)));
        
        // Etiquetas
        estilizarEtiqueta(jLabel1);
        estilizarEtiqueta(jLabel2);
        estilizarEtiqueta(jLabel3);
        
        // Campos
        estilizarCampo(LblCodigo);
        estilizarCampo(LblDescripcion);
        LblCodigo.setBackground(new java.awt.Color(240, 244, 242)); // fondo distinto para solo lectura
        BoxTipo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        BoxTipo.setBackground(java.awt.Color.WHITE);
        
        // Botón
        BtnRegistrarEquipo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        BtnRegistrarEquipo.setForeground(java.awt.Color.WHITE);
        BtnRegistrarEquipo.setBackground(new java.awt.Color(50, 139, 97));
        BtnRegistrarEquipo.setFocusPainted(false);
        BtnRegistrarEquipo.setBorderPainted(false);
        BtnRegistrarEquipo.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void estilizarEtiqueta(javax.swing.JLabel lbl) {
        lbl.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        lbl.setForeground(new java.awt.Color(90, 90, 90));
    }

    private void estilizarCampo(javax.swing.JTextField campo) {
        campo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        campo.setForeground(new java.awt.Color(40, 40, 40));
        campo.setBackground(java.awt.Color.WHITE);
        campo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 226, 222), 1, true),
                new javax.swing.border.EmptyBorder(8, 10, 8, 10)));
    }

    /** Devuelve el prefijo del código según el tipo de equipo. */
    private String prefijoPorTipo(String tipo) {
        if (tipo == null) return "OT";
        switch (tipo.trim().toLowerCase()) {
            case "laptop":       return "LAP";
            case "proyector":    return "PRO";
            case "kit arduino":  return "KIT";
            default:             return "OT";
        }
    }

    /**
     * Calcula el siguiente código para el tipo seleccionado.
     * Ejemplo: si existen LAP-1, LAP-2 y LAP-3 → devuelve LAP-4.
     */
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

    /** Actualiza el campo CÓDIGO con el siguiente código disponible. */
    private void generarCodigoAutomatico() {
        String tipo = (String) BoxTipo.getSelectedItem();
        if (tipo == null || tipo.trim().isEmpty()) {
            LblCodigo.setText("");
            return;
        }
        LblCodigo.setText(calcularSiguienteCodigo(tipo));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        LabPresta1 = new javax.swing.JLabel();
        BtnRetroceder = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        BtnRegistrarEquipo = new javax.swing.JButton();
        LblCodigo = new javax.swing.JTextField();
        BoxTipo = new javax.swing.JComboBox<>();
        LblDescripcion = new javax.swing.JTextField();

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 549, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 496, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(50, 139, 97));

        LabPresta1.setFont(new java.awt.Font("Segoe UI Variable", 1, 36)); // NOI18N
        LabPresta1.setForeground(new java.awt.Color(255, 255, 255));
        LabPresta1.setText("Registrar Equipos");
        LabPresta1.setToolTipText("");

        BtnRetroceder.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        BtnRetroceder.setForeground(new java.awt.Color(50, 139, 97));
        BtnRetroceder.setText("RETROCEDER");
        BtnRetroceder.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        BtnRetroceder.addActionListener(this::BtnRetrocederActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LabPresta1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 126, Short.MAX_VALUE)
                .addComponent(BtnRetroceder)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LabPresta1)
                    .addComponent(BtnRetroceder))
                .addContainerGap(25, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(252, 252, 252));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel1.setText("CÓDIGO:");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel2.setText("TIPO:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel3.setText("DESCRIPCIÓN:");

        BtnRegistrarEquipo.setBackground(new java.awt.Color(50, 139, 97));
        BtnRegistrarEquipo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        BtnRegistrarEquipo.setForeground(new java.awt.Color(255, 255, 255));
        BtnRegistrarEquipo.setText("AGREGAR EQUIPO");
        BtnRegistrarEquipo.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        BtnRegistrarEquipo.addActionListener(this::BtnRegistrarEquipoActionPerformed);

        LblCodigo.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        LblCodigo.addActionListener(this::LblCodigoActionPerformed);

        BoxTipo.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        BoxTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        BoxTipo.addActionListener(this::BoxTipoActionPerformed);

        LblDescripcion.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        LblDescripcion.addActionListener(this::LblDescripcionActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(BtnRegistrarEquipo)
                .addGap(14, 14, 14))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(LblDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(BoxTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(LblCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(LblCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(BoxTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(LblDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 39, Short.MAX_VALUE)
                .addComponent(BtnRegistrarEquipo)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>                        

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
            LblDescripcion.setText("");
            BoxTipo.setSelectedIndex(0);
            // Recalcular el siguiente código automáticamente
            generarCodigoAutomatico();
            LblDescripcion.requestFocus();
        } else {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el equipo. Revisa la consola para más detalles.",
                    "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }                              
    }                                                  

    private void LblCodigoActionPerformed(java.awt.event.ActionEvent evt) {                                          
        // No se usa: el código es de solo lectura
    }                                         

    private void BoxTipoActionPerformed(java.awt.event.ActionEvent evt) {                                        
        // Al cambiar el tipo, recalcular el código automático
        generarCodigoAutomatico();
    }                                       

    private void LblDescripcionActionPerformed(java.awt.event.ActionEvent evt) {                                               
        // TODO add your handling code here:
    }                                              

    /**
     * @param args the command line arguments
     */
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

    // Variables declaration - do not modify                     
    private javax.swing.JComboBox<String> BoxTipo;
    private javax.swing.JButton BtnRegistrarEquipo;
    private javax.swing.JButton BtnRetroceder;
    private javax.swing.JLabel LabPresta1;
    private javax.swing.JTextField LblCodigo;
    private javax.swing.JTextField LblDescripcion;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    // End of variables declaration                   
}