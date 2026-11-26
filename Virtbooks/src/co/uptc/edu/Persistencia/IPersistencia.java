package co.uptc.edu.Persistencia;

import java.util.List;
import co.uptc.edu.Modelo.*;

public interface IPersistencia {
    void guardarClientes(List<Cliente> clientes);
    List<Cliente> cargarClientes();

    void guardarAutores(List<Autor> autores);
    List<Autor> cargarAutores();

    void guardarEditoriales(List<Editorial> editoriales);
    List<Editorial> cargarEditoriales();

    void guardarCategorias(List<Categoria> categorias);
    List<Categoria> cargarCategorias();

    void guardarLibros(List<Libro> libros);
    List<Libro> cargarLibros(List<Autor> autores, List<Editorial> editoriales, List<Categoria> categorias);

    void guardarCompras(List<Compra> compras);
    List<Compra> cargarCompras(List<Cliente> clientes, List<Libro> libros);
}
