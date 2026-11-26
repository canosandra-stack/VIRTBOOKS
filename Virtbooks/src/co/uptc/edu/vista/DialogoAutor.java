package co.uptc.edu.vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import co.uptc.edu.Modelo.Autor;
import co.uptc.edu.Service.LogicaVirtbooks;

public class DialogoAutor extends JDialog {
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JButton btnGuardar, btnEditar, btnEliminar, btnLimpiar, btnCerrar;
    private JTable tablaAutores;
    private DefaultTableModel modeloTabla;

    private LogicaVirtbooks servicio;
    private Autor autorCreado;
    private Integer idAutorSeleccionado = null;

    public DialogoAutor(Frame padre, LogicaVirtbooks servicio) {
        super(padre, "Gestión de Autores", true);
        this.servicio = servicio;
        setSize(520, 420);
        setLocationRelativeTo(padre);
        setResizable(false);
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(panelPrincipal);
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), " Datos del Autor ",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        txtNombre = new JTextField(20);
        txtApellido = new JTextField(20);

        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelFormulario.add(txtNombre, gbc);
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Apellido:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelFormulario.add(txtApellido, gbc);
        panelPrincipal.add(panelFormulario, BorderLayout.NORTH);
        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), " Autores Registrados ",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12)));

        String[] columnas = {"ID", "Nombre", "Apellido"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaAutores = new JTable(modeloTabla);
        tablaAutores.setRowHeight(22);
        tablaAutores.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablaAutores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaAutores.getColumnModel().getColumn(0).setPreferredWidth(50);
        tablaAutores.getColumnModel().getColumn(0).setMaxWidth(70);

        panelTabla.add(new JScrollPane(tablaAutores), BorderLayout.CENTER);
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

        btnGuardar.addActionListener(e -> guardarAutor());
        btnEditar.addActionListener(e -> editarAutor());
        btnEliminar.addActionListener(e -> eliminarAutor());
        btnLimpiar.addActionListener(e -> limpiarCampos());

        tablaAutores.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cargarAutorSeleccionado();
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
        for (Autor a : servicio.getListaAutores()) {
            modeloTabla.addRow(new Object[]{
                a.getIdAutor(),
                a.getNombre(), 
                a.getApellido()
            });
        }
    }

    private void cargarAutorSeleccionado() {
        int fila = tablaAutores.getSelectedRow();
        if (fila != -1) {
            idAutorSeleccionado = Integer.parseInt(modeloTabla.getValueAt(fila, 0).toString());
            txtNombre.setText(modeloTabla.getValueAt(fila, 1).toString());
            txtApellido.setText(modeloTabla.getValueAt(fila, 2).toString());
        }
    }

    private void guardarAutor() {
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        if (!servicio.esTexto(nombre) || !servicio.esTexto(apellido)) {
            JOptionPane.showMessageDialog(this,
                    "El nombre y el apellido solo deben contener letras.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            autorCreado = servicio.registrarAutor(nombre, apellido);
            JOptionPane.showMessageDialog(this,
                    "Autor registrado con éxito (ID: " + autorCreado.getIdAutor() + ").",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            actualizarTabla();
            limpiarCampos();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarAutor() {
        if (idAutorSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un autor de la tabla para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        if (!servicio.esTexto(nombre) || !servicio.esTexto(apellido)) {
            JOptionPane.showMessageDialog(this, "El nombre y el apellido solo deben contener letras.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            JOptionPane.showMessageDialog(this, "Conecta aquí servicio.editarAutor(id, nombre, apellido).");
            actualizarTabla();
            limpiarCampos();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarAutor() {
        if (idAutorSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un autor de la tabla para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar al autor seleccionado (ID: " + idAutorSeleccionado + ")?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                JOptionPane.showMessageDialog(this, "Conecta aquí servicio.eliminarAutor(id).");
                actualizarTabla();
                limpiarCampos();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarCampos() {
        idAutorSeleccionado = null;
        txtNombre.setText("");
        txtApellido.setText("");
        tablaAutores.clearSelection();
    }

    public Autor getAutorCreado() {
        return autorCreado;
    }
}