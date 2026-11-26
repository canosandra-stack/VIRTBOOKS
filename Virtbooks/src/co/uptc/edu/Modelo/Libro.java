package co.uptc.edu.Modelo;

public class Libro {
    public enum FormatoLibro { DIGITAL, FISICO }

    private String isbn;
    private String titulo;
    private Autor autor;
    private Editorial editorial;
    private Categoria categoria;
    private int anioPublicacion;
    private int numeroPaginas;
    private double precio;
    private int cantidadDisponible;
    private FormatoLibro formato;
    private int porcentajeIva;

    public Libro(String isbn, String titulo, Autor autor, Editorial editorial, Categoria categoria,
                 int anioPublicacion, int numeroPaginas, double precio, int cantidadDisponible, 
                 FormatoLibro formato, int porcentajeIva) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.categoria = categoria;
        this.anioPublicacion = anioPublicacion;
        this.numeroPaginas = numeroPaginas;
        this.precio = precio;
        this.cantidadDisponible = cantidadDisponible;
        this.formato = formato;
        this.porcentajeIva = porcentajeIva;
    }

    public String getIsbn() { return isbn; }
    public String getTitulo() { return titulo; }
    public Autor getAutor() { return autor; }
    public Editorial getEditorial() { return editorial; }
    public Categoria getCategoria() { return categoria; }
    public int getAnioPublicacion() { return anioPublicacion; }
    public int getNumeroPaginas() { return numeroPaginas; }
    public double getPrecio() { return precio; }
    public int getCantidadDisponible() { return cantidadDisponible; }
    public FormatoLibro getFormato() { return formato; }
    public int getPorcentajeIva() { return porcentajeIva; }

    public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public void setAutor(Autor autor) {
		this.autor = autor;
	}

	public void setEditorial(Editorial editorial) {
		this.editorial = editorial;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}

	public void setAnioPublicacion(int anioPublicacion) {
		this.anioPublicacion = anioPublicacion;
	}

	public void setNumeroPaginas(int numeroPaginas) {
		this.numeroPaginas = numeroPaginas;
	}

	public void setPrecio(double precio) {
		this.precio = precio;
	}

	public void setFormato(FormatoLibro formato) {
		this.formato = formato;
	}

	public void setPorcentajeIva(int porcentajeIva) {
		this.porcentajeIva = porcentajeIva;
	}

	public void setCantidadDisponible(int cantidadDisponible) {
        this.cantidadDisponible = cantidadDisponible;
    }

    public void descontarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a descontar debe ser mayor a 0.");
        }
        if (cantidad > this.cantidadDisponible) {
            throw new IllegalArgumentException("Stock insuficiente para el libro: " + titulo);
        }
        this.cantidadDisponible -= cantidad;
    }

    @Override
    public String toString() {
        return titulo + " (" + isbn + ") - Stock: " + cantidadDisponible;
    }

    public String toCSV() {
        return isbn + "," + titulo + "," + autor.getIdAutor() + "," + editorial.getNombreEditorial() + "," + 
               categoria.getNombreCategoria() + "," + anioPublicacion + "," + numeroPaginas + "," + 
               precio + "," + cantidadDisponible + "," + formato + "," + porcentajeIva;
    }
}