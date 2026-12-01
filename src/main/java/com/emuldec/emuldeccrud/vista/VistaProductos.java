
package com.emuldec.emuldeccrud.vista;

import com.emuldec.emuldeccrud.ProductoDAO;
import com.emuldec.emuldeccrud.CategoriaDAO;
import com.emuldec.emuldeccrud.ProveedorDAO;
import com.emuldec.emuldeccrud.model.Producto;
import com.emuldec.emuldeccrud.model.Categoria;
import com.emuldec.emuldeccrud.model.Proveedor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VistaProductos extends JPanel {

    private final ProductoDAO dao = new ProductoDAO();

    private final JTextField txtId = new JTextField();
    private final JTextField txtCodigo = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtDescripcion = new JTextField();
    private final JTextField txtPrecio = new JTextField();
    private final JTextField txtCantidad = new JTextField();
    private final JTextField txtPresentacion = new JTextField();

    private final JComboBox<String> cmbUnidad =
            new JComboBox<>(new String[]{
                "Galon", "Litro", "Kilogramo",
                "Tonelada", "Funda 25 kg", "Unidad"
            });

    private final JComboBox<Categoria> cmbCategoria =
            new JComboBox<>();

    private final JComboBox<Proveedor> cmbProveedor =
            new JComboBox<>();

    private final JLabel lblInventario = new JLabel();

    private final Color AZUL = new Color(0, 91, 150);
    private final Color CELESTE = new Color(0, 169, 210);
    private final Color FONDO = new Color(241, 245, 249);

    private final DefaultTableModel modelo =
            new DefaultTableModel(new String[]{
                "ID", "Codigo", "Producto", "Precio ($)",
                "Stock", "Unidad", "Presentacion",
                "Categoria", "Proveedor"
            }, 0) {

                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };

    private final JTable tabla = new JTable(modelo);

    public VistaProductos() {

        setLayout(new BorderLayout(10, 10));
        setBackground(FONDO);
        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        // TITULO
        JLabel titulo = new JLabel("Gestion de productos");
        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setForeground(AZUL);

        // FORMULARIO
        JPanel formulario = new JPanel(
                new GridLayout(5, 4, 10, 8));

        formulario.setBackground(FONDO);

        txtId.setEditable(false);

        formulario.add(new JLabel("ID:"));
        formulario.add(txtId);

        formulario.add(new JLabel("Codigo:"));
        formulario.add(txtCodigo);

        formulario.add(new JLabel("Nombre:"));
        formulario.add(txtNombre);

        formulario.add(new JLabel("Categoria:"));
        formulario.add(cmbCategoria);

        formulario.add(new JLabel("Precio ($):"));
        formulario.add(txtPrecio);

        formulario.add(new JLabel("Stock:"));
        formulario.add(txtCantidad);

        formulario.add(new JLabel("Unidad de medida:"));
        formulario.add(cmbUnidad);

        formulario.add(new JLabel("Proveedor:"));
        formulario.add(cmbProveedor);

        formulario.add(new JLabel("Presentacion:"));
        formulario.add(txtPresentacion);

        formulario.add(new JLabel("Descripcion:"));
        formulario.add(txtDescripcion);

        // BOTONES
        JButton btnGuardar = crearBoton("Guardar", CELESTE);
        JButton btnBuscar = crearBoton("Buscar", AZUL);
        JButton btnActualizar = crearBoton("Actualizar", AZUL);
        JButton btnEliminar = crearBoton("Eliminar",
                new Color(190, 65, 65));
        JButton btnLimpiar = crearBoton("Limpiar", AZUL);
        JButton btnListar = crearBoton("Listar", AZUL);

        JPanel botones = new JPanel(new FlowLayout(
                FlowLayout.CENTER, 8, 5));

        botones.setBackground(FONDO);

        botones.add(btnGuardar);
        botones.add(btnBuscar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);
        botones.add(btnListar);

        JPanel superior = new JPanel(new BorderLayout(10, 10));

        superior.setBackground(FONDO);
        superior.add(titulo, BorderLayout.NORTH);
        superior.add(formulario, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.SOUTH);

        add(superior, BorderLayout.NORTH);

        // TABLA
        tabla.setRowHeight(28);
        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        tabla.getTableHeader().setBackground(AZUL);
        tabla.getTableHeader().setForeground(Color.WHITE);

        int[] anchos = {
            45, 85, 260, 90, 70, 100, 120, 210, 150
        };

        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i)
                    .setPreferredWidth(anchos[i]);
        }

        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // VALOR DEL INVENTARIO
        lblInventario.setFont(
                new Font("Arial", Font.BOLD, 16));

        lblInventario.setForeground(AZUL);

        add(lblInventario, BorderLayout.SOUTH);

        // MOSTRAR NOMBRES EN LOS COMBOBOX
        cmbCategoria.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value,
                    int index, boolean selected,
                    boolean focus) {

                super.getListCellRendererComponent(
                        list, value, index, selected, focus);

                if (value instanceof Categoria c) {
                    setText(c.getNombre());
                } else {
                    setText("Seleccione categoria");
                }

                return this;
            }
        });

        cmbProveedor.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value,
                    int index, boolean selected,
                    boolean focus) {

                super.getListCellRendererComponent(
                        list, value, index, selected, focus);

                if (value instanceof Proveedor p) {
                    setText(p.getNombre());
                } else {
                    setText("Sin proveedor");
                }

                return this;
            }
        });

        // EVENTOS
        btnGuardar.addActionListener(e ->
                ejecutarSeguro(this::guardar));

        btnBuscar.addActionListener(e ->
                ejecutarSeguro(this::buscar));

        btnActualizar.addActionListener(e ->
                ejecutarSeguro(this::actualizar));

        btnEliminar.addActionListener(e ->
                ejecutarSeguro(this::eliminar));

        btnLimpiar.addActionListener(e -> limpiar());

        btnListar.addActionListener(e ->
                ejecutarSeguro(() -> {
                    cargarCombos();
                    listar();
                }));

        tabla.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()
                            && tabla.getSelectedRow() >= 0) {

                        ejecutarSeguro(this::seleccionarProducto);
                    }
                });

        ejecutarSeguro(() -> {
            cargarCombos();
            listar();
        });
    }

    // CARGAR CATEGORIAS Y PROVEEDORES
    private void cargarCombos() {

        cmbCategoria.removeAllItems();
        cmbProveedor.removeAllItems();

        cmbCategoria.addItem(null);
        cmbProveedor.addItem(null);

        for (Categoria c : new CategoriaDAO().listarTodos()) {
            cmbCategoria.addItem(c);
        }

        for (Proveedor p : new ProveedorDAO().listarTodos()) {
            cmbProveedor.addItem(p);
        }
    }

    // CREAR BOTONES
    private JButton crearBoton(String texto, Color color) {

        JButton boton = new JButton(texto);

        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Arial", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return boton;
    }

    // OBTENER DATOS DEL FORMULARIO
    private Producto obtenerDatos() {

        String codigo = txtCodigo.getText().trim().toUpperCase();
        String nombre = txtNombre.getText().trim();

        if (codigo.isEmpty() || nombre.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ingrese el codigo y el nombre.");
        }

        double precio = Double.parseDouble(
                txtPrecio.getText().trim());

        int cantidad = Integer.parseInt(
                txtCantidad.getText().trim());

        if (!Double.isFinite(precio)
                || precio < 0 || cantidad < 0) {

            throw new IllegalArgumentException(
                    "El precio y stock deben ser validos.");
        }

        Categoria categoria =
                (Categoria) cmbCategoria.getSelectedItem();

        Proveedor proveedor =
                (Proveedor) cmbProveedor.getSelectedItem();

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "Seleccione una categoria.");
        }

        return new Producto(
                codigo,
                nombre,
                txtDescripcion.getText().trim(),
                precio,
                cantidad,
                (String) cmbUnidad.getSelectedItem(),
                txtPresentacion.getText().trim(),
                categoria,
                proveedor
        );
    }

    // GUARDAR
    private void guardar() {

        Producto producto = obtenerDatos();

        if (dao.buscarPorCodigo(producto.getCodigo()) != null) {

            throw new IllegalArgumentException(
                    "El codigo del producto ya existe.");
        }

        dao.guardar(producto);

        JOptionPane.showMessageDialog(
                this, "Producto guardado correctamente.");

        limpiar();
        listar();
    }

    // BUSCAR POR ID, CODIGO O NOMBRE
    private void buscar() {

        String criterio = JOptionPane.showInputDialog(
                this,
                "Ingrese ID, codigo o nombre del producto:");

        if (criterio == null || criterio.trim().isEmpty()) {
            return;
        }

        criterio = criterio.trim();

        Producto producto = null;

        try {
            producto = dao.buscarPorId(
                    Long.parseLong(criterio));

        } catch (NumberFormatException e) {
            // No es un ID numerico.
        }

        if (producto == null) {
            producto = dao.buscarPorCodigo(
                    criterio.toUpperCase());
        }

        if (producto != null) {

            mostrarTabla(List.of(producto));
            llenarFormulario(producto);
            return;
        }

        List<Producto> resultados =
                dao.buscarPorNombre(criterio);

        mostrarTabla(resultados);

        if (resultados.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "No se encontraron productos.");

        } else if (resultados.size() == 1) {

            llenarFormulario(resultados.get(0));
        }
    }

    // ACTUALIZAR
    private void actualizar() {

        if (txtId.getText().isEmpty()) {

            throw new IllegalArgumentException(
                    "Seleccione un producto de la tabla.");
        }

        Long id = Long.parseLong(txtId.getText());

        Producto producto = obtenerDatos();

        Producto existente =
                dao.buscarPorCodigo(producto.getCodigo());

        if (existente != null
                && !existente.getId().equals(id)) {

            throw new IllegalArgumentException(
                    "El codigo pertenece a otro producto.");
        }

        producto.setId(id);

        dao.actualizar(producto);

        JOptionPane.showMessageDialog(
                this, "Producto actualizado correctamente.");

        limpiar();
        listar();
    }

    // ELIMINAR
    private void eliminar() {

        if (txtId.getText().isEmpty()) {

            throw new IllegalArgumentException(
                    "Seleccione un producto.");
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "Desea eliminar el producto seleccionado?",
                "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {

            dao.eliminar(Long.parseLong(txtId.getText()));

            JOptionPane.showMessageDialog(
                    this, "Producto eliminado correctamente.");

            limpiar();
            listar();
        }
    }

    // LISTAR
    private void listar() {

        mostrarTabla(dao.listarTodos());

        lblInventario.setText(String.format(
                "Productos registrados: %d | "
                + "Valor del inventario: $%,.2f",
                dao.contarProductos(),
                dao.calcularValorInventario()));
    }

    // MOSTRAR TABLA
    private void mostrarTabla(List<Producto> productos) {

        modelo.setRowCount(0);

        for (Producto p : productos) {

            modelo.addRow(new Object[]{
                p.getId(),
                p.getCodigo(),
                p.getNombre(),
                String.format("%.2f", p.getPrecio()),
                p.getCantidad(),
                p.getUnidadMedida(),
                p.getPresentacion(),

                p.getCategoria() == null
                ? "Sin categoria"
                : p.getCategoria().getNombre(),

                p.getProveedor() == null
                ? "Sin proveedor"
                : p.getProveedor().getNombre()
            });
        }
    }

    // SELECCIONAR PRODUCTO
    private void seleccionarProducto() {

        int fila = tabla.getSelectedRow();

        if (fila >= 0) {

            int filaModelo = tabla.convertRowIndexToModel(fila);

            Long id = ((Number) modelo.getValueAt(
                    filaModelo, 0)).longValue();

            Producto producto = dao.buscarPorId(id);

            if (producto != null) {
                llenarFormulario(producto);
            }
        }
    }

    // LLENAR FORMULARIO
    private void llenarFormulario(Producto p) {

        txtId.setText(String.valueOf(p.getId()));
        txtCodigo.setText(p.getCodigo());
        txtNombre.setText(p.getNombre());
        txtDescripcion.setText(p.getDescripcion());
        txtPrecio.setText(String.valueOf(p.getPrecio()));
        txtCantidad.setText(String.valueOf(p.getCantidad()));
        txtPresentacion.setText(p.getPresentacion());

        cmbUnidad.setSelectedIndex(0);

        if (p.getUnidadMedida() != null) {
            cmbUnidad.setSelectedItem(p.getUnidadMedida());
        }

        cmbCategoria.setSelectedIndex(0);
        cmbProveedor.setSelectedIndex(0);

        if (p.getCategoria() != null) {

            for (int i = 1; i < cmbCategoria.getItemCount(); i++) {

                if (cmbCategoria.getItemAt(i).getId()
                        .equals(p.getCategoria().getId())) {

                    cmbCategoria.setSelectedIndex(i);
                    break;
                }
            }
        }

        if (p.getProveedor() != null) {

            for (int i = 1; i < cmbProveedor.getItemCount(); i++) {

                if (cmbProveedor.getItemAt(i).getId()
                        .equals(p.getProveedor().getId())) {

                    cmbProveedor.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    // LIMPIAR FORMULARIO
    private void limpiar() {

        tabla.clearSelection();

        txtId.setText("");
        txtCodigo.setText("");
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtPrecio.setText("");
        txtCantidad.setText("");
        txtPresentacion.setText("");

        cmbUnidad.setSelectedIndex(0);

        if (cmbCategoria.getItemCount() > 0) {
            cmbCategoria.setSelectedIndex(0);
        }

        if (cmbProveedor.getItemCount() > 0) {
            cmbProveedor.setSelectedIndex(0);
        }
    }

    // CONTROL DE ERRORES
    private void ejecutarSeguro(Runnable accion) {

        try {

            accion.run();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese valores numericos validos.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
