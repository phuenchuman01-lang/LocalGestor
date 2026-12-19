package Vista;

import Controlador.GuardiaCasilla;
import Modelo.Casilla;
import Modelo.Item;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MenuEstudiante {
    private final JFrame frame = new JFrame("Panel de Usuario - LocalGestor");
    private final AppRouter router;
    private final JPanel panelCentro;

    public MenuEstudiante(AppRouter router) {
        this.router = router;

        frame.setSize(620, 440);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(TemaUI.FONDO_PRINCIPAL);
        frame.setLayout(new BorderLayout(10, 10));

        var usuarioActual = router.getAuth().obtenerUsuarioActualObligatorio();
        JLabel titulo = new JLabel(
                "Bienvenido: " + usuarioActual.getNombre() + " (" + usuarioActual.getIdUsuario() + ")",
                SwingConstants.CENTER
        );
        titulo.setFont(TemaUI.FUENTE_TITULO);
        titulo.setBorder(BorderFactory.createEmptyBorder(18, 10, 10, 10));
        frame.add(titulo, BorderLayout.NORTH);

        panelCentro = new JPanel(new GridBagLayout());
        frame.add(panelCentro, BorderLayout.CENTER);

        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 14));

        JButton btnBuscarItem = new JButton("Buscar Ubicación de un Objeto");
        TemaUI.estilizarBoton(btnBuscarItem);
        btnBuscarItem.addActionListener(e -> buscarObjeto());

        JButton btnCerrarSesion = new JButton("Cerrar Sesión");
        TemaUI.estilizarBoton(btnCerrarSesion);
        btnCerrarSesion.addActionListener(e -> {
            router.getAuth().cerrarSesion();
            frame.dispose();
            router.irAlLogin();
        });

        panelSur.add(btnBuscarItem);
        panelSur.add(btnCerrarSesion);
        frame.add(panelSur, BorderLayout.SOUTH);

        cargarOpcionesCasilla();
    }

    private void buscarObjeto() {
        Optional<String> nombreOpt = DialogoUI.mostrarInput(
                frame, "Ingrese el nombre del objeto a localizar:", "Búsqueda en Laboratorio"
        );
        if (nombreOpt.isEmpty()) {
            return;
        }
        try {
            List<GuardiaCasilla.ResultadoBusqueda> resultados =
                    router.getUserCtrl().buscarUbicacionItem(nombreOpt.get());

            if (resultados.isEmpty()) {
                DialogoUI.mostrarMensaje(
                        frame,
                        "No se encontró ningún objeto que coincida con '" + nombreOpt.get().trim() + "'.",
                        "Búsqueda en Laboratorio",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            StringBuilder mensaje = new StringBuilder("Coincidencias encontradas:\n\n");
            for (GuardiaCasilla.ResultadoBusqueda r : resultados) {
                mensaje.append("• Casilla ")
                        .append(r.idCasilla())
                        .append(" → ")
                        .append(r.item().getNombre())
                        .append(" (Cantidad: ")
                        .append(r.item().getCantidad())
                        .append(")\n");
            }
            DialogoUI.mostrarMensaje(frame, mensaje.toString(), "Búsqueda en Laboratorio", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            DialogoUI.mostrarMensaje(frame, ex.getMessage(), "Error de Búsqueda", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void cargarOpcionesCasilla() {
        panelCentro.removeAll();
        String miId = router.getAuth().obtenerUsuarioActualObligatorio().getIdUsuario();
        Optional<Casilla> miCasillaOpt = router.getUserCtrl().buscarCasillaPorUsuario(miId);

        if (miCasillaOpt.isEmpty()) {
            JButton btnRegistrar = new JButton("Reclamar Casilla Disponible");
            btnRegistrar.setFont(TemaUI.FUENTE_SUBTITULO);
            TemaUI.estilizarBoton(btnRegistrar);
            btnRegistrar.addActionListener(e -> mostrarVentanaReclamo());
            panelCentro.add(btnRegistrar);
        } else {
            Casilla miCasilla = miCasillaOpt.get();
            JButton btnAdministrar = new JButton("Administrar Mi Casilla (" + miCasilla.getIdCasilla() + ")");
            btnAdministrar.setFont(TemaUI.FUENTE_SUBTITULO);
            TemaUI.estilizarBoton(btnAdministrar);
            btnAdministrar.addActionListener(e -> mostrarVentanaAdministracion(miCasilla));
            panelCentro.add(btnAdministrar);
        }
        panelCentro.revalidate();
        panelCentro.repaint();
    }

    private void mostrarVentanaReclamo() {
        List<String> opciones = new ArrayList<>();
        for (Casilla c : router.getUserCtrl().obtenerTodasLasCasillas()) {
            opciones.add(c.getIdCasilla() + (c.estaDisponible() ? " - DISPONIBLE" : " - OCUPADA"));
        }

        if (opciones.isEmpty()) {
            DialogoUI.mostrarMensaje(frame, "No hay casillas creadas en el sistema.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Optional<String> seleccionOpt = DialogoUI.mostrarCombo(
                frame, "Selecciona una casilla disponible:", "Inventario de Casillas", opciones.toArray()
        );

        if (seleccionOpt.isPresent()) {
            String idCasilla = seleccionOpt.get().split(" - ")[0].trim();
            String miId = router.getAuth().obtenerUsuarioActualObligatorio().getIdUsuario();
            try {
                router.getUserCtrl().reclamarCasilla(idCasilla, miId);
                DialogoUI.mostrarMensaje(frame, "¡Casilla " + idCasilla + " asignada a tu cuenta!", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarOpcionesCasilla();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                DialogoUI.mostrarMensaje(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarVentanaAdministracion(Casilla casilla) {
        String miId = router.getAuth().obtenerUsuarioActualObligatorio().getIdUsuario();
        JDialog dialog = new JDialog(frame, "Administrando Casilla " + casilla.getIdCasilla(), true);
        dialog.setSize(450, 350);
        dialog.getContentPane().setBackground(TemaUI.FONDO_PRINCIPAL);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setLocationRelativeTo(frame);

        JLabel lblTitulo = new JLabel("Objetos en tu casilla " + casilla.getIdCasilla(), SwingConstants.CENTER);
        lblTitulo.setFont(TemaUI.FUENTE_SUBTITULO);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(12, 10, 4, 10));
        dialog.add(lblTitulo, BorderLayout.NORTH);

        DefaultListModel<Item> modeloLista = new DefaultListModel<>();
        for (Item item : casilla.getItems()) {
            modeloLista.addElement(item);
        }
        JList<Item> listaItems = new JList<>(modeloLista);
        JScrollPane scrollItems = new JScrollPane(listaItems);
        scrollItems.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        dialog.add(scrollItems, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new GridLayout(2, 2, 8, 8));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        JButton btnAgregar = new JButton("Guardar Objeto");
        TemaUI.estilizarBoton(btnAgregar);
        JButton btnQuitar = new JButton("Retirar Objeto");
        TemaUI.estilizarBoton(btnQuitar);
        JButton btnLiberar = new JButton("Liberar Casilla");
        TemaUI.estilizarBoton(btnLiberar);
        JButton btnCerrar = new JButton("Cerrar");
        TemaUI.estilizarBoton(btnCerrar);

        btnAgregar.addActionListener(e -> {
            JTextField txtNombre = new JTextField();
            JTextField txtCantidad = new JTextField("1");
            Object[] campos = {"Nombre del objeto:", txtNombre, "Cantidad:", txtCantidad};

            if (DialogoUI.mostrarFormulario(dialog, "Guardar Objeto", campos) == JOptionPane.OK_OPTION) {
                try {
                    String nombre = txtNombre.getText().trim();
                    int cant = Integer.parseInt(txtCantidad.getText().trim());
                    Item nuevoItem = new Item(nombre, cant);
                    router.getUserCtrl().guardarItem(casilla.getIdCasilla(), nuevoItem, miId);
                    modeloLista.addElement(nuevoItem);
                } catch (NumberFormatException ex) {
                    DialogoUI.mostrarMensaje(dialog, "Ingrese una cantidad numérica entera válida.", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (IllegalArgumentException | IllegalStateException ex) {
                    DialogoUI.mostrarMensaje(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnQuitar.addActionListener(e -> {
            Item seleccionado = listaItems.getSelectedValue();
            if (seleccionado != null) {
                try {
                    router.getUserCtrl().retirarItem(casilla.getIdCasilla(), seleccionado.getIdItem(), miId);
                    modeloLista.removeElement(seleccionado);
                } catch (IllegalArgumentException | IllegalStateException ex) {
                    DialogoUI.mostrarMensaje(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                DialogoUI.mostrarMensaje(dialog, "Selecciona un objeto de la lista primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnLiberar.addActionListener(e -> {
            int confirm = DialogoUI.mostrarConfirmacion(
                    dialog,
                    "¿Seguro que deseas liberar esta casilla?\nTodos los objetos serán retirados.",
                    "Confirmar Liberación",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    router.getUserCtrl().liberarMiCasilla(casilla.getIdCasilla(), miId);
                    dialog.dispose();
                    cargarOpcionesCasilla();
                } catch (IllegalArgumentException | IllegalStateException ex) {
                    DialogoUI.mostrarMensaje(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnCerrar.addActionListener(e -> dialog.dispose());

        panelBotones.add(btnAgregar);
        panelBotones.add(btnQuitar);
        panelBotones.add(btnLiberar);
        panelBotones.add(btnCerrar);
        dialog.add(panelBotones, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    public void mostrarVentana() {
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}