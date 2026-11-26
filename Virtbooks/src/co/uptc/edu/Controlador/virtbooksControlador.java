package co.uptc.edu.Controlador;

import co.uptc.edu.Service.LogicaVirtbooks;
import co.uptc.edu.Modelo.*;
import java.util.List;

public class virtbooksControlador {
    private LogicaVirtbooks servicio;

    public virtbooksControlador() {
        this.servicio = new LogicaVirtbooks();
    }

    // Métodos intermediarios hacia la lógica del servicio
    public Autor registrarAutor(String nombre, String apellido) {
        return servicio.registrarAutor(nombre, apellido);
    }

    public List<Autor> getListaAutores() {
        return servicio.getListaAutores();
    }

    public Editorial registrarEditorial(String nombre) {
        return servicio.registrarEditorial(nombre);
    }

    public List<Editorial> getListaEditoriales() {
        return servicio.getListaEditoriales();
    }

    public Categoria registrarCategoria(String nombre) {
        return servicio.registrarCategoria(nombre);
    }

    public List<Categoria> getListaCategorias() {
        return servicio.getListaCategorias();
    }
}
