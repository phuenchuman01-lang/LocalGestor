package Vista;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

public class DialogoUI {

    public static void mostrarMensaje(Component padre, String mensaje, String titulo, int tipoMensaje) {
        JOptionPane pane = new JOptionPane(mensaje, tipoMensaje);
        JDialog dialog = pane.createDialog(padre, titulo);
        estilizarComponentes(dialog.getContentPane());
        dialog.setVisible(true);
    }

    public static Optional<String> mostrarInput(Component padre, String mensaje, String titulo) {
        JTextField txt = new JTextField(18);
        Object[] msg = {mensaje, txt};
        JOptionPane pane = new JOptionPane(msg, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
        JDialog dialog = pane.createDialog(padre, titulo);
        estilizarComponentes(dialog.getContentPane());
        dialog.setVisible(true);

        if (esConfirmacionOk(pane.getValue())) {
            return Optional.of(txt.getText());
        }
        return Optional.empty();
    }

    public static int mostrarConfirmacion(Component padre, String mensaje, String titulo, int opcionTipo) {
        JOptionPane pane = new JOptionPane(mensaje, JOptionPane.QUESTION_MESSAGE, opcionTipo);
        JDialog dialog = pane.createDialog(padre, titulo);
        estilizarComponentes(dialog.getContentPane());
        dialog.setVisible(true);

        if (pane.getValue() instanceof Integer opcion) {
            return opcion;
        }
        return JOptionPane.CLOSED_OPTION;
    }

    public static Optional<String> mostrarCombo(Component padre, String mensaje, String titulo, Object[] opciones) {
        JComboBox<Object> combo = new JComboBox<>(opciones);
        combo.setBackground(TemaUI.FONDO_INPUT);
        combo.setForeground(TemaUI.TEXTO_CLARO);
        combo.setBorder(BorderFactory.createLineBorder(TemaUI.AZUL_CLARO_BORDE));

        Object[] msg = {mensaje, combo};
        JOptionPane pane = new JOptionPane(msg, JOptionPane.QUESTION_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
        JDialog dialog = pane.createDialog(padre, titulo);
        estilizarComponentes(dialog.getContentPane());
        dialog.setVisible(true);

        if (esConfirmacionOk(pane.getValue()) && combo.getSelectedItem() != null) {
            return Optional.of(String.valueOf(combo.getSelectedItem()));
        }
        return Optional.empty();
    }

    public static int mostrarFormulario(Component padre, String titulo, Object[] campos) {
        JOptionPane pane = new JOptionPane(campos, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
        JDialog dialog = pane.createDialog(padre, titulo);
        estilizarComponentes(dialog.getContentPane());
        dialog.setVisible(true);

        return esConfirmacionOk(pane.getValue()) ? JOptionPane.OK_OPTION : JOptionPane.CANCEL_OPTION;
    }

    public static void mostrarComponente(Component padre, String titulo, Component componente) {
        JOptionPane pane = new JOptionPane(componente, JOptionPane.PLAIN_MESSAGE);
        JDialog dialog = pane.createDialog(padre, titulo);
        estilizarComponentes(dialog.getContentPane());
        dialog.setVisible(true);
    }

    private static boolean esConfirmacionOk(Object valor) {
        return valor instanceof Integer opcion && opcion == JOptionPane.OK_OPTION;
    }

    private static void estilizarComponentes(Component comp) {
        if (comp instanceof JButton btn) {
            TemaUI.estilizarBoton(btn);
        } else if (comp instanceof JLabel lbl) {
            lbl.setForeground(TemaUI.TEXTO_CLARO);
        } else if (comp instanceof JTextField || comp instanceof JPasswordField || comp instanceof JList || comp instanceof JComboBox) {
            comp.setBackground(TemaUI.FONDO_INPUT);
            comp.setForeground(TemaUI.TEXTO_CLARO);
        } else if (comp instanceof JPanel panel) {
            panel.setBackground(TemaUI.FONDO_PRINCIPAL);
            for (Component hijo : panel.getComponents()) {
                estilizarComponentes(hijo);
            }
        } else if (comp instanceof Container container) {
            for (Component hijo : container.getComponents()) {
                estilizarComponentes(hijo);
            }
        }
    }
}