package co.uptc.edu.Modelo;

public class Categoria {
    private static int contadorCT = 1;
    private int idCategoria;
    private String nombreCategoria;

    public Categoria(String nombreCategoria) {
        this.idCategoria = contadorCT++;
        this.nombreCategoria = nombreCategoria;
    }

    public Categoria(int idCategoria, String nombreCategoria) {
        this.idCategoria = idCategoria;
        if (idCategoria >= contadorCT) {
            contadorCT = idCategoria + 1;
        }
        this.nombreCategoria = nombreCategoria;
    }

    public int getIdCategoria() { return idCategoria; }
    public String getNombreCategoria() { return nombreCategoria; }
    

    public static void setContadorCT(int contadorCT) {
		Categoria.contadorCT = contadorCT;
	}

	public void setIdCategoria(int idCategoria) {
		this.idCategoria = idCategoria;
	}

	public void setNombreCategoria(String nombreCategoria) {
		this.nombreCategoria = nombreCategoria;
	}

	@Override
    public String toString() {
        return nombreCategoria;
    }

    public String toCSV() {
        return idCategoria + "," + nombreCategoria;
    }
}
	
