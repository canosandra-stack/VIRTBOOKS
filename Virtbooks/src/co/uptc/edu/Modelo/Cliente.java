package co.uptc.edu.Modelo;



public class Cliente {
	public enum  TipoCliente{ Regular,Premium;}
	private TipoCliente tipoCliente;
	private String tipoDocumento;
	private int documento;
	private String nombre;
	private String direccion;
	private String correo;
	private long telefono;


	public Cliente(TipoCliente tipoCliente, String tipoDocumento,int documento,String nombre, String direccion,String correo, long telefono) {
		this.tipoCliente = TipoCliente.Regular;
		this.tipoDocumento = tipoDocumento;
		this.documento = documento;
		this.nombre = nombre;
		this.direccion= direccion;
		this.correo = correo;
		this.telefono = telefono;
	}


	public TipoCliente getTipoCliente() {
		return tipoCliente;
	}


	public void setTipoCliente(TipoCliente tipoCliente) {
		this.tipoCliente = tipoCliente;
	}


	public String getTipoDocumento() {
		return tipoDocumento;
	}


	public int getDocumento() {
		return documento;
	}

	public void setTipoDocumento(String tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}


	public void setDocumento(int documento) {
		this.documento = documento;
	}


	public String getNombre() {
		return nombre;
	}


	public void setNombre(String nombre) {
		this.nombre = nombre;
	}


	public String getDireccion() {
		return direccion;
	}


	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}


	public String getCorreo() {
		return correo;
	}

	public long getTelefono() {
		return telefono;
	}


	public void setTelefono(long telefono) {
		this.telefono = telefono;
	}
	   public String toCSV() {
	        return  tipoDocumento +  ","+ documento + "," +   nombre + "," + direccion + "," + correo + "," +   telefono; 
	    }
	}