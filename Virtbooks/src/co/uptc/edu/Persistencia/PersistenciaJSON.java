package co.uptc.edu.Persistencia;

import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import co.uptc.edu.Modelo.*;

public class PersistenciaJSON implements IPersistencia {

    private final Gson gson;
    private final String RUTA_CLIENTES = "clientes_virtbooks.json";
    private final String RUTA_AUTORES = "autores_virtbooks.json";
    private final String RUTA_EDITORIALES = "editorial_virtbooks.json";
    private final String RUTA_CATEGORIAS = "categoria_virtbooks.json";
    private final String RUTA_LIBROS = "libros_virtbooks.json";
    private final String RUTA_COMPRAS = "compras_virtbooks.json";

    public PersistenciaJSON() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDateTime.class,
                        (JsonSerializer<LocalDateTime>) (src, t, ctx) -> new JsonPrimitive(src.toString()))
                .registerTypeAdapter(LocalDateTime.class,
                        (JsonDeserializer<LocalDateTime>) (json, t, ctx) -> LocalDateTime.parse(json.getAsString()))
                .create();
    }

    private <T> void escribirArchivo(String ruta, List<T> lista) {
        try (Writer writer = new FileWriter(ruta)) {
            gson.toJson(lista, writer);
        } catch (IOException e) {
            System.err.println("Error escribiendo JSON (" + ruta + "): " + e.getMessage());
        }
    }

    private <T> List<T> leerArchivo(String ruta, Type tipoLista) {
        File archivo = new File(ruta);
        if (!archivo.exists()) return new ArrayList<>();
        try (Reader reader = new FileReader(archivo)) {
            List<T> datos = gson.fromJson(reader, tipoLista);
            return datos != null ? datos : new ArrayList<>();
        } catch (IOException e) {
            System.err.println("Error leyendo JSON (" + ruta + "): " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public void guardarClientes(List<Cliente> clientes) { escribirArchivo(RUTA_CLIENTES, clientes); }

    @Override
    public List<Cliente> cargarClientes() {
        return leerArchivo(RUTA_CLIENTES, new TypeToken<ArrayList<Cliente>>() {}.getType());
    }

    @Override
    public void guardarAutores(List<Autor> autores) { escribirArchivo(RUTA_AUTORES, autores); }

    @Override
    public List<Autor> cargarAutores() {
        return leerArchivo(RUTA_AUTORES, new TypeToken<ArrayList<Autor>>() {}.getType());
    }

    @Override
    public void guardarEditoriales(List<Editorial> editoriales) { escribirArchivo(RUTA_EDITORIALES, editoriales); }

    @Override
    public List<Editorial> cargarEditoriales() {
        return leerArchivo(RUTA_EDITORIALES, new TypeToken<ArrayList<Editorial>>() {}.getType());
    }

    @Override
    public void guardarCategorias(List<Categoria> categorias) { escribirArchivo(RUTA_CATEGORIAS, categorias); }

    @Override
    public List<Categoria> cargarCategorias() {
        return leerArchivo(RUTA_CATEGORIAS, new TypeToken<ArrayList<Categoria>>() {}.getType());
    }

    @Override
    public void guardarLibros(List<Libro> libros) { escribirArchivo(RUTA_LIBROS, libros); }

    @Override
    public List<Libro> cargarLibros(List<Autor> a, List<Editorial> e, List<Categoria> c) {
        return leerArchivo(RUTA_LIBROS, new TypeToken<ArrayList<Libro>>() {}.getType());
    }

    @Override
    public void guardarCompras(List<Compra> compras) { escribirArchivo(RUTA_COMPRAS, compras); }

    @Override
    public List<Compra> cargarCompras(List<Cliente> cl, List<Libro> l) {
        return leerArchivo(RUTA_COMPRAS, new TypeToken<ArrayList<Compra>>() {}.getType());
    }
}