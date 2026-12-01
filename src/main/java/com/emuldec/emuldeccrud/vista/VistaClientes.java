
package com.emuldec.emuldeccrud.vista;

import com.emuldec.emuldeccrud.ClienteDAO;
import com.emuldec.emuldeccrud.model.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VistaClientes extends JPanel {

    private final ClienteDAO dao = new ClienteDAO();

    private final JTextField txtId = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtTelefono = new JTextField();
    private final JTextField txtDireccion = new JTextField();

    private final DefaultTableModel modelo =
            new DefaultTableModel(
                    new String[]{"ID", "Nombre", "Telefono",
                        "Direccion"}, 0) {

                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };

    private final JTable tabla = new JTable(modelo);

    public VistaClientes() {

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20));

        // TITULO
        JLabel titulo = new JLabel("Gestion de Clientes");
        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setForeground(new Color(20, 43, 67));

        add(titulo, BorderLayout.NORTH);

        // FORMULARIO
        JPanel formulario = new JPanel(
                new GridLayout(4, 2, 10, 10));

        formulario.add(new JLabel("ID:"));
        formulario.add(txtId);

        formulario.add(new JLabel("Nombre:"));
        formulario.add(txtNombre);

        formulario.add(new JLabel("Telefono:"));
        formulario.add(txtTelefono);

        formulario.add(new JLabel("Direccion:"));
        formulario.add(txtDireccion);

        // BOTONES
        JPanel botones = new JPanel(new FlowLayout());

        JButton btnGuardar = new JButton("Guardar");
        JButton btnBuscar = new JButton("Buscar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnListar = new JButton("Listar");

        botones.add(btnGuardar);
        botones.add(btnBuscar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);
        botones.add(btnListar);

        JPanel superior = new JPanel(new BorderLayout(10, 10));

        superior.add(formulario, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout(10, 10));

        centro.add(superior, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        // EVENTOS
        btnGuardar.addActionListener(e -> guardar());
        btnBuscar.addActionListener(e -> buscar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnListar.addActionListener(e -> listar());

        // SELECCIONAR REGISTRO DE LA TABLA
        tabla.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && tabla.getSelectedRow() != -1) {

                int fila = tabla.getSelectedRow();

                txtId.setText(
                        modelo.getValueAt(fila, 0).toString());

                txtNombre.setText(
                        modelo.getValueAt(fila, 1).toString());

                Object telefono = modelo.getValueAt(fila, 2);
                Object direccion = modelo.getValueAt(fila, 3);

                txtTelefono.setText(
                        telefono == null ? "" : telefono.toString());

                txtDireccion.setText(
                        direccion == null ? "" : direccion.toString());
            }
        });

        listar();
    }

    // GUARDAR
    private void guardar() {

        try {
            Cliente cliente = new Cliente();

            asignarDatos(cliente);

            dao.guardar(cliente);

            JOptionPane.showMessageDialog(this,
                    "Cliente guardado correctamente.");

            listar();
            limpiar();

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // LISTAR
    private void listar() {

        try {
            java.util.List<Cliente> clientes = dao.listarTodos();

            modelo.setRowCount(0);

            for (Cliente cliente : clientes) {

                modelo.addRow(new Object[]{
                    cliente.getId(),
                    cliente.getNombre(),
                    cliente.getTelefono(),
                    cliente.getDireccion()
                });
            }

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // BUSCAR
    private void buscar() {

        try {
            Long id = Long.parseLong(txtId.getText().trim());

            Cliente cliente = dao.buscarPorId(id);

            if (cliente != null) {

                txtNombre.setText(cliente.getNombre());

                txtTelefono.setText(
                        cliente.getTelefono() == null
                        ? "" : cliente.getTelefono());

                txtDireccion.setText(
                        cliente.getDireccion() == null
                        ? "" : cliente.getDireccion());

            } else {

                txtNombre.setText("");
                txtTelefono.setText("");
                txtDireccion.setText("");

                JOptionPane.showMessageDialog(this,
                        "Cliente no encontrado.");
            }

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // ACTUALIZAR
    private void actualizar() {

        try {
            Long id = Long.parseLong(txtId.getText().trim());

            Cliente cliente = dao.buscarPorId(id);

            if (cliente != null) {

                asignarDatos(cliente);

                dao.actualizar(cliente);

                JOptionPane.showMessageDialog(this,
                        "Cliente actualizado correctamente.");

                listar();
                limpiar();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Cliente no encontrado.");
            }

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // ELIMINAR
    private void eliminar() {

        try {
            Long id = Long.parseLong(txtId.getText().trim());

            int respuesta = JOptionPane.showConfirmDialog(
                    this,
                    "Desea eliminar este cliente?",
                    "Confirmar eliminacion",
                    JOptionPane.YES_NO_OPTION);

            if (respuesta == JOptionPane.YES_OPTION) {

                dao.eliminar(id);

                JOptionPane.showMessageDialog(this,
                        "Cliente eliminado correctamente.");

                listar();
                limpiar();
            }

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // VALIDAR Y ASIGNAR DATOS
    private void asignarDatos(Cliente cliente) {

        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String direccion = txtDireccion.getText().trim();

        if (nombre.isEmpty() || nombre.length() > 100) {

            throw new IllegalArgumentException(
                    "Ingrese un nombre valido.");
        }

        if (telefono.length() > 20) {

            throw new IllegalArgumentException(
                    "El telefono no puede superar los 20 caracteres.");
        }

        if (direccion.length() > 200) {

            throw new IllegalArgumentException(
                    "La direccion no puede superar los 200 caracteres.");
        }

        cliente.setNombre(nombre);

        cliente.setTelefono(
                telefono.isEmpty() ? null : telefono);

        cliente.setDireccion(
                direccion.isEmpty() ? null : direccion);
    }

    // LIMPIAR FORMULARIO
    private void limpiar() {

        tabla.clearSelection();

        txtId.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        txtDireccion.setText("");
    }

    // MOSTRAR ERRORES
    private void mostrarError(Exception e) {

        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
