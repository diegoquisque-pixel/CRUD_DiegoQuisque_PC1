package main;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class VistaCRUD extends JFrame {

    //Componentes Visuales 
    private JTextField txtNombre, txtEmail;
    private JTable tblClientes;
    private DefaultTableModel modeloTabla;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar;

    /**
     * Constructor de la clase. Configura la ventana inicial.
     */
    public VistaCRUD() {
        setTitle("Sistema CRUD - SAUL");
        setSize(800, 600);
        setLocationRelativeTo(null); // Centrar en pantalla
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initComponents();   // Inicializar componentes
        organizarLayout();  // Organizar diseño
        cargarDatos();      // Cargar datos iniciales desde MySQL
    }

    /**
     * Crea e inicializa los componentes Swing (Botones, Tablas, Campos).
     */
    private void initComponents() {
        txtNombre = new JTextField(20);
        txtEmail = new JTextField(20);
        
        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");

        // Configuración de la Tabla
        String[] columnas = {"ID", "Nombre", "Email"};
        modeloTabla = new DefaultTableModel(columnas, 0);
        tblClientes = new JTable(modeloTabla);
        tblClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Solo una fila a la vez

        // Evento: Al hacer clic en la tabla, llenar los campos de texto
        tblClientes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int fila = tblClientes.getSelectedRow();
                if (fila != -1) {
                    txtNombre.setText(modeloTabla.getValueAt(fila, 1).toString());
                    txtEmail.setText(modeloTabla.getValueAt(fila, 2).toString());
                }
            }
        });

        // Asignación de acciones a los botones 
        btnGuardar.addActionListener(e -> guardarCliente());
        btnActualizar.addActionListener(e -> actualizarCliente());
        btnEliminar.addActionListener(e -> eliminarCliente());
        btnLimpiar.addActionListener(e -> limpiarCampos());
    }

    /**
     * Define la estructura visual usando Layout Managers.
     */
    private void organizarLayout() {
        setLayout(new BorderLayout(10, 10)); // Espaciado de 10px

        // --- Panel Superior ---
        JPanel panelForm = new JPanel(new GridLayout(3, 2, 10, 10));
        panelForm.setBorder(BorderFactory.createTitledBorder("Gestión de Clientes"));
        
        panelForm.add(new JLabel("Nombre:"));
        panelForm.add(txtNombre);
        panelForm.add(new JLabel("Email:"));
        panelForm.add(txtEmail);
        
        // Panel interno para alinear botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);
        
        panelForm.add(new JLabel("Acciones:"));
        panelForm.add(panelBotones);

        add(panelForm, BorderLayout.NORTH);

        // --- Panel Central ---
        JScrollPane scrollPane = new JScrollPane(tblClientes);
        add(scrollPane, BorderLayout.CENTER);
    }

    // ================= LÓGICA CRUD =================

    /**
     * Inserta un nuevo registro en la base de datos.
     */
    private void guardarCliente() {
        String nombre = txtNombre.getText().trim();
        String email = txtEmail.getText().trim();

        // Validación Condicional
        if (nombre.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Complete todos los campos.");
            return;
        }

        String sql = "INSERT INTO clientes (nombre, email) VALUES (?, ?)";

        try (Connection conn = conexion.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, nombre);
            pst.setString(2, email);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "✅ Guardado exitosamente.");
            limpiarCampos();
            cargarDatos(); // Refrescar tabla

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
        }
    }

    /**
     * Usa bucle WHILE para recorrer el ResultSet.
     */
    public void cargarDatos() {
    String sql = "SELECT * FROM clientes";
    modeloTabla.setRowCount(0); // Limpiar tabla

    try (Connection conn = conexion.getConnection();
         Statement st = conn.createStatement();
         ResultSet rs = st.executeQuery(sql)) {

        while (rs.next()) {
            Object[] fila = new Object[3];
            fila[0] = rs.getInt("id");
            fila[1] = rs.getString("nombre");
            fila[2] = rs.getString("email");
            modeloTabla.addRow(fila);
        }

    } catch (SQLException ex) {
        // ESTO IMPRIME EL ERROR 
        ex.printStackTrace(); 
        JOptionPane.showMessageDialog(this, "Error al cargar datos:\n" + ex.getMessage());
    }
}

    /**
     * Modifica un registro existente.
     */
    private void actualizarCliente() {
        int fila = tblClientes.getSelectedRow();
        
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Seleccione una fila para actualizar.");
            return;
        }

        int id = (int) modeloTabla.getValueAt(fila, 0);
        String nombre = txtNombre.getText().trim();
        String email = txtEmail.getText().trim();

        if (nombre.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Los campos no pueden estar vacíos.");
            return;
        }

        String sql = "UPDATE clientes SET nombre = ?, email = ? WHERE id = ?";

        try (Connection conn = conexion.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, nombre);
            pst.setString(2, email);
            pst.setInt(3, id);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "✅ Actualizado correctamente.");
            limpiarCampos();
            cargarDatos();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
        }
    }

    /**
     *  Elimina un registro con confirmación.
     */
    private void eliminarCliente() {
        int fila = tblClientes.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Seleccione una fila para eliminar.");
            return;
        }

        int id = (int) modeloTabla.getValueAt(fila, 0);

        // Confirmación Do-While
        int confirmacion = JOptionPane.showConfirmDialog(this, 
            "¿Está seguro de eliminar este registro?", "Confirmar", JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM clientes WHERE id = ?";

            try (Connection conn = conexion.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql)) {

                pst.setInt(1, id);
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "🗑️ Eliminado correctamente.");
                limpiarCampos();
                cargarDatos();

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        }
    }

    /**
     *Limpia los campos de texto.
     */
    private void limpiarCampos() {
        txtNombre.setText("");
        txtEmail.setText("");
        txtNombre.requestFocus();
    }
}