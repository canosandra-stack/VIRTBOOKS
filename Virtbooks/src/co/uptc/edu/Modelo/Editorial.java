package co.uptc.edu.Modelo;

public class Editorial {
    private static int contadorED = 1;
    private int idEditorial;
    private String nombreEditorial;

    public Editorial(String nombreEditorial) {
        this.idEditorial = contadorED++;
        this.nombreEditorial = nombreEditorial;
    }
    public Editorial(int idEditorial, String nombreEditorial) {
        this.idEditorial = idEditorial;
        if (idEditorial >= contadorED) {
            contadorED = idEditorial + 1;
        }
        this.nombreEditorial = nombreEditorial;
    }

    public int getIdEditorial() { return idEditorial; }
    public String getNombreEditorial() { return nombreEditorial; }
    

    public void setNombreEditorial(String nombreEditorial) {
		this.nombreEditorial = nombreEditorial;
	}
	public static int getContadorED() {
		return contadorED;
	}
	@Override
    public String toString() {
        return nombreEditorial;
    }

    public String toCSV() {
        return idEditorial + "," + nombreEditorial;
    }
}
