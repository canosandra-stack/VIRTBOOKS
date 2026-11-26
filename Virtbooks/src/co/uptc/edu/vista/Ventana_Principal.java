package co.uptc.edu.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;


import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import co.uptc.edu.Service.LogicaVirtbooks;

public class Ventana_Principal extends JFrame{
	private LogicaVirtbooks controlador;
	
			public Ventana_Principal() { 
				
			controlador = new LogicaVirtbooks(100);
				
			setTitle("VIRTBOOCK");
			setSize(760, 420);
			setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	        setLocationRelativeTo(null);
	        setLayout(new BorderLayout());

	        JLabel titulo = new JLabel("VIRTBOOKS");
	        titulo.setFont(new Font("Segoe UI", Font.PLAIN, 22));
	        titulo.setHorizontalAlignment(SwingConstants.CENTER); 
	        titulo.setVerticalAlignment(SwingConstants.CENTER);   
	        titulo.setBorder(new EmptyBorder(15, 20, 15, 20)); 
	        add(titulo, BorderLayout.NORTH);
	        
	        JPanel panelBotones = new JPanel(new GridLayout(2, 3, 15, 15));
	        panelBotones.setBorder(new EmptyBorder(10, 20, 20, 20));
	            panelBotones.setBackground(Color.WHITE);
	            panelBotones.add(crearBoton("🕮 Libro", e -> accionLibro()));
	            panelBotones.add(crearBoton("👤 Cliente", e -> accionCliente()));
	            panelBotones.add(crearBoton("🤵 Autor", e -> accionAutor()));
	            panelBotones.add(crearBoton("🏢 Editorial", e -> accionEditorial()));
	            panelBotones.add(crearBoton("✔ Categoría de Libros", e -> accionCategoria()));
	            panelBotones.add(crearBoton("🛒 Compras", e -> accionCompras()));

	            add(panelBotones, BorderLayout.CENTER);
			}
		    public JButton crearBoton(String texto, ActionListener accion) {

		        JButton boton = new JButton(texto);

		        boton.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
		        boton.setHorizontalAlignment(SwingConstants.CENTER);
		        boton.setBackground(Color.WHITE);
		        boton.setForeground(new Color(45, 60, 100));
		        boton.setFocusPainted(false);
		        boton.setBorder(new LineBorder(new Color(45, 85, 190),2));
		        boton.setOpaque(true);
		        boton.addActionListener(accion);
		        return boton;
		    }
		    public void accionCliente() {
		        Ventana_Cliente vCliente = new Ventana_Cliente(controlador);
		        vCliente.setVisible(true);
		    }
		    

		    public void accionLibro() {
		    	Ventana_Libro vLibro = new Ventana_Libro(controlador);
		        vLibro.setVisible(true);
		    }

		    public void accionAutor() {
		        new DialogoAutor(this, controlador).setVisible(rootPaneCheckingEnabled);
		    }

		    public void accionEditorial() {
		        new DialogoEditorial(this, controlador).setVisible(true);
		        
		    }

		    public void accionCategoria() {
		        new DialogoCategoria(this, controlador).setVisible(true);
		        
		    }

		    public void accionCompras() {
		        if(controlador.getListaClientes().isEmpty() || controlador.getListaLibros().isEmpty()) {
		        	JOptionPane.showMessageDialog(this, "para registraruna compra nececitas agregar al menos un usuario y un libro.","Compras",JOptionPane.INFORMATION_MESSAGE);
		        	return;   		        
		        }
		        new Ventana_Compra(controlador).setVisible(true);{
		        }
		        }
		    public static void main(String[] args) {
		        try {
		            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		        } catch (Exception ignored) {}

		        SwingUtilities.invokeLater(() -> new Ventana_Principal().setVisible(true));
		    }
				}