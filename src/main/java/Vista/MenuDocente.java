package Vista;

import Modelo.Casilla;
import Modelo.Item;
import Modelo.RegistroHistorial;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Optional;

public class MenuDocente {
    private final JFrame frame = new JFrame("Panel de Administración - LocalGestor");
    private final AppRouter router;
    private final JPanel panelCasillas;

    public MenuDocente(AppRouter router) {
        this.router = router;

        frame.setSize(880, 620);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(TemaUI.FONDO_PRINCIPAL);
        frame.setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel(
                "Panel de Control Admin: " + router.getAuth().obtenerUsuarioActualObligatorio().getNombre(),
                SwingConstants.CENTER
        );
        titulo.setFont(TemaUI.FUENTE_TITULO);
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
        frame.add(titulo, BorderLayout.NORTH);

        panelCasillas = new JPanel(new GridLayout(0, 5, 12, 12));
        panelCasillas.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));

        JScrollPane scrollMatrix = new JScrollPane(panelCasillas);
        scrollMatrix.setBorder(BorderFactory.createEmptyBorder());
        frame.add(scrollMatrix, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));

        JButton btnAgregarModulo = new JButton("Agregar Módulo de Casillas");
        TemaUI.estilizarBoton(btnAgregarModulo);
        btnAgregarModulo.addActionListener(e -> dialogAgregarModulo());

        JButton btnVerHistorial = new JButton("Ver Historial de Auditoría");
        TemaUI.estilizarBoton(btnVerHistorial);
        btnVerHistorial.addActionListener(e -> mostrarVentanaHistorial());

        JButton btnCerrarSesion = new JButton("Cerrar Sesión");
        TemaUI.estilizarBoton(btnCerrarSesion);
        btnCerrarSesion.addActionListener(e -> {
            router.getAuth().cerrarSesion();
            frame.dispose();
            router.irAlLogin();
        });

        panelInferior.add(btnAgregarModulo);
        panelInferior.add(btnVerHistorial);
        panelInferior.add(btnCerrarSesion);
        frame.add(panelInferior, BorderLayout.SOUTH);

        cargarVistaCasillas();
    }

    private void cargarVistaCasillas() {
        panelCasillas.removeAll();
        List<Casilla> casillas = router.getAdminCtrl().obtenerTodasLasCasillas();

        for (Casilla c : casillas) {
            JButton btnCasilla = new JButton();
            btnCasilla.setLayout(new BorderLayout(4, 4));
            btnCasilla.setPreferredSize(new Dimension(135, 92));

            JLabel lblId = new JLabel(c.getIdCasilla(), SwingConstants.CENTER);
            lblId.setFont(TemaUI.FUENTE_SUBTITULO);
            lblId.setForeground(TemaUI.TEXTO_CLARO);

            JLabel lblEstado = new JLabel(
                    c.estaDisponible() ? "DISPONIBLE" : "Usuario: " + c.getIdUsuarioAsignado(),
                    SwingConstants.CENTER
            );
            lblEstado.setForeground(TemaUI.TEXTO_CLARO);

            TemaUI.estilizarBotonCasilla(btnCasilla, c.estaDisponible());

            btnCasilla.add(lblId, BorderLayout.NORTH);
            btnCasilla.add(lblEstado, BorderLayout.CENTER);
            btnCasilla.addActionListener(e -> mostrarOpcionesAdmin(c.getIdCasilla()));

            panelCasillas.add(btnCasilla);
        }
        panelCasillas.revalidate();
        panelCasillas.repaint();
    }

    private void dialogAgregarModulo() {
        JTextField txtPrefijo = new JTextField("LAB");
        JTextField txtCantidad = new JTextField("5");
        Object[] campos = {"Prefijo del Módulo (Ej: LAB, BIO):", txtPrefijo, "Cantidad de Casillas a crear:", txtCantidad};

        int opcion = DialogoUI.mostrarFormulario(frame, "Nuevo Módulo de Casillas", campos);

        if (opcion == JOptionPane.OK_OPTION) {
            try {
                int cantidad = Integer.parseInt(txtCantidad.getText().trim());
                String prefijo = txtPrefijo.getText().trim();
                String idAdmin = router.getAuth().obtenerUsuarioActualObligatorio().getIdUsuario();

                router.getAdminCtrl().agregarModuloCasillas(cantidad, prefijo, idAdmin);
                cargarVistaCasillas();
            } catch (NumberFormatException ex) {
                DialogoUI.mostrarMensaje(frame, "La cantidad debe ser un número entero válido.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                DialogoUI.mostrarMensaje(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarOpcionesAdmin(String idCasilla) {
        Casilla casilla;
        try {
            casilla = router.getAdminCtrl().buscarCasillaPorId(idCasilla);
        } catch (IllegalArgumentException ex) {
            DialogoUI.mostrarMensaje(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String idAdmin = router.getAuth().obtenerUsuarioActualObligatorio().getIdUsuario();
        JDialog dialog = new JDialog(frame, "Gestión de Casilla " + casilla.getIdCasilla(), true);
        dialog.setSize(480, 380);
        dialog.getContentPane().setBackground(TemaUI.FONDO_PRINCIPAL);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setLocationRelativeTo(frame);

        if (casilla.estaDisponible()) {
            JLabel lblInfo = new JLabel("La casilla " + casilla.getIdCasilla() + " está actualmente disponible.", SwingConstants.CENTER);
            lblInfo.setFont(TemaUI.FUENTE_SUBTITULO);
            dialog.add(lblInfo, BorderLayout.CENTER);

            JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
            JButton btnAsignar = new JButton("Asignar a Usuario");
            TemaUI.estilizarBoton(btnAsignar);
            JButton btnCerrar = new JButton("Cerrar");
            TemaUI.estilizarBoton(btnCerrar);

            btnAsignar.addActionListener(e -> {
                Optional<String> idUsuarioOpt = DialogoUI.mostrarInput(
                        dialog, "Ingrese el ID del usuario registrado a asignar:", "Asignar Casilla"
                );
                if (idUsuarioOpt.isPresent()) {
                    try {
                        router.getAdminCtrl().asignarCasilla(casilla.getIdCasilla(), idUsuarioOpt.get().trim(), idAdmin);
                        DialogoUI.mostrarMensaje(dialog, "¡Casilla asignada exitosamente!", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        cargarVistaCasillas();
                    } catch (IllegalArgumentException | IllegalStateException ex) {
                        DialogoUI.mostrarMensaje(dialog, ex.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            btnCerrar.addActionListener(e -> dialog.dispose());
            panelBotones.add(btnAsignar);
            panelBotones.add(btnCerrar);
            dialog.add(panelBotones, BorderLayout.SOUTH);
        } else {
            JPanel panelTop = new JPanel(new GridLayout(2, 1, 4, 4));
            panelTop.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
            JLabel lblAsignada = new JLabel("Asignada a: " + casilla.getIdUsuarioAsignado(), SwingConstants.CENTER);
            lblAsignada.setFont(TemaUI.FUENTE_SUBTITULO);
            panelTop.add(lblAsignada);
            panelTop.add(new JLabel("Objetos almacenados:", SwingConstants.CENTER));
            dialog.add(panelTop, BorderLayout.NORTH);

            DefaultListModel<Item> modeloLista = new DefaultListModel<>();
            for (Item item : casilla.getItems()) {
                modeloLista.addElement(item);
            }
            JList<Item> listaItems = new JList<>(modeloLista);
            JScrollPane scrollItems = new JScrollPane(listaItems);
            scrollItems.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
            dialog.add(scrollItems, BorderLayout.CENTER);

            JPanel panelBotones = new JPanel(new GridLayout(3, 2, 8, 8));
            panelBotones.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

            JButton btnAgregar = new JButton("Agregar Item");
            TemaUI.estilizarBoton(btnAgregar);
            JButton btnQuitar = new JButton("Retirar Item");
            TemaUI.estilizarBoton(btnQuitar);
            JButton btnLiberar = new JButton("Liberar Casilla");
            TemaUI.estilizarBoton(btnLiberar);
            JButton btnMover = new JButton("Mover Contenido");
            TemaUI.estilizarBoton(btnMover);
            JButton btnCerrar = new JButton("Cerrar");
            TemaUI.estilizarBoton(btnCerrar);

            btnAgregar.addActionListener(e -> {
                JTextField txtNombre = new JTextField();
                JTextField txtCant = new JTextField("1");
                Object[] form = {"Nombre del objeto:", txtNombre, "Cantidad:", txtCant};

                if (DialogoUI.mostrarFormulario(dialog, "Agregar Item", form) == JOptionPane.OK_OPTION) {
                    try {
                        String nombre = txtNombre.getText().trim();
                        int cant = Integer.parseInt(txtCant.getText().trim());
                        Item nuevo = new Item(nombre, cant);
                        router.getAdminCtrl().agregarItemComoAdmin(casilla.getIdCasilla(), nuevo, idAdmin);
                        modeloLista.addElement(nuevo);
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
                        router.getAdminCtrl().retirarItemComoAdmin(casilla.getIdCasilla(), seleccionado.getIdItem(), idAdmin);
                        modeloLista.removeElement(seleccionado);
                    } catch (IllegalArgumentException | IllegalStateException ex) {
                        DialogoUI.mostrarMensaje(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    DialogoUI.mostrarMensaje(dialog, "Seleccione un item de la lista.", "Aviso", JOptionPane.WARNING_MESSAGE);
                }
            });

            btnLiberar.addActionListener(e -> {
                int resp = DialogoUI.mostrarConfirmacion(
                        dialog, "¿Seguro que desea liberar esta casilla y vaciar sus objetos?", "Confirmar", JOptionPane.YES_NO_OPTION
                );
                if (resp == JOptionPane.YES_OPTION) {
                    try {
                        router.getAdminCtrl().liberarCasilla(casilla.getIdCasilla(), idAdmin);
                        dialog.dispose();
                        cargarVistaCasillas();
                    } catch (IllegalArgumentException | IllegalStateException ex) {
                        DialogoUI.mostrarMensaje(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            btnMover.addActionListener(e -> {
                Optional<String> idDestinoOpt = DialogoUI.mostrarInput(
                        dialog, "Ingrese el ID de la casilla destino (Ej: LAB-2):", "Mover Contenido"
                );
                if (idDestinoOpt.isPresent()) {
                    try {
                        String idDestino = idDestinoOpt.get().trim();
                        router.getAdminCtrl().moverContenidoCasilla(casilla.getIdCasilla(), idDestino, idAdmin);
                        DialogoUI.mostrarMensaje(dialog, "Contenido trasladado con éxito a " + idDestino + ".", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        cargarVistaCasillas();
                    } catch (IllegalArgumentException | IllegalStateException ex) {
                        DialogoUI.mostrarMensaje(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            btnCerrar.addActionListener(e -> dialog.dispose());
            panelBotones.add(btnAgregar);
            panelBotones.add(btnQuitar);
            panelBotones.add(btnLiberar);
            panelBotones.add(btnMover);
            panelBotones.add(btnCerrar);
            dialog.add(panelBotones, BorderLayout.SOUTH);
        }
        dialog.setVisible(true);
    }

    private void mostrarVentanaHistorial() {
        List<RegistroHistorial> registros = router.getAdminCtrl().verHistorial();
        if (registros.isEmpty()) {
            DialogoUI.mostrarMensaje(frame, "El historial de auditoría está vacío.", "Auditoría", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        DefaultListModel<String> model = new DefaultListModel<>();
        for (RegistroHistorial r : registros) {
            model.addElement(r.toString());
        }
        JList<String> listaVisual = new JList<>(model);
        listaVisual.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(listaVisual);
        scrollPane.setPreferredSize(new Dimension(680, 400));

        DialogoUI.mostrarComponente(frame, "Auditoría - Historial de Cambios", scrollPane);
    }

    public void mostrarVentana() {
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}