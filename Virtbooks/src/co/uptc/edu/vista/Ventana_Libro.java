package co.uptc.edu.vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import co.uptc.edu.Service.LogicaVirtbooks;
import co.uptc.edu.Modelo.*;

public class Ventana_Libro extends JFrame {

    private LogicaVirtbooks servicio;

    private JTextField txtIsbn, txtTitulo, txtAnio, txtPaginas, txtPrecio, txtCantidad, txtIva;
    private JComboBox<Autor> cbxAutor;
    private JComboBox<Editorial> cbxEditorial;
    private JComboBox<Categoria> cbxCategoria;
    private JComboBox<Libro.FormatoLibro> cbxFormato;

    private JButton btnNuevoAutor, btnNuevaEditorial, btnNuevaCategoria;
    private JButton btnGuardarLibro, btnActualizarLibro, btnEliminarLibro, btnLimpiar;
    private JTable tablaLibros;
    private DefaultTableModel modeloTabla;

    public Ventana_Libro(LogicaVirtbooks servicio) {
        this.servicio = servicio;

        setTitle("Gestión de Libros - Virtbooks");
        setSize(1050, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBorder(new EmptyBorder(15, 15, 15, 15));
        setContentPane(panelPrincipal);
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), " Datos del Libro ",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 13)));
        panelFormulario.setPreferredSize(new Dimension(370, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtIsbn = new JTextField(15);
        txtTitulo = new JTextField(15);
        txtAnio = new JTextField(15);
        txtPaginas = new JTextField(15);
        txtPrecio = new JTextField(15);
        txtCantidad = new JTextField(15);
        txtIva = new JTextField("19", 15);

        cbxAutor = new JComboBox<>();
        cbxEditorial = new JComboBox<>();
        cbxCategoria = new JComboBox<>();
        cbxFormato = new JComboBox<>(Libro.FormatoLibro.values());

        btnNuevoAutor = crearBotonMini("+");
        btnNuevaEditorial = crearBotonMini("+");
        btnNuevaCategoria = crearBotonMini("+");
        int fila = 0;
        agregarFilaSimple(panelFormulario, gbc, fila++, "ISBN:", txtIsbn);
        agregarFilaSimple(panelFormulario, gbc, fila++, "Título:", txtTitulo);
        agregarFilaConBoton(panelFormulario, gbc, fila++, "Autor:", cbxAutor, btnNuevoAutor);
        agregarFilaConBoton(panelFormulario, gbc, fila++, "Editorial:", cbxEditorial, btnNuevaEditorial);
        agregarFilaConBoton(panelFormulario, gbc, fila++, "Categoría:", cbxCategoria, btnNuevaCategoria);
        agregarFilaSimple(panelFormulario, gbc, fila++, "Año Publicación:", txtAnio);
        agregarFilaSimple(panelFormulario, gbc, fila++, "No. Páginas:", txtPaginas);
        agregarFilaSimple(panelFormulario, gbc, fila++, "Precio ($):", txtPrecio);
        agregarFilaSimple(panelFormulario, gbc, fila++, "Cantidad Stock:", txtCantidad);
        agregarFilaSimple(panelFormulario, gbc, fila++, "Formato:", cbxFormato);
        agregarFilaSimple(panelFormulario, gbc, fila++, "IVA (%):", txtIva);
        gbc.gridy = fila;
        gbc.weighty = 1.0;
        panelFormulario.add(new JLabel(), gbc);

        panelPrincipal.add(panelFormulario, BorderLayout.WEST);

        JPanel panelTabla = new JPanel(new BorderLayout(5, 5));
        panelTabla.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), " Catálogo Registrado ",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 13)));

        String[] columnas = {"ISBN", "Título", "Autor", "Editorial", "Categoría", "Precio", "Stock"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaLibros = new JTable(modeloTabla);
        tablaLibros.setRowHeight(24);
        tablaLibros.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablaLibros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        panelTabla.add(new JScrollPane(tablaLibros), BorderLayout.CENTER);
        panelPrincipal.add(panelTabla, BorderLayout.CENTER);
        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        btnLimpiar = estilizarBoton("Limpiar Campos");
        btnGuardarLibro = estilizarBoton("Guardar Libro");
        btnActualizarLibro = estilizarBoton("Actualizar");
        btnEliminarLibro = estilizarBoton("Eliminar");

        panelInferior.add(btnLimpiar);
        panelInferior.add(btnGuardarLibro);
        panelInferior.add(btnActualizarLibro);
        panelInferior.add(btnEliminarLibro);

        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

        panelInferior.add(btnLimpiar);
        panelInferior.add(btnGuardarLibro);
        panelInferior.add(btnActualizarLibro);
        panelInferior.add(btnEliminarLibro);

        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);
        cargarCombos();
        actualizarTabla();

        btnNuevoAutor.addActionListener(e -> {
            new DialogoAutor(this, servicio).setVisible(true);
            cargarCombos();
        });

        btnNuevaEditorial.addActionListener(e -> {
            new DialogoEditorial(this, servicio).setVisible(true);
            cargarCombos();
        });

        btnNuevaCategoria.addActionListener(e -> {
            new DialogoCategoria(this, servicio).setVisible(true);
            cargarCombos();
        });

        btnGuardarLibro.addActionListener(e -> guardarLibro());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        btnActualizarLibro.addActionListener(e -> actualizarLibro());
        btnEliminarLibro.addActionListener(e -> eliminarLibro());
        tablaLibros.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cargarLibroSeleccionado();
            }
        });
    }

    private void agregarFilaSimple(JPanel panel, GridBagConstraints gbc, int fila, String texto, JComponent campo) {
        gbc.gridy = fila;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        gbc.gridwidth = 1;
        panel.add(new JLabel(texto), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.gridwidth = 2;
        panel.add(campo, gbc);
    }

    private void agregarFilaConBoton(JPanel panel, GridBagConstraints gbc, int fila, String texto, JComponent combo, JButton boton) {
        gbc.gridy = fila;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        gbc.gridwidth = 1;
        panel.add(new JLabel(texto), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(combo, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0; 
        panel.add(boton, gbc);
    }

    private JButton crearBotonMini(String texto) {
        JButton btn = new JButton(texto);
        btn.setMargin(new Insets(2, 8, 2, 8));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton estilizarBoton(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(new Color(230, 230, 230)); 
        btn.setForeground(Color.BLACK);              
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1), 
                new EmptyBorder(7, 15, 7, 15)                                
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void cargarCombos() {
        cbxAutor.removeAllItems();
        for (Autor a : servicio.getListaAutores()) {
            cbxAutor.addItem(a);
        }

        cbxEditorial.removeAllItems();
        for (Editorial ed : servicio.getListaEditoriales()) {
            cbxEditorial.addItem(ed);
        }

        cbxCategoria.removeAllItems();
        for (Categoria c : servicio.getListaCategorias()) {
            cbxCategoria.addItem(c);
        }
    }

    private void guardarLibro() {
        try {
            String isbn = txtIsbn.getText().trim();
            String titulo = txtTitulo.getText().trim();
            Autor autor = (Autor) cbxAutor.getSelectedItem();
            Editorial editorial = (Editorial) cbxEditorial.getSelectedItem();
            Categoria categoria = (Categoria) cbxCategoria.getSelectedItem();

            int anio = Integer.parseInt(txtAnio.getText().trim());
            int paginas = Integer.parseInt(txtPaginas.getText().trim());
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            Libro.FormatoLibro formato = (Libro.FormatoLibro) cbxFormato.getSelectedItem();
            int iva = Integer.parseInt(txtIva.getText().trim());

            servicio.registrarLibro(isbn, titulo, autor, editorial, categoria, anio, paginas, precio, cantidad, formato, iva);
            JOptionPane.showMessageDialog(this, "Libro guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            actualizarTabla();
            limpiarCampos();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Los campos numéricos (Año, Páginas, Precio, Stock, IVA) deben tener formato correcto.", "Error de entrada", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error de Validación", JOptionPane.WARNING_MESSAGE);
        }
    }
    private void actualizarLibro() {
        String isbn = txtIsbn.getText().trim();
        if (isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un libro de la tabla o ingrese un ISBN.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Conecta aquí tu método actualizarLibro() de LogicaVirtbooks.");
        actualizarTabla();
    }

    private void eliminarLibro() {
        int fila = tablaLibros.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un libro de la tabla para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String isbn = modeloTabla.getValueAt(fila, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar el libro con ISBN " + isbn + "?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, "Conecta aquí tu método eliminarLibro() de LogicaVirtbooks.");
            actualizarTabla();
            limpiarCampos();
        }
    }

    private void cargarLibroSeleccionado() {
        int fila = tablaLibros.getSelectedRow();
        if (fila != -1) {
            String isbn = modeloTabla.getValueAt(fila, 0).toString();
            txtIsbn.setText(isbn);
            txtIsbn.setEditable(false); 
            txtTitulo.setText(modeloTabla.getValueAt(fila, 1).toString());
            txtPrecio.setText(modeloTabla.getValueAt(fila, 5).toString());
            txtCantidad.setText(modeloTabla.getValueAt(fila, 6).toString());
        }
    }

    private void actualizarTabla() {
        modeloTabla.setRowCount(0);
        for (Libro l : servicio.getListaLibros()) {
            Object[] fila = {
                l.getIsbn(),
                l.getTitulo(),
                l.getAutor().toString(),
                l.getEditorial().getNombreEditorial(),
                l.getCategoria().getNombreCategoria(),
                l.getPrecio(),
                l.getCantidadDisponible()
            };
            modeloTabla.addRow(fila);
        }
    }

    private void limpiarCampos() {
        txtIsbn.setText("");
        txtIsbn.setEditable(true);
        txtTitulo.setText("");
        txtAnio.setText("");
        txtPaginas.setText("");
        txtPrecio.setText("");
        txtCantidad.setText("");
        txtIva.setText("19");
        tablaLibros.clearSelection();
    }
}