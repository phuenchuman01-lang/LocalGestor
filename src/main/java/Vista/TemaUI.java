package Vista;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TemaUI {
    public static final Color FONDO_PRINCIPAL = new Color(36, 38, 50);
    public static final Color FONDO_PANEL = new Color(46, 49, 64);
    public static final Color AZUL_OSCURO = new Color(65, 78, 112);
    public static final Color AZUL_HOVER = new Color(82, 99, 140);
    public static final Color AZUL_CLARO_BORDE = new Color(108, 128, 170);
    public static final Color TEXTO_CLARO = new Color(235, 238, 245);
    public static final Color TEXTO_SECUNDARIO = new Color(185, 192, 210);
    public static final Color FONDO_INPUT = new Color(54, 57, 74);

    public static final Color VERDE_DISPONIBLE = new Color(42, 112, 72);
    public static final Color VERDE_HOVER = new Color(52, 134, 87);
    public static final Color ROJO_OCUPADA = new Color(132, 48, 58);
    public static final Color ROJO_HOVER = new Color(156, 58, 70);

    public static final Font FUENTE_TITULO = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FUENTE_SUBTITULO = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FUENTE_NORMAL = new Font("SansSerif", Font.PLAIN, 13);

    public static void aplicarTemaGlobal() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("swing.boldMetal", Boolean.FALSE);

            Border bordeInput = BorderFactory.createCompoundBorder(
                    new LineBorder(AZUL_CLARO_BORDE, 1),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)
            );
            Border bordeBoton = BorderFactory.createCompoundBorder(
                    new LineBorder(AZUL_CLARO_BORDE, 1),
                    BorderFactory.createEmptyBorder(7, 16, 7, 16)
            );

            UIManager.put("Panel.background", new ColorUIResource(FONDO_PRINCIPAL));
            UIManager.put("Viewport.background", new ColorUIResource(FONDO_PRINCIPAL));
            UIManager.put("OptionPane.background", new ColorUIResource(FONDO_PRINCIPAL));
            UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXTO_CLARO));
            UIManager.put("Label.foreground", new ColorUIResource(TEXTO_CLARO));
            UIManager.put("Label.font", FUENTE_NORMAL);

            UIManager.put("Button.gradient", null);
            UIManager.put("Button.rollover", Boolean.FALSE);
            UIManager.put("Button.select", new ColorUIResource(AZUL_OSCURO.darker()));
            UIManager.put("Button.background", new ColorUIResource(AZUL_OSCURO));
            UIManager.put("Button.foreground", new ColorUIResource(TEXTO_CLARO));
            UIManager.put("Button.focus", new ColorUIResource(new Color(0, 0, 0, 0)));
            UIManager.put("Button.border", bordeBoton);
            UIManager.put("Button.font", new Font("SansSerif", Font.BOLD, 13));

            UIManager.put("TextField.background", new ColorUIResource(FONDO_INPUT));
            UIManager.put("TextField.foreground", new ColorUIResource(TEXTO_CLARO));
            UIManager.put("TextField.caretForeground", new ColorUIResource(TEXTO_CLARO));
            UIManager.put("TextField.border", bordeInput);
            UIManager.put("TextField.font", FUENTE_NORMAL);

            UIManager.put("PasswordField.background", new ColorUIResource(FONDO_INPUT));
            UIManager.put("PasswordField.foreground", new ColorUIResource(TEXTO_CLARO));
            UIManager.put("PasswordField.caretForeground", new ColorUIResource(TEXTO_CLARO));
            UIManager.put("PasswordField.border", bordeInput);
            UIManager.put("PasswordField.font", FUENTE_NORMAL);

            UIManager.put("ComboBox.background", new ColorUIResource(FONDO_INPUT));
            UIManager.put("ComboBox.foreground", new ColorUIResource(TEXTO_CLARO));
            UIManager.put("ComboBox.selectionBackground", new ColorUIResource(AZUL_OSCURO));
            UIManager.put("ComboBox.selectionForeground", new ColorUIResource(TEXTO_CLARO));

            UIManager.put("List.background", new ColorUIResource(FONDO_INPUT));
            UIManager.put("List.foreground", new ColorUIResource(TEXTO_CLARO));
            UIManager.put("List.selectionBackground", new ColorUIResource(AZUL_OSCURO));
            UIManager.put("List.selectionForeground", new ColorUIResource(TEXTO_CLARO));

            UIManager.put("ScrollPane.background", new ColorUIResource(FONDO_PRINCIPAL));
            UIManager.put("ScrollPane.border", new LineBorder(AZUL_CLARO_BORDE, 1));
        } catch (Exception e) {
            System.err.println("Error al aplicar TemaUI: " + e.getMessage());
        }
    }

    public static void estilizarBoton(JButton btn) {
        aplicarEstiloInteractivo(btn, AZUL_OSCURO, AZUL_HOVER);
    }

    public static void estilizarBotonCasilla(JButton btn, boolean disponible) {
        Color base = disponible ? VERDE_DISPONIBLE : ROJO_OCUPADA;
        Color hover = disponible ? VERDE_HOVER : ROJO_HOVER;
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(AZUL_CLARO_BORDE, 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        aplicarEstiloInteractivo(btn, base, hover);
    }

    private static void aplicarEstiloInteractivo(JButton btn, Color colorBase, Color colorHover) {
        btn.setOpaque(true);
        btn.setBackground(colorBase);
        btn.setForeground(TEXTO_CLARO);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(colorHover);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(colorBase);
            }
        });
    }
}