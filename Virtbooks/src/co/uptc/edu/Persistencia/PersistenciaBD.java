package co.uptc.edu.Persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import co.uptc.edu.Modelo.Autor;
import co.uptc.edu.Modelo.Categoria;
import co.uptc.edu.Modelo.Cliente;
import co.uptc.edu.Modelo.Cliente.TipoCliente;
import co.uptc.edu.Modelo.Compra;
import co.uptc.edu.Modelo.Editorial;
import co.uptc.edu.Modelo.ItemCompra;
import co.uptc.edu.Modelo.Libro;

public class PersistenciaBD implements IPersistencia {

    private static final String URL = "jdbc:sqlite:virtbooks.db";

    public PersistenciaBD() {
        crearTablas();
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    private void crearTablas() {
        String sqlClientes = "CREATE TABLE IF NOT EXISTS clientes ("
                + "correo TEXT PRIMARY KEY, tipo_cliente TEXT, tipo_documento TEXT, "
                + "documento INTEGER, nombre TEXT, direccion TEXT, telefono INTEGER);";

        String sqlAutores = "CREATE TABLE IF NOT EXISTS autores ("
                + "id_autor INTEGER PRIMARY KEY, nombre TEXT, apellido TEXT);";

        String sqlEditoriales = "CREATE TABLE IF NOT EXISTS editoriales ("
                + "id_editorial INTEGER PRIMARY KEY, nombre_editorial TEXT);";

        String sqlCategorias = "CREATE TABLE IF NOT EXISTS categorias ("
                + "id_categoria INTEGER PRIMARY KEY, nombre_categoria TEXT);";

        String sqlLibros = "CREATE TABLE IF NOT EXISTS libros ("
                + "isbn TEXT PRIMARY KEY, titulo TEXT, id_autor INTEGER, id_editorial INTEGER, "
                + "id_categoria INTEGER, anio_publicacion INTEGER, numero_paginas INTEGER, "
                + "precio REAL, cantidad_disponible INTEGER, formato TEXT, porcentaje_iva INTEGER);";

        String sqlCompras = "CREATE TABLE IF NOT EXISTS compras ("
                + "id_compra INTEGER PRIMARY KEY, fecha TEXT, correo_cliente TEXT);";

        String sqlDetalle = "CREATE TABLE IF NOT EXISTS detalle_compras ("
                + "id_detalle INTEGER PRIMARY KEY AUTOINCREMENT, id_compra INTEGER, "
                + "isbn_libro TEXT, cantidad INTEGER, precio_unitario REAL, iva INTEGER);";

        try (Connection conn = conectar(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlClientes);
            stmt.execute(sqlAutores);
            stmt.execute(sqlEditoriales);
            stmt.execute(sqlCategorias);
            stmt.execute(sqlLibros);
            stmt.execute(sqlCompras);
            stmt.execute(sqlDetalle);
        } catch (SQLException e) {
            System.err.println("Error al inicializar tablas BD: " + e.getMessage());
        }
    }

    public void guardarOActualizarCliente(Cliente c) {
        String sql = "INSERT OR REPLACE INTO clientes (correo, tipo_cliente, tipo_documento, documento, nombre, direccion, telefono) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCorreo());
            ps.setString(2, c.getTipoCliente().name());
            ps.setString(3, c.getTipoDocumento());
            ps.setInt(4, c.getDocumento());
            ps.setString(5, c.getNombre());
            ps.setString(6, c.getDireccion());
            ps.setLong(7, c.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error BD Cliente: " + e.getMessage());
        }
    }

    public void eliminarCliente(String correo) {
        String sql = "DELETE FROM clientes WHERE correo = ?";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error BD Eliminar Cliente: " + e.getMessage());
        }
    }

    public void guardarAutor(Autor a) {
        String sql = "INSERT OR REPLACE INTO autores (id_autor, nombre, apellido) VALUES (?, ?, ?)";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, a.getIdAutor());
            ps.setString(2, a.getNombre());
            ps.setString(3, a.getApellido());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error BD Autor: " + e.getMessage());
        }
    }

    public void guardarEditorial(Editorial ed) {
        String sql = "INSERT OR REPLACE INTO editoriales (id_editorial, nombre_editorial) VALUES (?, ?)";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ed.getIdEditorial());
            ps.setString(2, ed.getNombreEditorial());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error BD Editorial: " + e.getMessage());
        }
    }

    public void guardarCategoria(Categoria cat) {
        String sql = "INSERT OR REPLACE INTO categorias (id_categoria, nombre_categoria) VALUES (?, ?)";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cat.getIdCategoria());
            ps.setString(2, cat.getNombreCategoria());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error BD Categoría: " + e.getMessage());
        }
    }

    public void guardarOActualizarLibro(Libro l) {
        String sql = "INSERT OR REPLACE INTO libros (isbn, titulo, id_autor, id_editorial, id_categoria, anio_publicacion, numero_paginas, precio, cantidad_disponible, formato, porcentaje_iva) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, l.getIsbn());
            ps.setString(2, l.getTitulo());
            ps.setInt(3, l.getAutor().getIdAutor());
            ps.setInt(4, l.getEditorial().getIdEditorial());
            ps.setInt(5, l.getCategoria().getIdCategoria());
            ps.setInt(6, l.getAnioPublicacion());
            ps.setInt(7, l.getNumeroPaginas());
            ps.setDouble(8, l.getPrecio());
            ps.setInt(9, l.getCantidadDisponible());
            ps.setString(10, l.getFormato().name());
            ps.setInt(11, l.getPorcentajeIva());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error BD Libro: " + e.getMessage());
        }
    }

    public void guardarCompra(Compra compra) {
        String sqlCompra = "INSERT OR REPLACE INTO compras (id_compra, fecha, correo_cliente) VALUES (?, ?, ?)";
        String sqlDelDetalle = "DELETE FROM detalle_compras WHERE id_compra = ?";
        String sqlDetalle = "INSERT INTO detalle_compras (id_compra, isbn_libro, cantidad, precio_unitario, iva) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psC = conn.prepareStatement(sqlCompra)) {
                psC.setInt(1, compra.getIdCompra());
                psC.setString(2, compra.getFecha().toString());
                psC.setString(3, compra.getCliente().getCorreo());
                psC.executeUpdate();
            }
            try (PreparedStatement psDel = conn.prepareStatement(sqlDelDetalle)) {
                psDel.setInt(1, compra.getIdCompra());
                psDel.executeUpdate();
            }
            try (PreparedStatement psD = conn.prepareStatement(sqlDetalle)) {
                for (ItemCompra item : compra.getItems()) {
                    psD.setInt(1, compra.getIdCompra());
                    psD.setString(2, item.getLibro().getIsbn());
                    psD.setInt(3, item.getCantidad());
                    psD.setDouble(4, item.getPrecioUnitario());
                    psD.setInt(5, item.getLibro().getPorcentajeIva());
                    psD.addBatch();
                }
                psD.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) {
            System.err.println("Error BD Compra: " + e.getMessage());
        }
    }

    public List<String> consultarResumenBD() {
        List<String> reporte = new ArrayList<>();
        try (Connection conn = conectar(); Statement st = conn.createStatement()) {
            ResultSet rsC = st.executeQuery("SELECT COUNT(*) FROM clientes");
            if (rsC.next()) reporte.add("Clientes en BD: " + rsC.getInt(1));

            ResultSet rsL = st.executeQuery("SELECT COUNT(*) FROM libros");
            if (rsL.next()) reporte.add("Libros en BD: " + rsL.getInt(1));

            ResultSet rsV = st.executeQuery("SELECT COUNT(*) FROM compras");
            if (rsV.next()) reporte.add("Compras en BD: " + rsV.getInt(1));
        } catch (SQLException e) {
            reporte.add("Error consultando BD: " + e.getMessage());
        }
        return reporte;
    }

    @Override
    public void guardarClientes(List<Cliente> clientes) {
        try (Connection conn = conectar(); Statement st = conn.createStatement()) {
            st.execute("DELETE FROM clientes");
        } catch (SQLException e) {
            System.err.println("Error limpiando tabla clientes: " + e.getMessage());
        }
        for (Cliente c : clientes) {
            guardarOActualizarCliente(c);
        }
    }

    @Override
    public List<Cliente> cargarClientes() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT correo, tipo_cliente, tipo_documento, documento, nombre, direccion, telefono FROM clientes";
        try (Connection conn = conectar(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Cliente(
                        TipoCliente.valueOf(rs.getString("tipo_cliente")),
                        rs.getString("tipo_documento"),
                        rs.getInt("documento"),
                        rs.getString("nombre"),
                        rs.getString("direccion"),
                        rs.getString("correo"),
                        rs.getLong("telefono")
                ));
            }
        } catch (SQLException | IllegalArgumentException e) {
            System.err.println("Error BD cargarClientes: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public void guardarAutores(List<Autor> autores) {
        for (Autor a : autores) {
            guardarAutor(a);
        }
    }

    @Override
    public List<Autor> cargarAutores() {
        List<Autor> lista = new ArrayList<>();
        String sql = "SELECT id_autor, nombre, apellido FROM autores";
        try (Connection conn = conectar(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Autor(rs.getInt("id_autor"), rs.getString("nombre"), rs.getString("apellido")));
            }
        } catch (SQLException e) {
            System.err.println("Error BD cargarAutores: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public void guardarEditoriales(List<Editorial> editoriales) {
        for (Editorial ed : editoriales) {
            guardarEditorial(ed);
        }
    }

    @Override
    public List<Editorial> cargarEditoriales() {
        List<Editorial> lista = new ArrayList<>();
        String sql = "SELECT id_editorial, nombre_editorial FROM editoriales";
        try (Connection conn = conectar(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Editorial(rs.getInt("id_editorial"), rs.getString("nombre_editorial")));
            }
        } catch (SQLException e) {
            System.err.println("Error BD cargarEditoriales: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public void guardarCategorias(List<Categoria> categorias) {
        for (Categoria cat : categorias) {
            guardarCategoria(cat);
        }
    }

    @Override
    public List<Categoria> cargarCategorias() {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT id_categoria, nombre_categoria FROM categorias";
        try (Connection conn = conectar(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Categoria(rs.getInt("id_categoria"), rs.getString("nombre_categoria")));
            }
        } catch (SQLException e) {
            System.err.println("Error BD cargarCategorias: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public void guardarLibros(List<Libro> libros) {
        for (Libro l : libros) {
            guardarOActualizarLibro(l);
        }
    }

    @Override
    public List<Libro> cargarLibros(List<Autor> autores, List<Editorial> editoriales, List<Categoria> categorias) {
        List<Libro> lista = new ArrayList<>();
        String sql = "SELECT * FROM libros";
        try (Connection conn = conectar(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int idAutor = rs.getInt("id_autor");
                int idEditorial = rs.getInt("id_editorial");
                int idCategoria = rs.getInt("id_categoria");

                Autor autor = autores.stream().filter(a -> a.getIdAutor() == idAutor).findFirst().orElse(null);
                Editorial editorial = editoriales.stream().filter(e -> e.getIdEditorial() == idEditorial).findFirst().orElse(null);
                Categoria categoria = categorias.stream().filter(c -> c.getIdCategoria() == idCategoria).findFirst().orElse(null);

                if (autor != null && editorial != null && categoria != null) {
                    lista.add(new Libro(
                            rs.getString("isbn"),
                            rs.getString("titulo"),
                            autor,
                            editorial,
                            categoria,
                            rs.getInt("anio_publicacion"),
                            rs.getInt("numero_paginas"),
                            rs.getDouble("precio"),
                            rs.getInt("cantidad_disponible"),
                            Libro.FormatoLibro.valueOf(rs.getString("formato")),
                            rs.getInt("porcentaje_iva")
                    ));
                }
            }
        } catch (SQLException | IllegalArgumentException e) {
            System.err.println("Error BD cargarLibros: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public void guardarCompras(List<Compra> compras) {
        for (Compra c : compras) {
            guardarCompra(c);
        }
    }

    @Override
    public List<Compra> cargarCompras(List<Cliente> clientes, List<Libro> libros) {
        List<Compra> lista = new ArrayList<>();
        Map<Integer, List<ItemCompra>> itemsPorCompra = new LinkedHashMap<>();
        Map<Integer, String[]> cabeceras = new LinkedHashMap<>();

        String sql = "SELECT c.id_compra, c.fecha, c.correo_cliente, d.isbn_libro, d.cantidad, d.precio_unitario, d.iva "
                   + "FROM compras c JOIN detalle_compras d ON c.id_compra = d.id_compra";

        try (Connection conn = conectar(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int idCompra = rs.getInt("id_compra");
                String isbn = rs.getString("isbn_libro");
                Libro libro = libros.stream().filter(l -> l.getIsbn().equalsIgnoreCase(isbn)).findFirst().orElse(null);
                if (libro == null) continue;

                ItemCompra item = new ItemCompra(
                        libro,
                        rs.getInt("cantidad"),
                        rs.getDouble("precio_unitario"),
                        rs.getInt("iva")
                );
                itemsPorCompra.computeIfAbsent(idCompra, k -> new ArrayList<>()).add(item);
                cabeceras.putIfAbsent(idCompra, new String[]{ rs.getString("fecha"), rs.getString("correo_cliente") });
            }

            for (Map.Entry<Integer, List<ItemCompra>> entry : itemsPorCompra.entrySet()) {
                String[] cab = cabeceras.get(entry.getKey());
                Cliente cliente = clientes.stream()
                        .filter(cl -> cl.getCorreo().equalsIgnoreCase(cab[1]))
                        .findFirst().orElse(null);
                if (cliente != null) {
                    lista.add(new Compra(entry.getKey(), cliente, LocalDateTime.parse(cab[0]), entry.getValue()));
                }
            }
        } catch (SQLException | RuntimeException e) {
            System.err.println("Error BD cargarCompras: " + e.getMessage());
        }
        return lista;
    }
}