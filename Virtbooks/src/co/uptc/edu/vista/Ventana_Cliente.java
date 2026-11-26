package co.uptc.edu.vista;

import co.uptc.edu.Modelo.Cliente;
import co.uptc.edu.Service.LogicaVirtbooks;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;

public class Ventana_Cliente extends JFrame {
    private static final long serialVersionUID = 1L;
    private LogicaVirtbooks controlador;
    private JTextField txtTipoDocumento;
    private JTextField txtDocumento;
    private JTextField txtNombre;
    private JTextField txtDireccion;
    private JTextField txtCorreo;
    private JTextField txtTelefono;
    private JComboBox<Cliente.TipoCliente> cbxTipoCliente;
    private JButton btnGuardar;
    private JButton btnLimpiar;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;

    public Ventana_Cliente(LogicaVirtbooks controlador) {
        this.controlador = controlador;
        setTitle("Gestión de Clientes - VIRTBOOKS");
        setSize(780, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel panelContenido = new JPanel(new BorderLayout(10, 10));
        panelContenido.setBorder(new EmptyBorder(12, 12, 12, 12));
        add(panelContenido, BorderLayout.CENTER);

        panelContenido.add(crearPanelFormulario(), BorderLayout.NORTH);
        panelContenido.add(crearPanelTabla(), BorderLayout.CENTER);
        actualizarTabla();
    }

    private JPanel crearPanelFormulario() {
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), " Ingreso de Datos del Cliente ",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtTipoDocumento = new JTextField(15);
        txtDocumento = new JTextField(15);
        txtNombre = new JTextField(15);
        txtDireccion = new JTextField(15);
        txtCorreo = new JTextField(15);
        txtTelefono = new JTextField(15);

        cbxTipoCliente = new JComboBox<>();
        cbxTipoCliente.addItem(Cliente.TipoCliente.Regular);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panelForm.add(crearEtiqueta("Tipo Doc. (CC, CE, TI):"), gbc);
        gbc.gridx = 1;
        panelForm.add(txtTipoDocumento, gbc);
        gbc.gridx = 2;
        panelForm.add(crearEtiqueta("Número Documento:"), gbc);
        gbc.gridx = 3;
        panelForm.add(txtDocumento, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        panelForm.add(crearEtiqueta("Nombre Completo:"), gbc);
        gbc.gridx = 1;
        panelForm.add(txtNombre, gbc);
        gbc.gridx = 2;
        panelForm.add(crearEtiqueta("Dirección:"), gbc);
        gbc.gridx = 3;
        panelForm.add(txtDireccion, gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        panelForm.add(crearEtiqueta("Correo Electrónico:"), gbc);
        gbc.gridx = 1;
        panelForm.add(txtCorreo, gbc);
        gbc.gridx = 2;
        panelForm.add(crearEtiqueta("Teléfono:"), gbc);
        gbc.gridx = 3;
        panelForm.add(txtTelefono, gbc);
        gbc.gridx = 0;
        gbc.gridy = 3;
        panelForm.add(crearEtiqueta("Tipo de Cliente:"), gbc);
        gbc.gridx = 1;
        panelForm.add(cbxTipoCliente, gbc);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        btnGuardar = estilizarBoton("Guardar Cliente");
        btnEditar = estilizarBoton("Editar Cliente");
        btnEliminar = estilizarBoton("Eliminar Cliente");
        btnLimpiar = estilizarBoton("Limpiar Campos");

        btnGuardar.addActionListener((ActionEvent e) -> guardarCliente());
        btnEditar.addActionListener((ActionEvent e) -> editarCliente());
        btnEliminar.addActionListener((ActionEvent e) -> eliminarCliente());
        btnLimpiar.addActionListener((ActionEvent e) -> limpiarCampos());

        panelBotones.add(btnGuardar);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 4;
        panelForm.add(panelBotones, gbc);

        return panelForm;
    }

    private JPanel crearPanelTabla() {
        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), " Clientes Registrados ",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12)));

        String[] columnas = {
                "Tipo Cliente", "Tipo Doc.", "Documento", "Nombre", "Dirección", "Correo", "Teléfono"
        };
        modeloTabla = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaClientes = new JTable(modeloTabla);
        tablaClientes.setRowHeight(22);
        tablaClientes.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablaClientes.getTableHeader().setReorderingAllowed(false);
        tablaClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        DefaultTableCellRenderer renderNegrilla = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setFont(new Font("SansSerif", Font.BOLD, 12));
                return c;
            }
        };
        tablaClientes.getColumnModel().getColumn(2).setCellRenderer(renderNegrilla);
        tablaClientes.getColumnModel().getColumn(3).setCellRenderer(renderNegrilla);

        tablaClientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tablaClientes.getSelectedRow();
                if (fila >= 0) {
                    cbxTipoCliente.setSelectedItem(tablaClientes.getValueAt(fila, 0));
                    txtTipoDocumento.setText(tablaClientes.getValueAt(fila, 1).toString());
                    txtDocumento.setText(tablaClientes.getValueAt(fila, 2).toString());
                    txtNombre.setText(tablaClientes.getValueAt(fila, 3).toString());
                    txtDireccion.setText(tablaClientes.getValueAt(fila, 4).toString());
                    txtCorreo.setText(tablaClientes.getValueAt(fila, 5).toString());
                    txtTelefono.setText(tablaClientes.getValueAt(fila, 6).toString());
                }
            }
        });

        panelTabla.add(new JScrollPane(tablaClientes), BorderLayout.CENTER);
        return panelTabla;
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        return lbl;
    }

    private JButton estilizarBoton(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(new Color(230, 230, 230));
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                new EmptyBorder(6, 12, 6, 12)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void guardarCliente() {
        try {
            Cliente.TipoCliente tipoCliente = (Cliente.TipoCliente) cbxTipoCliente.getSelectedItem();
            String tipoDoc = txtTipoDocumento.getText().trim();
            String nombre = txtNombre.getText().trim();
            String direccion = txtDireccion.getText().trim();
            String correo = txtCorreo.getText().trim();
            int documento = Integer.parseInt(txtDocumento.getText().trim());
            Long telefono = Long.parseLong(txtTelefono.getText().trim());

            controlador.registrarCliente(tipoCliente, tipoDoc, documento, nombre, direccion, correo, telefono);
            actualizarTabla();
            limpiarCampos();
            JOptionPane.showMessageDialog(this, "Cliente guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El documento y el teléfono deben ser valores numéricos válidos.",
                    "Error de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error de Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editarCliente() {
        try {
            String correo = txtCorreo.getText().trim();
            if (correo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Por favor seleccione un cliente de la tabla.",
                        "Correo Requerido", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Cliente.TipoCliente tipoCliente = (Cliente.TipoCliente) cbxTipoCliente.getSelectedItem();
            int documento = Integer.parseInt(txtDocumento.getText().trim());
            Long telefono = Long.parseLong(txtTelefono.getText().trim());

            controlador.editarCliente(tipoCliente, txtTipoDocumento.getText().trim(),
                    documento, txtNombre.getText().trim(), txtDireccion.getText().trim(), correo, telefono);
            actualizarTabla();
            limpiarCampos();
            JOptionPane.showMessageDialog(this, "Cliente actualizado exitosamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El Documento y el Teléfono deben ser números válidos.",
                    "Error de entrada", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error de edición", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eliminarCliente() {
        String correo = txtCorreo.getText().trim();
        if (correo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor seleccione en la tabla el cliente que desea eliminar.",
                    "Correo Requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(
                this, "¿Está seguro de que desea eliminar al cliente con correo " + correo + "?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                controlador.eliminarCliente(correo);
                actualizarTabla();
                limpiarCampos();
                JOptionPane.showMessageDialog(this, "Cliente eliminado exitosamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al eliminar", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void actualizarTabla() {
        modeloTabla.setRowCount(0);
        for (Cliente c : controlador.getListaClientes()) {
            modeloTabla.addRow(new Object[]{
                    c.getTipoCliente(),
                    c.getTipoDocumento(),
                    c.getDocumento(),
                    c.getNombre(),
                    c.getDireccion(),
                    c.getCorreo(),
                    c.getTelefono()
            });
        }
    }

    private void limpiarCampos() {
        txtTipoDocumento.setText("");
        txtDocumento.setText("");
        txtNombre.setText("");
        txtDireccion.setText("");
        txtCorreo.setText("");
        txtTelefono.setText("");
        cbxTipoCliente.setSelectedIndex(0);
        tablaClientes.clearSelection();
    }
}