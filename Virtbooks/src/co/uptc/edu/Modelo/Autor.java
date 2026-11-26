package co.uptc.edu.Modelo;

public class Autor {
    private static int contadorId = 1;
    private int idAutor;
    private String nombre;
    private String apellido;

    public Autor(String nombre, String apellido) {
        this.idAutor = contadorId++;
        this.nombre = nombre;
        this.apellido = apellido;
    }

    public Autor(int idAutor, String nombres, String apellidos) {
        this.idAutor = idAutor;
        if (idAutor >= contadorId) {
            contadorId = idAutor + 1;
        }
        this.nombre = nombres;
        this.apellido = apellidos;
    }
    public int getIdAutor() { return idAutor; }
    
    public void setIdAutor(int idAutor) {
		this.idAutor = idAutor;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public void setApellido(String apellido) {
		this.apellido = apellido;
	}

	public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }

    @Override
    public String toString() {
        return nombre + " " + apellido;
    }

    public String toCSV() {
        return idAutor + "," + nombre + "," + apellido;
    }
}
