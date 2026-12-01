
package com.emuldec.emuldeccrud.vista;

import com.emuldec.emuldeccrud.ProveedorDAO;
import com.emuldec.emuldeccrud.model.Proveedor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VistaProveedores extends JPanel {

    private final ProveedorDAO dao = new ProveedorDAO();

    private final JTextField txtId = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtContacto = new JTextField();

    private final DefaultTableModel modelo =
            new DefaultTableModel(
                    new String[]{"ID", "Nombre", "Contacto"}, 0) {

                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };

    private final JTable tabla = new JTable(modelo);

    public VistaProveedores() {

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20));

        // TITULO
        JLabel titulo = new JLabel("Gestion de Proveedores");
        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setForeground(new Color(20, 43, 67));

        add(titulo, BorderLayout.NORTH);

        // FORMULARIO
        JPanel formulario = new JPanel(
                new GridLayout(3, 2, 10, 10));

        formulario.add(new JLabel("ID:"));
        formulario.add(txtId);

        formulario.add(new JLabel("Nombre:"));
        formulario.add(txtNombre);

        formulario.add(new JLabel("Contacto:"));
        formulario.add(txtContacto);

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

                Object contacto = modelo.getValueAt(fila, 2);

                txtContacto.setText(
                        contacto == null ? "" : contacto.toString());
            }
        });

        listar();
    }

    // GUARDAR
    private void guardar() {

        try {
            Proveedor proveedor = new Proveedor();

            asignarDatos(proveedor);

            dao.guardar(proveedor);

            JOptionPane.showMessageDialog(this,
                    "Proveedor guardado correctamente.");

            listar();
            limpiar();

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // LISTAR
    private void listar() {

        try {
            java.util.List<Proveedor> proveedores =
                    dao.listarTodos();

            modelo.setRowCount(0);

            for (Proveedor proveedor : proveedores) {

                modelo.addRow(new Object[]{
                    proveedor.getId(),
                    proveedor.getNombre(),
                    proveedor.getContacto()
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

            Proveedor proveedor = dao.buscarPorId(id);

            if (proveedor != null) {

                txtNombre.setText(proveedor.getNombre());

                txtContacto.setText(
                        proveedor.getContacto() == null
                        ? "" : proveedor.getContacto());

            } else {

                txtNombre.setText("");
                txtContacto.setText("");

                JOptionPane.showMessageDialog(this,
                        "Proveedor no encontrado.");
            }

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // ACTUALIZAR
    private void actualizar() {

        try {
            Long id = Long.parseLong(txtId.getText().trim());

            Proveedor proveedor = dao.buscarPorId(id);

            if (proveedor != null) {

                asignarDatos(proveedor);

                dao.actualizar(proveedor);

                JOptionPane.showMessageDialog(this,
                        "Proveedor actualizado correctamente.");

                listar();
                limpiar();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Proveedor no encontrado.");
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
                    "Desea eliminar este proveedor?",
                    "Confirmar eliminacion",
                    JOptionPane.YES_NO_OPTION);

            if (respuesta == JOptionPane.YES_OPTION) {

                dao.eliminar(id);

                JOptionPane.showMessageDialog(this,
                        "Proveedor eliminado correctamente.");

                listar();
                limpiar();
            }

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // VALIDAR Y ASIGNAR DATOS
    private void asignarDatos(Proveedor proveedor) {

        String nombre = txtNombre.getText().trim();
        String contacto = txtContacto.getText().trim();

        if (nombre.isEmpty() || nombre.length() > 100) {

            throw new IllegalArgumentException(
                    "Ingrese un nombre valido.");
        }

        if (contacto.length() > 100) {

            throw new IllegalArgumentException(
                    "El contacto no puede superar los 100 caracteres.");
        }

        proveedor.setNombre(nombre);
        proveedor.setContacto(
                contacto.isEmpty() ? null : contacto);
    }

    // LIMPIAR FORMULARIO
    private void limpiar() {

        tabla.clearSelection();

        txtId.setText("");
        txtNombre.setText("");
        txtContacto.setText("");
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
