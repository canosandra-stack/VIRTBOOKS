package co.uptc.edu.Modelo;

public class ItemCompra {
    private Libro libro;
    private int cantidad;
    private double precioUnitario;
    private int porcentajeIva;
 
    public ItemCompra(Libro libro, int cantidad) {
        this(libro, cantidad, libro.getPrecio(), libro.getPorcentajeIva());
    }
 
    public ItemCompra(Libro libro, int cantidad, double precioUnitario, int porcentajeIva) {
        this.libro = libro;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.porcentajeIva = porcentajeIva;
    }
 
    public Libro getLibro() { return libro; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public int getPorcentajeIva() { return porcentajeIva; }
 
    public void sumarCantidad(int extra) { this.cantidad += extra; }
 
    //Precio por cantidad, sin IVA.
    public double getSubtotal() { return precioUnitario * cantidad; }
 
    public double getValorIva() { return getSubtotal() * porcentajeIva / 100.0; }
 
    public double getTotal() { return getSubtotal() + getValorIva(); }
}