package co.uptc.edu.vista;


import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import co.uptc.edu.Modelo.Categoria;
import co.uptc.edu.Service.LogicaVirtbooks;

public class DialogoCategoria extends JDialog {
    private JTextField txtNombre;
    private JButton btnGuardar, btnEditar, btnEliminar, btnLimpiar;
    private JTable tablaCategorias;
    private DefaultTableModel modeloTabla;

    private LogicaVirtbooks servicio;
    private Categoria categoriaCreada;
    private Integer idCategoriaSeleccionada = null;

    public DialogoCategoria(Frame padre, LogicaVirtbooks servicio) {
        super(padre, "Gestión de Categorías", true);
        this.servicio = servicio;
        setSize(480, 390);
        setLocationRelativeTo(padre);
        setResizable(false);

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(panelPrincipal);
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), " Datos de la Categoría ",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        txtNombre = new JTextField(20);
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Nombre Categoría:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelFormulario.add(txtNombre, gbc);
        panelPrincipal.add(panelFormulario, BorderLayout.NORTH);
        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), " Categorías Registradas ",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12)));
        String[] columnas = {"ID", "Nombre de Categoría"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaCategorias = new JTable(modeloTabla);
        tablaCategorias.setRowHeight(22);
        tablaCategorias.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablaCategorias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCategorias.getColumnModel().getColumn(0).setPreferredWidth(50);
        tablaCategorias.getColumnModel().getColumn(0).setMaxWidth(70);
        panelTabla.add(new JScrollPane(tablaCategorias), BorderLayout.CENTER);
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
        btnGuardar.addActionListener(e -> guardarCategoria());
        btnEditar.addActionListener(e -> editarCategoria());
        btnEliminar.addActionListener(e -> eliminarCategoria());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        tablaCategorias.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cargarCategoriaSeleccionada();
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
        for (Categoria cat : servicio.getListaCategorias()) {
            modeloTabla.addRow(new Object[]{
                cat.getIdCategoria(),
                cat.getNombreCategoria()
            });
        }
    }

    private void cargarCategoriaSeleccionada() {
        int fila = tablaCategorias.getSelectedRow();
        if (fila != -1) {
            idCategoriaSeleccionada = Integer.parseInt(modeloTabla.getValueAt(fila, 0).toString());
            txtNombre.setText(modeloTabla.getValueAt(fila, 1).toString());
        }
    }

    private void guardarCategoria() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre de la categoría no puede estar vacío.",
                    "Error de Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (nombre.contains(",")) {
            JOptionPane.showMessageDialog(this,
                    "El nombre de la categoría no puede contener comas (,).",
                    "Error de Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean yaExiste = servicio.getListaCategorias().stream()
                .anyMatch(cat -> cat.getNombreCategoria().equalsIgnoreCase(nombre));
        if (yaExiste) {
            JOptionPane.showMessageDialog(this,
                    "Ya existe una categoría registrada con ese nombre.",
                    "Categoría Duplicada", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            categoriaCreada = servicio.registrarCategoria(nombre);
            JOptionPane.showMessageDialog(this,
                    "Categoría registrada con éxito (ID: " + categoriaCreada.getIdCategoria() + ").",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            actualizarTabla();
            limpiarCampos();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarCategoria() {
        if (idCategoriaSeleccionada == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una categoría de la tabla para editar.",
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
        boolean yaExiste = servicio.getListaCategorias().stream()
                .anyMatch(cat -> cat.getIdCategoria() != idCategoriaSeleccionada
                        && cat.getNombreCategoria().equalsIgnoreCase(nombre));
        if (yaExiste) {
            JOptionPane.showMessageDialog(this,
                    "Ya existe otra categoría con ese nombre.",
                    "Categoría Duplicada", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            JOptionPane.showMessageDialog(this, "Conecta aquí servicio.editarCategoria(id, nombre).");
            actualizarTabla();
            limpiarCampos();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarCategoria() {
        if (idCategoriaSeleccionada == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una categoría de la tabla para eliminar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar la categoría seleccionada (ID: " + idCategoriaSeleccionada + ")?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                JOptionPane.showMessageDialog(this, "Conecta aquí servicio.eliminarCategoria(id).");
                actualizarTabla();
                limpiarCampos();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarCampos() {
        idCategoriaSeleccionada = null;
        txtNombre.setText("");
        tablaCategorias.clearSelection();
    }

    public Categoria getCategoriaCreada() {
        return categoriaCreada;
    }
}