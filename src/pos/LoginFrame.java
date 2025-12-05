package pos;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private UsuarioDAO usuarioDAO;

    public LoginFrame() {
        usuarioDAO = new UsuarioDAO();
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("Sistema POS - Inicio de Sesión");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
    }

    private void inicializarComponentes() {
        // Panel principal
        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        panelPrincipal.setBackground(new Color(245, 245, 245));

        // TÍTULO
        JLabel lblTitulo = new JLabel("SISTEMA POS - ABARROTES");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(0, 102, 204));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelPrincipal.add(lblTitulo);

        panelPrincipal.add(Box.createVerticalStrut(10));

        JLabel lblSubtitulo = new JLabel("Inicio de Sesión");
        lblSubtitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        lblSubtitulo.setForeground(Color.GRAY);
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelPrincipal.add(lblSubtitulo);

        panelPrincipal.add(Box.createVerticalStrut(30));

        // FORMULARIO
        JPanel panelForm = new JPanel(new GridLayout(4, 1, 10, 15));
        panelForm.setBackground(Color.WHITE);
        panelForm.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));

        // Usuario
        JLabel lblUsuario = new JLabel("Usuario:");
        lblUsuario.setFont(new Font("Arial", Font.BOLD, 13));
        panelForm.add(lblUsuario);

        txtUsuario = new JTextField();
        txtUsuario.setFont(new Font("Arial", Font.PLAIN, 14));
        txtUsuario.setPreferredSize(new Dimension(250, 35));
        panelForm.add(txtUsuario);

        // Contraseña
        JLabel lblPassword = new JLabel("Contraseña:");
        lblPassword.setFont(new Font("Arial", Font.BOLD, 13));
        panelForm.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        txtPassword.setPreferredSize(new Dimension(250, 35));
        panelForm.add(txtPassword);

        panelPrincipal.add(panelForm);

        panelPrincipal.add(Box.createVerticalStrut(20));

        // BOTONES
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panelBotones.setBackground(new Color(245, 245, 245));

        btnLogin = new JButton("Iniciar Sesión");
        btnLogin.setPreferredSize(new Dimension(150, 40));
        btnLogin.setBackground(new Color(0, 123, 255));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 13));
        btnLogin.setFocusPainted(false);
        btnLogin.addActionListener(e -> iniciarSesion());
        panelBotones.add(btnLogin);

        JButton btnSalir = new JButton("Salir");
        btnSalir.setPreferredSize(new Dimension(150, 40));
        btnSalir.setFont(new Font("Arial", Font.BOLD, 13));
        btnSalir.setFocusPainted(false);
        btnSalir.addActionListener(e -> System.exit(0));
        panelBotones.add(btnSalir);

        panelPrincipal.add(panelBotones);

        panelPrincipal.add(Box.createVerticalStrut(20));

        // INFORMACIÓN
        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.setBackground(new Color(255, 255, 220));
        panelInfo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 100)),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel lblInfoTitulo = new JLabel("Usuarios de Prueba:");
        lblInfoTitulo.setFont(new Font("Arial", Font.BOLD, 12));
        lblInfoTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelInfo.add(lblInfoTitulo);

        panelInfo.add(Box.createVerticalStrut(5));

        JLabel lblInfo1 = new JLabel("DUEÑO: admin / admin123");
        lblInfo1.setFont(new Font("Arial", Font.PLAIN, 11));
        lblInfo1.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelInfo.add(lblInfo1);

        JLabel lblInfo2 = new JLabel("CAJERO: cajero1 / cajero123");
        lblInfo2.setFont(new Font("Arial", Font.PLAIN, 11));
        lblInfo2.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelInfo.add(lblInfo2);

        panelPrincipal.add(panelInfo);

        add(panelPrincipal);

        // Eventos de teclado
        txtUsuario.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    txtPassword.requestFocus();
                }
            }
        });

        txtPassword.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    iniciarSesion();
                }
            }
        });
    }

    private void iniciarSesion() {
        String usuario = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (usuario.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Por favor ingrese usuario y contraseña", 
                "Campos vacíos", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        Usuario usuarioAutenticado = usuarioDAO.autenticar(usuario, password);

        if (usuarioAutenticado != null) {
            JOptionPane.showMessageDialog(this, 
                "Bienvenido " + usuarioAutenticado.getNombreCompleto() + "\n" +
                "Tipo: " + (usuarioAutenticado.esDueno() ? "DUEÑO" : "CAJERO"), 
                "Inicio exitoso", 
                JOptionPane.INFORMATION_MESSAGE);
            
            this.dispose();
            SwingUtilities.invokeLater(() -> {
                MainFrame mainFrame = new MainFrame(usuarioAutenticado);
                mainFrame.setVisible(true);
            });
        } else {
            JOptionPane.showMessageDialog(this, 
                "Usuario o contraseña incorrectos\n\n" +
                "Verifique sus credenciales e intente nuevamente", 
                "Error de autenticación", 
                JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtUsuario.requestFocus();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame();
            frame.setVisible(true);
        });
    }
}