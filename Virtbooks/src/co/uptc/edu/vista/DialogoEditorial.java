package co.uptc.edu.vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import co.uptc.edu.Modelo.Editorial;
import co.uptc.edu.Service.LogicaVirtbooks;

public class DialogoEditorial extends JDialog {
    private JTextField txtNombre;
    private JButton btnGuardar, btnEditar, btnEliminar, btnLimpiar;
    private JTable tablaEditoriales;
    private DefaultTableModel modeloTabla;

    private LogicaVirtbooks servicio;
    private Editorial editorialCreada;
    private Integer idEditorialSeleccionada = null;

    public DialogoEditorial(Frame padre, LogicaVirtbooks servicio) {
        super(padre, "Gestión de Editoriales", true);
        this.servicio = servicio;
        setSize(480, 390);
        setLocationRelativeTo(padre);
        setResizable(false);
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(panelPrincipal);
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), " Datos de la Editorial ",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        txtNombre = new JTextField(20);
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Nombre Editorial:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelFormulario.add(txtNombre, gbc);
        panelPrincipal.add(panelFormulario, BorderLayout.NORTH);
        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), " Editoriales Registradas ",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12)));

        String[] columnas = {"ID", "Nombre de Editorial"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaEditoriales = new JTable(modeloTabla);
        tablaEditoriales.setRowHeight(22);
        tablaEditoriales.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablaEditoriales.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaEditoriales.getColumnModel().getColumn(0).setPreferredWidth(50);
        tablaEditoriales.getColumnModel().getColumn(0).setMaxWidth(70);
        panelTabla.add(new JScrollPane(tablaEditoriales), BorderLayout.CENTER);
        panelPrincipal.add(panelTabla, BorderLayout.CENTER);
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btnLimpiar = estilizarBoton("Limpiar");
        btnGuardar = estilizarBoton("Guardar");
        btnEditar = estilizarBoton("Editar");
        btnEliminar = estilizarBoton("Eliminar");
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
        actualizarTabla();
        getRootPane().setDefaultButton(btnGuardar);
        btnGuardar.addActionListener(e -> guardarEditorial());
        btnEditar.addActionListener(e -> editarEditorial());
        btnEliminar.addActionListener(e -> eliminarEditorial());
        btnLimpiar.addActionListener(e -> limpiarCampos());

        tablaEditoriales.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cargarEditorialSeleccionada();
            }
        });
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

    private void actualizarTabla() {
        modeloTabla.setRowCount(0);
        for (Editorial ed : servicio.getListaEditoriales()) {
            modeloTabla.addRow(new Object[]{
                ed.getIdEditorial(),
                ed.getNombreEditorial()
            });
        }
    }

    private void cargarEditorialSeleccionada() {
        int fila = tablaEditoriales.getSelectedRow();
        if (fila != -1) {
            idEditorialSeleccionada = Integer.parseInt(modeloTabla.getValueAt(fila, 0).toString());
            txtNombre.setText(modeloTabla.getValueAt(fila, 1).toString());
        }
    }

    private void guardarEditorial() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre de la editorial no puede estar vacío.",
                    "Error de Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (nombre.contains(",")) {
            JOptionPane.showMessageDialog(this,
                    "El nombre de la editorial no puede contener comas (,).",
                    "Error de Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean yaExiste = servicio.getListaEditoriales().stream()
                .anyMatch(ed -> ed.getNombreEditorial().equalsIgnoreCase(nombre));
        if (yaExiste) {
            JOptionPane.showMessageDialog(this,
                    "Ya existe una editorial registrada con ese nombre.",
                    "Editorial Duplicada", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            editorialCreada = servicio.registrarEditorial(nombre);
            JOptionPane.showMessageDialog(this,
                    "Editorial registrada con éxito (ID: " + editorialCreada.getIdEditorial() + ").",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            actualizarTabla();
            limpiarCampos();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarEditorial() {
        if (idEditorialSeleccionada == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una editorial de la tabla para editar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty() || nombre.contains(",")) {
            JOptionPane.showMessageDialog(this,
                    "El nombre no puede estar vacío ni contener comas (,).",
                    "Error de Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean yaExiste = servicio.getListaEditoriales().stream()
                .anyMatch(ed -> ed.getIdEditorial() != idEditorialSeleccionada
                        && ed.getNombreEditorial().equalsIgnoreCase(nombre));
        if (yaExiste) {
            JOptionPane.showMessageDialog(this,
                    "Ya existe otra editorial con ese nombre.",
                    "Editorial Duplicada", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            JOptionPane.showMessageDialog(this, "Conecta aquí servicio.editarEditorial(id, nombre).");
            actualizarTabla();
            limpiarCampos();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarEditorial() {
        if (idEditorialSeleccionada == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una editorial de la tabla para eliminar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar la editorial seleccionada (ID: " + idEditorialSeleccionada + ")?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                JOptionPane.showMessageDialog(this, "Conecta aquí servicio.eliminarEditorial(id).");
                actualizarTabla();
                limpiarCampos();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarCampos() {
        idEditorialSeleccionada = null;
        txtNombre.setText("");
        tablaEditoriales.clearSelection();
    }

    public Editorial getEditorialCreada() {
        return editorialCreada;
    }
}
