package co.uptc.edu.vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
 
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
 
import co.uptc.edu.Modelo.Cliente;
import co.uptc.edu.Modelo.Compra;
import co.uptc.edu.Modelo.ItemCompra;
import co.uptc.edu.Modelo.Libro;
import co.uptc.edu.Service.LogicaVirtbooks;
 
public class Ventana_Compra extends JFrame {
 
    private final LogicaVirtbooks servicio;
    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
 
    private final List<ItemCompra> carrito = new ArrayList<>();
 
    private JComboBox<Cliente> cbxCliente;
    private JComboBox<Libro> cbxLibro;
    private JSpinner spnCantidad;
    private JLabel lblStock, lblSubtotal, lblIva, lblTotal;
    private DefaultTableModel modeloCarrito, modeloHistorial;
    private JTable tablaCarrito, tablaHistorial;
    private JTextArea txtDetalle;
    private List<Compra> historialMostrado = new ArrayList<>();
 
    public Ventana_Compra(LogicaVirtbooks servicio) {
        this.servicio = servicio;
 
        setTitle("Compras - VIRTBOOKS");
        setSize(900, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
 
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Nueva compra", crearPanelNuevaCompra());
        pestanas.addTab("Historial", crearPanelHistorial());
        add(pestanas, BorderLayout.CENTER);
 
        cargarCombos();
        actualizarStock();
        actualizarTotales();
        actualizarHistorial();
    }
 
    private JPanel crearPanelNuevaCompra() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
 
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new TitledBorder("Datos de la compra"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
 
        cbxCliente = new JComboBox<>();
        cbxCliente.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Cliente) {
                    Cliente c = (Cliente) value;
                    setText(c.getNombre() + "  (" + c.getCorreo() + ")");
                }
                return this;
            }
        });
 
        cbxLibro = new JComboBox<>();
        cbxLibro.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Libro) {
                    Libro l = (Libro) value;
                    setText(l.getTitulo() + "  -  " + l.getIsbn());
                }
                return this;
            }
        });
        cbxLibro.addActionListener(e -> actualizarStock());
 
        spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));
        lblStock = new JLabel();
        JButton btnAgregar = new JButton("Agregar al carrito");
        btnAgregar.addActionListener(e -> agregarAlCarrito());
 
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Cliente:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        form.add(cbxCliente, gbc);
 
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Libro:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        form.add(cbxLibro, gbc);
 
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        form.add(new JLabel("Cantidad:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3;
        form.add(spnCantidad, gbc);
        gbc.gridx = 2; gbc.weightx = 0.4;
        form.add(lblStock, gbc);
        gbc.gridx = 3; gbc.weightx = 0.3;
        form.add(btnAgregar, gbc);
 
        panel.add(form, BorderLayout.NORTH);
 
        String[] columnas = {"ISBN", "Título", "Cant.", "Precio unit.", "IVA %", "Subtotal"};
        modeloCarrito = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaCarrito = new JTable(modeloCarrito);
        JScrollPane scroll = new JScrollPane(tablaCarrito);
        scroll.setBorder(new TitledBorder("Carrito"));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel sur = new JPanel(new BorderLayout(10, 5));
 
        JPanel totales = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        lblSubtotal = new JLabel();
        lblIva = new JLabel();
        lblTotal = new JLabel();
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 15f));
        totales.add(lblSubtotal);
        totales.add(lblIva);
        totales.add(lblTotal);
        sur.add(totales, BorderLayout.CENTER);
 
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton btnQuitar = new JButton("Quitar seleccionado");
        JButton btnVaciar = new JButton("Vaciar carrito");
        JButton btnFinalizar = new JButton("Finalizar compra");
        btnQuitar.addActionListener(e -> quitarDelCarrito());
        btnVaciar.addActionListener(e -> {
            carrito.clear();
            refrescarCarrito();
        });
        btnFinalizar.addActionListener(e -> finalizarCompra());
        botones.add(btnQuitar);
        botones.add(btnVaciar);
        botones.add(btnFinalizar);
        sur.add(botones, BorderLayout.EAST);
 
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }
 
    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
 
        String[] columnas = {"N°", "Fecha", "Cliente", "Artículos", "Subtotal", "IVA", "Total"};
        modeloHistorial = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaHistorial = new JTable(modeloHistorial);
        tablaHistorial.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) mostrarDetalle();
        });
        panel.add(new JScrollPane(tablaHistorial), BorderLayout.CENTER);
 
        txtDetalle = new JTextArea(7, 40);
        txtDetalle.setEditable(false);
        JScrollPane scrollDetalle = new JScrollPane(txtDetalle);
        scrollDetalle.setBorder(new TitledBorder("Detalle de la compra seleccionada"));
        panel.add(scrollDetalle, BorderLayout.SOUTH);
        return panel;
    }
 
 
    private void cargarCombos() {
        cbxCliente.removeAllItems();
        for (Cliente c : servicio.getListaClientes()) {
            cbxCliente.addItem(c);
        }
        cbxLibro.removeAllItems();
        for (Libro l : servicio.getListaLibros()) {
            cbxLibro.addItem(l);
        }
    }
 
    private int cantidadEnCarrito(Libro libro) {
        for (ItemCompra it : carrito) {
            if (it.getLibro() == libro) return it.getCantidad();
        }
        return 0;
    }
 
    private void actualizarStock() {
        Libro libro = (Libro) cbxLibro.getSelectedItem();
        if (libro == null) {
            lblStock.setText("");
            return;
        }
        lblStock.setText("Stock: " + libro.getCantidadDisponible()
                + "  |  Precio: " + moneda.format(libro.getPrecio())
                + "  |  IVA: " + libro.getPorcentajeIva() + "%");
    }
 
    private void agregarAlCarrito() {
        Libro libro = (Libro) cbxLibro.getSelectedItem();
        if (libro == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un libro.", "Compras", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int cantidad = (Integer) spnCantidad.getValue();
        int yaEnCarrito = cantidadEnCarrito(libro);
 
        if (yaEnCarrito + cantidad > libro.getCantidadDisponible()) {
            JOptionPane.showMessageDialog(this,
                    "Stock insuficiente. Disponible: " + libro.getCantidadDisponible()
                            + " (ya tiene " + yaEnCarrito + " en el carrito).",
                    "Stock insuficiente", JOptionPane.WARNING_MESSAGE);
            return;
        }
 
        boolean existe = false;
        for (ItemCompra it : carrito) {
            if (it.getLibro() == libro) {
                it.sumarCantidad(cantidad);
                existe = true;
                break;
            }
        }
        if (!existe) {
            carrito.add(new ItemCompra(libro, cantidad));
        }
        spnCantidad.setValue(1);
        refrescarCarrito();
    }
 
    private void quitarDelCarrito() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una fila del carrito.", "Compras",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        carrito.remove(fila);
        refrescarCarrito();
    }
 
    private void refrescarCarrito() {
        modeloCarrito.setRowCount(0);
        for (ItemCompra it : carrito) {
            modeloCarrito.addRow(new Object[] {
                it.getLibro().getIsbn(),
                it.getLibro().getTitulo(),
                it.getCantidad(),
                moneda.format(it.getPrecioUnitario()),
                it.getPorcentajeIva(),
                moneda.format(it.getSubtotal())
            });
        }
        actualizarTotales();
    }
 
    private void actualizarTotales() {
        double subtotal = 0;
        double iva = 0;
        for (ItemCompra it : carrito) {
            subtotal += it.getSubtotal();
            iva += it.getValorIva();
        }
        lblSubtotal.setText("Subtotal: " + moneda.format(subtotal));
        lblIva.setText("IVA: " + moneda.format(iva));
        lblTotal.setText("TOTAL: " + moneda.format(subtotal + iva));
    }
 
    private void finalizarCompra() {
        try {
            Cliente cliente = (Cliente) cbxCliente.getSelectedItem();
            Compra compra = servicio.registrarCompra(cliente, new ArrayList<>(carrito));
            JOptionPane.showMessageDialog(this,
                    "Compra N° " + compra.getIdCompra() + " registrada.\nTotal: " + moneda.format(compra.getTotal()),
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            carrito.clear();
            refrescarCarrito();
            actualizarStock();
            actualizarHistorial();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de validación", JOptionPane.WARNING_MESSAGE);
        }
    }
 
    private void actualizarHistorial() {
        modeloHistorial.setRowCount(0);
        historialMostrado = new ArrayList<>();
        List<Compra> todas = servicio.getListaCompras();

        for (int i = todas.size() - 1; i >= 0; i--) {
            Compra c = todas.get(i);
            historialMostrado.add(c);
            modeloHistorial.addRow(new Object[] {
                c.getIdCompra(),
                c.getFecha().format(formatoFecha),
                c.getCliente().getNombre(),
                c.getTotalArticulos(),
                moneda.format(c.getSubtotal()),
                moneda.format(c.getTotalIva()),
                moneda.format(c.getTotal())
            });
        }
        txtDetalle.setText("");
    }
 
    private void mostrarDetalle() {
        int fila = tablaHistorial.getSelectedRow();
        if (fila < 0 || fila >= historialMostrado.size()) {
            txtDetalle.setText("");
            return;
        }
        Compra c = historialMostrado.get(fila);
        StringBuilder sb = new StringBuilder();
        sb.append("Compra N° ").append(c.getIdCompra()).append("  -  ")
          .append(c.getFecha().format(formatoFecha)).append('\n');
        sb.append("Cliente: ").append(c.getCliente().getNombre())
          .append(" (").append(c.getCliente().getCorreo()).append(")\n\n");
        for (ItemCompra it : c.getItems()) {
            sb.append(it.getCantidad()).append(" x ").append(it.getLibro().getTitulo())
              .append("  @ ").append(moneda.format(it.getPrecioUnitario()))
              .append("  (IVA ").append(it.getPorcentajeIva()).append("%)")
              .append("  = ").append(moneda.format(it.getTotal())).append('\n');
        }
        txtDetalle.setText(sb.toString());
        txtDetalle.setCaretPosition(0);
    }
}

