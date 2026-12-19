package Vista;

import Modelo.RolUsuario;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class VentanaRegistro {
    private final JFrame frame;
    private final AppRouter router;
    private final JTextField txtIdUsuario;
    private final JTextField txtNombre;
    private final JPasswordField txtClave;

    public VentanaRegistro(AppRouter router) {
        this.router = router;

        frame = new JFrame("LocalGestor - Registro de Usuario");
        frame.setSize(460, 340);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(TemaUI.FONDO_PRINCIPAL);
        frame.setLayout(new BorderLayout(10, 10));

        JLabel lblTitulo = new JLabel("Crear Cuenta de Estudiante", SwingConstants.CENTER);
        lblTitulo.setFont(TemaUI.FUENTE_TITULO);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 5, 10));
        frame.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelContenedor = new JPanel(new GridBagLayout());
        JPanel panel = new JPanel(new GridLayout(4, 2, 12, 14));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 25, 20, 25));

        panel.add(new JLabel("ID Usuario (Username):"));
        txtIdUsuario = new JTextField(15);
        panel.add(txtIdUsuario);

        panel.add(new JLabel("Nombre Completo:"));
        txtNombre = new JTextField(15);
        panel.add(txtNombre);

        panel.add(new JLabel("Contraseña:"));
        txtClave = new JPasswordField(15);
        panel.add(txtClave);

        JButton btnVolver = new JButton("Volver");
        TemaUI.estilizarBoton(btnVolver);
        panel.add(btnVolver);

        JButton btnRegistrar = new JButton("Registrar");
        TemaUI.estilizarBoton(btnRegistrar);
        panel.add(btnRegistrar);

        panelContenedor.add(panel);
        frame.add(panelContenedor, BorderLayout.CENTER);
        frame.getRootPane().setDefaultButton(btnRegistrar);

        btnVolver.addActionListener(e -> {
            frame.dispose();
            router.irAlLogin();
        });

        btnRegistrar.addActionListener(e -> intentarRegistro());
    }

    public void mostrarVentana() {
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void intentarRegistro() {
        char[] claveChars = txtClave.getPassword();
        try {
            String id = txtIdUsuario.getText();
            String nombre = txtNombre.getText();
            String pass = new String(claveChars);

            router.getAuth().registrarUsuario(id, nombre, pass, RolUsuario.USUARIO);
            DialogoUI.mostrarMensaje(frame, "¡Usuario registrado exitosamente!", "Registro Completado", JOptionPane.INFORMATION_MESSAGE);
            frame.dispose();
            router.irAlLogin();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            DialogoUI.mostrarMensaje(frame, ex.getMessage(), "Error de Registro", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(claveChars, '\0');
        }
    }
}