
package com.emuldec.emuldeccrud.vista;

import com.emuldec.emuldeccrud.CategoriaDAO;
import com.emuldec.emuldeccrud.model.Categoria;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VistaCategorias extends JPanel {

    private final CategoriaDAO dao = new CategoriaDAO();

    private final JTextField txtId = new JTextField();
    private final JTextField txtNombre = new JTextField();

    private final DefaultTableModel modelo =
            new DefaultTableModel(
                    new String[]{"ID", "Nombre"}, 0) {

                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };

    private final JTable tabla = new JTable(modelo);

    public VistaCategorias() {

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20));

        // TITULO
        JLabel titulo = new JLabel("Gestion de Categorias");
        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setForeground(new Color(20, 43, 67));

        add(titulo, BorderLayout.NORTH);

        // FORMULARIO
        JPanel formulario = new JPanel(
                new GridLayout(2, 2, 10, 10));

        formulario.add(new JLabel("ID:"));
        formulario.add(txtId);

        formulario.add(new JLabel("Nombre:"));
        formulario.add(txtNombre);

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
            }
        });

        listar();
    }

    // GUARDAR
    private void guardar() {

        try {
            Categoria categoria = new Categoria(validarNombre());

            dao.guardar(categoria);

            JOptionPane.showMessageDialog(this,
                    "Categoria guardada correctamente.");

            listar();
            limpiar();

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // LISTAR
    private void listar() {

        try {
            java.util.List<Categoria> categorias = dao.listarTodos();

            modelo.setRowCount(0);

            for (Categoria categoria : categorias) {

                modelo.addRow(new Object[]{
                    categoria.getId(),
                    categoria.getNombre()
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

            Categoria categoria = dao.buscarPorId(id);

            if (categoria != null) {

                txtNombre.setText(categoria.getNombre());

            } else {

                txtNombre.setText("");

                JOptionPane.showMessageDialog(this,
                        "Categoria no encontrada.");
            }

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // ACTUALIZAR
    private void actualizar() {

        try {
            Long id = Long.parseLong(txtId.getText().trim());

            Categoria categoria = dao.buscarPorId(id);

            if (categoria != null) {

                categoria.setNombre(validarNombre());

                dao.actualizar(categoria);

                JOptionPane.showMessageDialog(this,
                        "Categoria actualizada correctamente.");

                listar();
                limpiar();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Categoria no encontrada.");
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
                    "Desea eliminar esta categoria?",
                    "Confirmar eliminacion",
                    JOptionPane.YES_NO_OPTION);

            if (respuesta == JOptionPane.YES_OPTION) {

                dao.eliminar(id);

                JOptionPane.showMessageDialog(this,
                        "Categoria eliminada correctamente.");

                listar();
                limpiar();
            }

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // VALIDAR NOMBRE
    private String validarNombre() {

        String nombre = txtNombre.getText().trim();

        if (nombre.isEmpty() || nombre.length() > 100) {

            throw new IllegalArgumentException(
                    "Ingrese un nombre valido.");
        }

        return nombre;
    }

    // LIMPIAR FORMULARIO
    private void limpiar() {

        tabla.clearSelection();

        txtId.setText("");
        txtNombre.setText("");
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
