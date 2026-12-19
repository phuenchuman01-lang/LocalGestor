package Vista;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class VentanaLogin {
    private final JFrame frame;
    private final AppRouter router;
    private final JTextField txtUsuario;
    private final JPasswordField txtClave;

    public VentanaLogin(AppRouter router) {
        this.router = router;

        frame = new JFrame("LocalGestor - Inicio de Sesión");
        frame.setSize(460, 320);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(TemaUI.FONDO_PRINCIPAL);
        frame.setLayout(new BorderLayout(10, 10));

        JLabel lblTitulo = new JLabel("LocalGestor - Acceso al Laboratorio", SwingConstants.CENTER);
        lblTitulo.setFont(TemaUI.FUENTE_TITULO);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 5, 10));
        frame.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelContenedor = new JPanel(new GridBagLayout());
        JPanel panelLogin = new JPanel(new GridLayout(3, 2, 12, 16));
        panelLogin.setBorder(BorderFactory.createEmptyBorder(15, 25, 20, 25));

        panelLogin.add(new JLabel("ID Usuario:"));
        txtUsuario = new JTextField(15);
        panelLogin.add(txtUsuario);

        panelLogin.add(new JLabel("Contraseña:"));
        txtClave = new JPasswordField(15);
        panelLogin.add(txtClave);

        JButton btnRegistrar = new JButton("Crear Usuario");
        TemaUI.estilizarBoton(btnRegistrar);
        panelLogin.add(btnRegistrar);

        JButton btnIngresar = new JButton("Ingresar");
        TemaUI.estilizarBoton(btnIngresar);
        panelLogin.add(btnIngresar);

        panelContenedor.add(panelLogin);
        frame.add(panelContenedor, BorderLayout.CENTER);
        frame.getRootPane().setDefaultButton(btnIngresar);

        btnIngresar.addActionListener(e -> intentarLogin());
        btnRegistrar.addActionListener(e -> {
            frame.dispose();
            router.irAlRegistro();
        });
    }

    public void mostrarVentana() {
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void intentarLogin() {
        String user = txtUsuario.getText();
        char[] claveChars = txtClave.getPassword();
        String password = new String(claveChars);
        Arrays.fill(claveChars, '\0');

        if (router.getAuth().iniciarSesion(user, password)) {
            frame.dispose();
            router.irAlMenuPrincipal();
        } else {
            DialogoUI.mostrarMensaje(frame, "Usuario o contraseña incorrectos.", "Error de Acceso", JOptionPane.ERROR_MESSAGE);
            txtClave.setText("");
        }
    }
}