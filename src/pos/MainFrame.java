package pos;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private InventarioController inventarioController;
    private VentasController ventasController;
    private JTabbedPane tabbedPane;
    private Usuario usuarioActual;

    public MainFrame(Usuario usuario) {
        this.usuarioActual = usuario;
        inventarioController = new InventarioController();
        ventasController = new VentasController(inventarioController);

        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("Sistema POS - " + usuarioActual.getNombreCompleto() + 
                " (" + (usuarioActual.esDueno() ? "DUEÑO" : "CAJERO") + ")");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void inicializarComponentes() {
        crearBarraMenu();

        tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Ventas", new VentasPanel(inventarioController, ventasController));

        if (usuarioActual.esDueno()) {
            tabbedPane.addTab("📦 Inventario", new InventarioPanel(inventarioController));
            tabbedPane.addTab("📊 Reportes", new ReportesPanel(ventasController));
            tabbedPane.addTab("↩️ Devoluciones", new DevolucionesPanel(ventasController));
        } else {
   
            JPanel panelRestringido = new JPanel(new BorderLayout());
            panelRestringido.setBackground(new Color(245, 245, 245));
            
            JLabel lblMensaje = new JLabel(
                "<html><div style='text-align: center; padding: 50px;'>" +
                "<h1 style='color: #dc3545;'>🔒 ACCESO RESTRINGIDO</h1>" +
                "<p style='font-size: 14px; color: #666;'>Solo el dueño puede acceder a esta sección</p>" +
                "<p style='font-size: 12px; color: #999; margin-top: 20px;'>Si necesita acceso, contacte al administrador</p>" +
                "</div></html>",
                SwingConstants.CENTER
            );
            lblMensaje.setFont(new Font("Arial", Font.PLAIN, 14));
            panelRestringido.add(lblMensaje, BorderLayout.CENTER);
            
            tabbedPane.addTab("🔒 Inventario", panelRestringido);
            
            JPanel panelRestringido2 = new JPanel(new BorderLayout());
            panelRestringido2.setBackground(new Color(245, 245, 245));
            panelRestringido2.add(new JLabel(lblMensaje.getText(), SwingConstants.CENTER), BorderLayout.CENTER);
            tabbedPane.addTab("🔒 Reportes", panelRestringido2);
            
            JPanel panelRestringido3 = new JPanel(new BorderLayout());
            panelRestringido3.setBackground(new Color(245, 245, 245));
            panelRestringido3.add(new JLabel(lblMensaje.getText(), SwingConstants.CENTER), BorderLayout.CENTER);
            tabbedPane.addTab("🔒 Devoluciones", panelRestringido3);
        }

        add(tabbedPane);
    }

    private void crearBarraMenu() {
        JMenuBar menuBar = new JMenuBar();

        // Menú Archivo
        JMenu menuArchivo = new JMenu("Archivo");
        
        JMenuItem itemCerrarSesion = new JMenuItem("Cerrar Sesión");
        itemCerrarSesion.addActionListener(e -> cerrarSesion());
        menuArchivo.add(itemCerrarSesion);
        
        menuArchivo.addSeparator();
        
        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(e -> System.exit(0));
        menuArchivo.add(itemSalir);
        
        menuBar.add(menuArchivo);

        // Menú Usuario
        JMenu menuUsuario = new JMenu("Usuario");
        
        JMenuItem itemPerfil = new JMenuItem("Mi Perfil");
        itemPerfil.addActionListener(e -> mostrarPerfil());
        menuUsuario.add(itemPerfil);
        
        JMenuItem itemCambiarPass = new JMenuItem("Cambiar Contraseña");
        itemCambiarPass.addActionListener(e -> cambiarPassword());
        menuUsuario.add(itemCambiarPass);
        
        menuBar.add(menuUsuario);

        // Menú Ayuda
        JMenu menuAyuda = new JMenu("Ayuda");
        
        JMenuItem itemAcercaDe = new JMenuItem("Acerca de");
        itemAcercaDe.addActionListener(e -> mostrarAcercaDe());
        menuAyuda.add(itemAcercaDe);
        
        menuBar.add(menuAyuda);

        setJMenuBar(menuBar);
    }

    private void cerrarSesion() {
        int confirmar = JOptionPane.showConfirmDialog(this,
            "¿Está seguro que desea cerrar sesión?",
            "Confirmar",
            JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            this.dispose();
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        }
    }

    private void mostrarPerfil() {
        String mensaje = String.format(
            "👤 INFORMACIÓN DEL USUARIO\n\n" +
            "Usuario: %s\n" +
            "Nombre: %s\n" +
            "Tipo: %s\n" +
            "Estado: %s",
            usuarioActual.getNombreUsuario(),
            usuarioActual.getNombreCompleto(),
            usuarioActual.esDueno() ? "DUEÑO" : "CAJERO",
            usuarioActual.isActivo() ? "Activo" : "Inactivo"
        );

        JOptionPane.showMessageDialog(this, mensaje, "Mi Perfil", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void cambiarPassword() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        JPasswordField txtAntigua = new JPasswordField();
        JPasswordField txtNueva = new JPasswordField();
        JPasswordField txtConfirmar = new JPasswordField();

        panel.add(new JLabel("Contraseña actual:"));
        panel.add(txtAntigua);
        panel.add(new JLabel("Nueva contraseña:"));
        panel.add(txtNueva);
        panel.add(new JLabel("Confirmar nueva:"));
        panel.add(txtConfirmar);

        int result = JOptionPane.showConfirmDialog(this, panel, 
            "Cambiar Contraseña", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String antigua = new String(txtAntigua.getPassword());
            String nueva = new String(txtNueva.getPassword());
            String confirmar = new String(txtConfirmar.getPassword());

            if (!nueva.equals(confirmar)) {
                JOptionPane.showMessageDialog(this, 
                    "Las contraseñas nuevas no coinciden", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (nueva.length() < 6) {
                JOptionPane.showMessageDialog(this, 
                    "La contraseña debe tener al menos 6 caracteres", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            UsuarioDAO usuarioDAO = new UsuarioDAO();
            if (usuarioDAO.cambiarPassword(usuarioActual.getNombreUsuario(), antigua, nueva)) {
                JOptionPane.showMessageDialog(this, 
                    "Contraseña cambiada exitosamente", 
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Error: Contraseña actual incorrecta", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarAcercaDe() {
        String mensaje = 
            "📦 SISTEMA POS - ABARROTES\n\n" +
            "Versión: 1.0\n" +
            "Desarrollado en Java Swing\n" +
            "Arquitectura: MVC\n" +
            "Base de Datos: SQL Server\n\n" +
            "© 2024 - Todos los derechos reservados";

        JOptionPane.showMessageDialog(this, mensaje, "Acerca de", 
            JOptionPane.INFORMATION_MESSAGE);
    }
}