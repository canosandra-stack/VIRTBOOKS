package co.uptc.edu.Modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
 
public class Compra {
    private static int contadorId = 1;
    private int idCompra;
    private Cliente cliente;
    private LocalDateTime fecha;
    private List<ItemCompra> items;
 
    //Compra nueva: asigna id y fecha actual.
    public Compra(Cliente cliente, List<ItemCompra> items) {
        this.idCompra = contadorId++;
        this.cliente = cliente;
        this.fecha = LocalDateTime.now();
        this.items = new ArrayList<>(items);
    }
 
    // Compra cargada desde archivo.
    public Compra(int idCompra, Cliente cliente, LocalDateTime fecha, List<ItemCompra> items) {
        this.idCompra = idCompra;
        if (idCompra >= contadorId) {
            contadorId = idCompra + 1;
        }
        this.cliente = cliente;
        this.fecha = fecha;
        this.items = new ArrayList<>(items);
    }
 
    public int getIdCompra() { return idCompra; }
    public Cliente getCliente() { return cliente; }
    public LocalDateTime getFecha() { return fecha; }
    public List<ItemCompra> getItems() { return items; }
 
    public int getTotalArticulos() {
        int n = 0;
        for (ItemCompra it : items) n += it.getCantidad();
        return n;
    }
 
    public double getSubtotal() {
        double s = 0;
        for (ItemCompra it : items) s += it.getSubtotal();
        return s;
    }
 
    public double getTotalIva() {
        double s = 0;
        for (ItemCompra it : items) s += it.getValorIva();
        return s;
    }
 
    public double getTotal() { return getSubtotal() + getTotalIva(); }
 
    //Una línea por ítem: idCompra,fecha,correo,isbn,cantidad,precio,iva.
    
    public List<String> toCSVLineas() {
        List<String> lineas = new ArrayList<>();
        for (ItemCompra it : items) {
            lineas.add(idCompra + "," + fecha + "," + cliente.getCorreo() + ","
                    + it.getLibro().getIsbn() + "," + it.getCantidad() + ","
                    + it.getPrecioUnitario() + "," + it.getPorcentajeIva());
        }
        return lineas;
    }
}