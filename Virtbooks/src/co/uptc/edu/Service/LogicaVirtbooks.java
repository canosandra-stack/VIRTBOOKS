package co.uptc.edu.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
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
import co.uptc.edu.Persistencia.IPersistencia;
import co.uptc.edu.Persistencia.PersistenciaJSON;

public class LogicaVirtbooks {
    private IPersistencia persistencia;
    private List<Cliente> listaClientes;
    private List<Libro> lista_virtbooks;
    private List<Autor> listaAutores;
    private List<Editorial> listaEditoriales;
    private List<Categoria> listaCategorias;
    private List<Compra> listaCompras;

    private LocalDateTime fechaActual;

    // Constructor por defecto: usa PersistenciaJSON (cámbialo a new PersistenciaBD() cuando pruebes BD)
    public LogicaVirtbooks() {
        this(new PersistenciaJSON());
    }

    public LogicaVirtbooks(int tamano) {
        this();
    }

    // Constructor SOLID (Inyección de dependencias: acepta PersistenciaJSON o PersistenciaBD)
    public LogicaVirtbooks(IPersistencia persistencia) {
        this.persistencia = persistencia;
        this.fechaActual = LocalDateTime.now();
        cargarTodoDesdePersistencia();
    }

    public void setPersistencia(IPersistencia persistencia) {
        this.persistencia = persistencia;
        cargarTodoDesdePersistencia();
    }

    public String mostrarFechaActual() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return fechaActual.format(formato);
    }

    public boolean esNumero(String texto) {
        return texto != null && texto.matches("-?\\d+");
    }

    public boolean esTexto(String texto) {
        return texto != null && texto.matches("[a-zA-Za-áéíóúÁÉÍÓÚñÑ\\s]+");
    }

    //  CLIENTES 

    public void registrarCliente(TipoCliente tipoCliente, String tipodocumento, int documento, String nombre,
            String direccion, String correo, Long telefono) throws IllegalArgumentException {

        if (tipoCliente == null) {
            throw new IllegalArgumentException("Debe seleccionar un Tipo de Cliente (Regular o Premium).");
        }
        if (!esTexto(tipodocumento)) {
            throw new IllegalArgumentException("El Tipo de documento debe contener únicamente letras.");
        }
        if (documento <= 0) {
            throw new IllegalArgumentException("La Identificación debe contener únicamente números positivos.");
        }
        if (!esTexto(nombre)) {
            throw new IllegalArgumentException("El Nombre debe contener únicamente letras.");
        }
        if (direccion == null || direccion.trim().isEmpty()) {
            throw new IllegalArgumentException("La Dirección no puede estar vacía.");
        }
        if (direccion.contains(",")) {
            throw new IllegalArgumentException("La Dirección no puede contener comas (,).");
        }
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El Correo Electrónico es obligatorio y no puede estar vacío.");
        }
        if (correo.contains(",") || !correo.contains("@")) {
            throw new IllegalArgumentException("Ingrese un Correo Electrónico válido sin comas (,).");
        }
        if (telefono == null || telefono <= 0) {
            throw new IllegalArgumentException("El Teléfono debe contener únicamente números positivos.");
        }

        String correoLimpio = correo.trim();
        for (Cliente c : listaClientes) {
            if (c.getCorreo().equalsIgnoreCase(correoLimpio)) {
                throw new IllegalArgumentException("Ya existe un cliente registrado con el correo: " + correoLimpio);
            }
        }

        Cliente nuevo = new Cliente(tipoCliente, tipodocumento.trim(), documento, nombre.trim(),
                direccion.trim(), correoLimpio, telefono);
        listaClientes.add(nuevo);
        persistencia.guardarClientes(listaClientes);
    }

    public List<Cliente> getListaClientes() {
        return listaClientes;
    }

    public void editarCliente(TipoCliente tipoCliente, String tipodocumento, int documento, String nombre,
            String direccion, String correo, Long telefono) throws IllegalArgumentException {

        if (tipoCliente == null) {
            throw new IllegalArgumentException("Debe seleccionar un Tipo de Cliente.");
        }
        if (!esTexto(tipodocumento)) {
            throw new IllegalArgumentException("El Tipo de documento debe contener únicamente letras.");
        }
        if (documento <= 0) {
            throw new IllegalArgumentException("La Identificación debe ser un número positivo.");
        }
        if (!esTexto(nombre)) {
            throw new IllegalArgumentException("El Nombre debe contener únicamente letras.");
        }
        if (direccion == null || direccion.trim().isEmpty() || direccion.contains(",")) {
            throw new IllegalArgumentException("La Dirección no puede estar vacía ni contener comas (,).");
        }
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El Correo Electrónico no puede estar vacío.");
        }
        if (telefono == null || telefono <= 0) {
            throw new IllegalArgumentException("El Teléfono debe ser un número positivo.");
        }

        for (Cliente c : listaClientes) {
            if (c.getCorreo().equalsIgnoreCase(correo.trim())) {
                c.setTipoCliente(tipoCliente);
                c.setTipoDocumento(tipodocumento.trim());
                c.setDocumento(documento);
                c.setNombre(nombre.trim());
                c.setDireccion(direccion.trim());
                c.setTelefono(telefono);
                persistencia.guardarClientes(listaClientes);
                return;
            }
        }
        throw new IllegalArgumentException("No se encontró ningún cliente registrado con el correo: " + correo);
    }

    public void eliminarCliente(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar el correo del cliente que desea eliminar.");
        }
        boolean eliminado = listaClientes.removeIf(c -> c.getCorreo().equalsIgnoreCase(correo.trim()));
        if (eliminado) {
            persistencia.guardarClientes(listaClientes);
        } else {
            throw new IllegalArgumentException("No se encontró ningún cliente con el correo: " + correo);
        }
    }

    public Cliente buscarClientePorCorreo(String correo) {
        if (correo == null) return null;
        for (Cliente c : listaClientes) {
            if (c.getCorreo().equalsIgnoreCase(correo.trim())) return c;
        }
        return null;
    }

    // LIBROS 

    public void registrarLibro(String isbn, String titulo, Autor autor, Editorial editorial, Categoria categoria,
            int anioPublicacion, int numeroPaginas, double precio,
            int cantidadDisponible, Libro.FormatoLibro formato, int porcentajeIva)
            throws IllegalArgumentException {

        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("El ISBN no puede estar vacío.");
        }
        String isbnLimpio = isbn.trim();
        if (!isbnLimpio.matches("\\d+") || (isbnLimpio.length() != 10 && isbnLimpio.length() != 13)) {
            throw new IllegalArgumentException("El ISBN debe tener 10 o 13 dígitos numéricos.");
        }
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título del libro no puede estar vacío.");
        }
        if (titulo.contains(",")) {
            throw new IllegalArgumentException("El título del libro no puede contener comas (,).");
        }
        if (autor == null) {
            throw new IllegalArgumentException("Debe seleccionar un autor válido.");
        }
        if (editorial == null) {
            throw new IllegalArgumentException("Debe seleccionar una editorial válida.");
        }
        if (categoria == null) {
            throw new IllegalArgumentException("Debe seleccionar una categoría válida.");
        }
        if (anioPublicacion <= 0 || anioPublicacion > 2026) {
            throw new IllegalArgumentException("El año de publicación no es válido.");
        }
        if (numeroPaginas <= 0) {
            throw new IllegalArgumentException("El número de páginas debe ser mayor a 0.");
        }
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        if (cantidadDisponible < 0) {
            throw new IllegalArgumentException("La cantidad disponible no puede ser negativa.");
        }
        if (formato == null) {
            throw new IllegalArgumentException("Debe seleccionar un formato (DIGITAL o FISICO).");
        }
        if (porcentajeIva < 0) {
            throw new IllegalArgumentException("El porcentaje de IVA no puede ser negativo.");
        }

        for (Libro l : lista_virtbooks) {
            if (l.getIsbn().equalsIgnoreCase(isbnLimpio)) {
                throw new IllegalArgumentException("Ya existe un libro registrado con el ISBN: " + isbnLimpio);
            }
        }

        Libro nuevoLibro = new Libro(isbnLimpio, titulo.trim(), autor, editorial, categoria,
                anioPublicacion, numeroPaginas, precio, cantidadDisponible, formato, porcentajeIva);
        lista_virtbooks.add(nuevoLibro);
        persistencia.guardarLibros(lista_virtbooks);
    }

    public List<Libro> getListaLibros() {
        return lista_virtbooks;
    }

    public Libro buscarLibroPorIsbn(String isbn) {
        if (isbn == null) return null;
        for (Libro l : lista_virtbooks) {
            if (l.getIsbn().equalsIgnoreCase(isbn.trim())) return l;
        }
        return null;
    }
    public void editarLibro(String isbn, String titulo, Autor autor, Editorial editorial, Categoria categoria,
            int anioPublicacion, int numeroPaginas, double precio,
            int cantidadDisponible, Libro.FormatoLibro formato, int porcentajeIva)
            throws IllegalArgumentException {

        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("El ISBN es obligatorio para editar.");
        }
        if (titulo == null || titulo.trim().isEmpty() || titulo.contains(",")) {
            throw new IllegalArgumentException("El título no puede estar vacío ni contener comas (,).");
        }
        if (autor == null || editorial == null || categoria == null || formato == null) {
            throw new IllegalArgumentException("Debe seleccionar autor, editorial, categoría y formato válidos.");
        }
        if (anioPublicacion <= 0 || anioPublicacion > 2026 || numeroPaginas <= 0 || precio < 0 || cantidadDisponible < 0 || porcentajeIva < 0) {
            throw new IllegalArgumentException("Verifique que los valores numéricos sean válidos y positivos.");
        }

        for (Libro l : lista_virtbooks) {
            if (l.getIsbn().equalsIgnoreCase(isbn.trim())) {
                l.setTitulo(titulo);
                l.setAutor(autor);
                l.setEditorial(editorial);
                l.setCategoria(categoria);
                l.setAnioPublicacion(anioPublicacion);
                l.setNumeroPaginas(numeroPaginas);
                l.setPrecio(precio);
                l.setCantidadDisponible(cantidadDisponible);
                l.setFormato(formato);
                l.setPorcentajeIva(porcentajeIva);
                persistencia.guardarLibros(lista_virtbooks);
                return;
            }
        }
        throw new IllegalArgumentException("No se encontró ningún libro con el ISBN: " + isbn);
    }

    public void eliminarLibro(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar o ingresar el ISBN del libro a eliminar.");
        }
        boolean eliminado = lista_virtbooks.removeIf(l -> l.getIsbn().equalsIgnoreCase(isbn.trim()));
        if (eliminado) {
            persistencia.guardarLibros(lista_virtbooks);
        } else {
            throw new IllegalArgumentException("No se encontró ningún libro con el ISBN: " + isbn);
        }
    }

    // AUTORES 

    public Autor registrarAutor(String nombre, String apellido) {
        if (nombre == null || nombre.trim().isEmpty() || apellido == null || apellido.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre y apellido no pueden estar vacíos.");
        }
        if (!esTexto(nombre.trim()) || !esTexto(apellido.trim())) {
            throw new IllegalArgumentException("El nombre y apellido deben contener únicamente letras.");
        }
        Autor autor = new Autor(nombre.trim(), apellido.trim());
        listaAutores.add(autor);
        persistencia.guardarAutores(listaAutores);
        return autor;
    }

    public List<Autor> getListaAutores() {
        return listaAutores;
    }

    public Autor buscarAutorPorId(int idAutor) {
        for (Autor a : listaAutores) {
            if (a.getIdAutor() == idAutor) return a;
        }
        return null;
    }
    public void editarAutor(int idAutor, String nombre, String apellido) {
        if (nombre == null || nombre.trim().isEmpty() || apellido == null || apellido.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre y apellido no pueden estar vacíos.");
        }
        if (!esTexto(nombre.trim()) || !esTexto(apellido.trim())) {
            throw new IllegalArgumentException("El nombre y apellido deben contener únicamente letras.");
        }
        for (Autor a : listaAutores) {
            if (a.getIdAutor() == idAutor) {
                a.setNombre(nombre.trim());
                a.setApellido(apellido.trim());
                persistencia.guardarAutores(listaAutores);
                return;
            }
        }
        throw new IllegalArgumentException("No se encontró ningún autor con ID: " + idAutor);
    }

    public void eliminarAutor(int idAutor) {
        boolean eliminado = listaAutores.removeIf(a -> a.getIdAutor() == idAutor);
        if (eliminado) {
            persistencia.guardarAutores(listaAutores);
        } else {
            throw new IllegalArgumentException("No se encontró ningún autor con ID: " + idAutor);
        }
    }

    //  EDITORIALES

    public Editorial registrarEditorial(String nombreEditorial) {
        if (nombreEditorial == null || nombreEditorial.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la editorial no puede estar vacío.");
        }
        String limpio = nombreEditorial.trim();
        if (limpio.contains(",")) {
            throw new IllegalArgumentException("El nombre de la editorial no puede contener comas (,).");
        }
        if (buscarEditorialPorNombre(limpio) != null) {
            throw new IllegalArgumentException("Ya existe una editorial registrada con el nombre: " + limpio);
        }
        Editorial nuevaEditorial = new Editorial(limpio);
        listaEditoriales.add(nuevaEditorial);
        persistencia.guardarEditoriales(listaEditoriales);
        return nuevaEditorial;
    }

    public List<Editorial> getListaEditoriales() {
        return listaEditoriales;
    }

    public Editorial buscarEditorialPorId(int idEditorial) {
        for (Editorial e : listaEditoriales) {
            if (e.getIdEditorial() == idEditorial) return e;
        }
        return null;
    }

    public Editorial buscarEditorialPorNombre(String nombre) {
        if (nombre == null) return null;
        for (Editorial e : listaEditoriales) {
            if (e.getNombreEditorial().equalsIgnoreCase(nombre.trim())) return e;
        }
        return null;
    }
    public void editarEditorial(int idEditorial, String nombreEditorial) {
        if (nombreEditorial == null || nombreEditorial.trim().isEmpty() || nombreEditorial.contains(",")) {
            throw new IllegalArgumentException("El nombre de la editorial no puede estar vacío ni contener comas (,).");
        }
        for (Editorial e : listaEditoriales) {
            if (e.getIdEditorial() == idEditorial) {
                e.setNombreEditorial(nombreEditorial.trim());
                persistencia.guardarEditoriales(listaEditoriales);
                return;
            }
        }
        throw new IllegalArgumentException("No se encontró ninguna editorial con ID: " + idEditorial);
    }

    public void eliminarEditorial(int idEditorial) {
        boolean eliminado = listaEditoriales.removeIf(e -> e.getIdEditorial() == idEditorial);
        if (eliminado) {
            persistencia.guardarEditoriales(listaEditoriales);
        } else {
            throw new IllegalArgumentException("No se encontró ninguna editorial con ID: " + idEditorial);
        }
    }
    //  CATEGORÍAS

    public Categoria registrarCategoria(String nombreCategoria) {
        if (nombreCategoria == null || nombreCategoria.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío.");
        }
        String limpio = nombreCategoria.trim();
        if (limpio.contains(",")) {
            throw new IllegalArgumentException("El nombre de la categoría no puede contener comas (,).");
        }
        if (buscarCategoriaPorNombre(limpio) != null) {
            throw new IllegalArgumentException("Ya existe una categoría registrada con el nombre: " + limpio);
        }
        Categoria nuevaCategoria = new Categoria(limpio);
        listaCategorias.add(nuevaCategoria);
        persistencia.guardarCategorias(listaCategorias);
        return nuevaCategoria;
    }

    public List<Categoria> getListaCategorias() {
        return listaCategorias;
    }

    public Categoria buscarCategoriaPorId(int idCategoria) {
        for (Categoria c : listaCategorias) {
            if (c.getIdCategoria() == idCategoria) return c;
        }
        return null;
    }

    public Categoria buscarCategoriaPorNombre(String nombre) {
        if (nombre == null) return null;
        for (Categoria c : listaCategorias) {
            if (c.getNombreCategoria().equalsIgnoreCase(nombre.trim())) return c;
        }
        return null;
    }
    public void editarCategoria(int idCategoria, String nombreCategoria) {
        if (nombreCategoria == null || nombreCategoria.trim().isEmpty() || nombreCategoria.contains(",")) {
            throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío ni contener comas (,).");
        }
        for (Categoria c : listaCategorias) {
            if (c.getIdCategoria() == idCategoria) {
                c.setNombreCategoria(nombreCategoria.trim());
                persistencia.guardarCategorias(listaCategorias);
                return;
            }
        }
        throw new IllegalArgumentException("No se encontró ninguna categoría con ID: " + idCategoria);
    }

    public void eliminarCategoria(int idCategoria) {
        boolean eliminado = listaCategorias.removeIf(c -> c.getIdCategoria() == idCategoria);
        if (eliminado) {
            persistencia.guardarCategorias(listaCategorias);
        } else {
            throw new IllegalArgumentException("No se encontró ninguna categoría con ID: " + idCategoria);
        }
    }

    //  COMPRAS 

    public Compra registrarCompra(Cliente cliente, List<ItemCompra> items) throws IllegalArgumentException {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío.");
        }

        Map<String, Integer> pedido = new HashMap<>();
        for (ItemCompra it : items) {
            if (it.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");
            }
            String isbn = it.getLibro().getIsbn();
            int total = pedido.merge(isbn, it.getCantidad(), Integer::sum);
            if (total > it.getLibro().getCantidadDisponible()) {
                throw new IllegalArgumentException("Stock insuficiente para \"" + it.getLibro().getTitulo()
                        + "\". Disponible: " + it.getLibro().getCantidadDisponible());
            }
        }

        for (ItemCompra it : items) {
            it.getLibro().descontarStock(it.getCantidad());
        }

        Compra compra = new Compra(cliente, items);
        listaCompras.add(compra);
        persistencia.guardarLibros(lista_virtbooks);
        persistencia.guardarCompras(listaCompras);
        return compra;
    }

    public List<Compra> getListaCompras() {
        return listaCompras;
    }

    // CARGA DE PERSISTENCIA 

    private void cargarTodoDesdePersistencia() {
        listaClientes = persistencia.cargarClientes();
        if (listaClientes == null) listaClientes = new ArrayList<>();

        listaAutores = persistencia.cargarAutores();
        if (listaAutores == null) listaAutores = new ArrayList<>();

        listaEditoriales = persistencia.cargarEditoriales();
        if (listaEditoriales == null) listaEditoriales = new ArrayList<>();

        listaCategorias = persistencia.cargarCategorias();
        if (listaCategorias == null) listaCategorias = new ArrayList<>();

        lista_virtbooks = persistencia.cargarLibros(listaAutores, listaEditoriales, listaCategorias);
        if (lista_virtbooks == null) lista_virtbooks = new ArrayList<>();

        listaCompras = persistencia.cargarCompras(listaClientes, lista_virtbooks);
        if (listaCompras == null) listaCompras = new ArrayList<>();
    }
}