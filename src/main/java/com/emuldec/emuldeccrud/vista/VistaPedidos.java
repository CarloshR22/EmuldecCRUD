
package com.emuldec.emuldeccrud.vista;

import com.emuldec.emuldeccrud.PedidoDAO;
import com.emuldec.emuldeccrud.ClienteDAO;
import com.emuldec.emuldeccrud.ProductoDAO;

import com.emuldec.emuldeccrud.model.Pedido;
import com.emuldec.emuldeccrud.model.Cliente;
import com.emuldec.emuldeccrud.model.Producto;
import com.emuldec.emuldeccrud.model.DetallePedido;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VistaPedidos extends JPanel {

    private final PedidoDAO dao = new PedidoDAO();

    private final Color AZUL = new Color(0, 91, 150);
    private final Color CELESTE = new Color(0, 169, 210);
    private final Color FONDO = new Color(241, 245, 249);

    private final JTextField txtId = new JTextField();

    private final JTextField txtFecha =
            new JTextField(LocalDate.now().toString());

    private final JTextField txtCantidad =
            new JTextField("1");

    private final JComboBox<Cliente> cmbCliente =
            new JComboBox<>();

    private final JComboBox<Producto> cmbProducto =
            new JComboBox<>();

    private final JComboBox<String> cmbEstado =
            new JComboBox<>(new String[]{
                "Pendiente",
                "En proceso",
                "Entregado",
                "Cancelado"
            });

    private final JLabel lblPrecio =
            new JLabel("Precio: $0.00");

    private final JLabel lblStock =
            new JLabel("Stock: 0");

    private final JLabel lblTotal =
            new JLabel("TOTAL: $0.00");

    private final List<DetallePedido> detalles =
            new ArrayList<>();

    private final DefaultTableModel modeloDetalles =
            crearModelo(new String[]{
                "Codigo", "Producto", "Cantidad",
                "Unidad", "Precio ($)", "Subtotal ($)"
            });

    private final DefaultTableModel modeloPedidos =
            crearModelo(new String[]{
                "ID", "Fecha", "Cliente",
                "Estado", "Total ($)"
            });

    private final JTable tablaDetalles =
            new JTable(modeloDetalles);

    private final JTable tablaPedidos =
            new JTable(modeloPedidos);

    public VistaPedidos() {

        setLayout(new BorderLayout(10, 10));
        setBackground(FONDO);

        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        // TITULO
        JLabel titulo = new JLabel("Gestion de pedidos");

        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setForeground(AZUL);

        add(titulo, BorderLayout.NORTH);

        // DATOS DEL PEDIDO
        JPanel formulario = new JPanel(
                new GridLayout(2, 4, 8, 8));

        formulario.setBackground(FONDO);

        txtId.setEditable(false);

        formulario.add(new JLabel("ID:"));
        formulario.add(txtId);

        formulario.add(new JLabel("Fecha:"));
        formulario.add(txtFecha);

        formulario.add(new JLabel("Cliente:"));
        formulario.add(cmbCliente);

        formulario.add(new JLabel("Estado:"));
        formulario.add(cmbEstado);

        formulario.setBorder(
                BorderFactory.createTitledBorder(
                        "Datos del pedido"));

        // SELECCION DE PRODUCTOS
        JPanel productos = new JPanel(
                new GridLayout(3, 2, 8, 8));

        productos.setBackground(FONDO);

        productos.add(new JLabel("Producto:"));
        productos.add(cmbProducto);

        productos.add(new JLabel("Cantidad:"));
        productos.add(txtCantidad);

        productos.add(lblPrecio);
        productos.add(lblStock);

        JButton btnAgregar =
                crearBoton("Agregar producto", CELESTE);

        JButton btnQuitar =
                crearBoton("Quitar producto",
                        new Color(190, 65, 65));

        JPanel botonesDetalle = new JPanel();

        botonesDetalle.setBackground(FONDO);
        botonesDetalle.add(btnAgregar);
        botonesDetalle.add(btnQuitar);

        JPanel seleccion = new JPanel(
                new BorderLayout(5, 5));

        seleccion.setBackground(FONDO);

        seleccion.setBorder(
                BorderFactory.createTitledBorder(
                        "Agregar productos al pedido"));

        seleccion.add(productos, BorderLayout.CENTER);
        seleccion.add(botonesDetalle, BorderLayout.SOUTH);

        // TABLA DE DETALLES
        personalizarTabla(tablaDetalles);

        JPanel panelDetalles = new JPanel(
                new BorderLayout(5, 5));

        panelDetalles.setBackground(FONDO);

        panelDetalles.setBorder(
                BorderFactory.createTitledBorder(
                        "Detalle del pedido"));

        panelDetalles.add(
                new JScrollPane(tablaDetalles),
                BorderLayout.CENTER);

        lblTotal.setFont(
                new Font("Arial", Font.BOLD, 22));

        lblTotal.setForeground(AZUL);
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);

        panelDetalles.add(lblTotal, BorderLayout.SOUTH);

        // BOTONES PRINCIPALES
        JButton btnGuardar =
                crearBoton("Guardar", CELESTE);

        JButton btnBuscar =
                crearBoton("Buscar", AZUL);

        JButton btnActualizar =
                crearBoton("Actualizar", AZUL);

        JButton btnEliminar =
                crearBoton("Eliminar",
                        new Color(190, 65, 65));

        JButton btnLimpiar =
                crearBoton("Limpiar", AZUL);

        JButton btnListar =
                crearBoton("Listar", AZUL);

        JPanel botones = new JPanel();

        botones.setBackground(FONDO);

        botones.add(btnGuardar);
        botones.add(btnBuscar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);
        botones.add(btnListar);

        // PANEL SUPERIOR
        JPanel superior = new JPanel(
                new BorderLayout(5, 5));

        superior.setBackground(FONDO);

        superior.add(formulario, BorderLayout.NORTH);
        superior.add(seleccion, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.SOUTH);

        // TABLA DE PEDIDOS
        personalizarTabla(tablaPedidos);

        JPanel panelPedidos = new JPanel(
                new BorderLayout());

        panelPedidos.setBorder(
                BorderFactory.createTitledBorder(
                        "Pedidos registrados"));

        panelPedidos.add(
                new JScrollPane(tablaPedidos),
                BorderLayout.CENTER);

        JSplitPane division = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                panelDetalles,
                panelPedidos);

        division.setResizeWeight(0.5);
        division.setContinuousLayout(true);

        JPanel centro = new JPanel(
                new BorderLayout(5, 5));

        centro.add(superior, BorderLayout.NORTH);
        centro.add(division, BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        // MOSTRAR NOMBRES DE CLIENTES
        cmbCliente.setRenderer(
                new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value,
                    int index, boolean selected,
                    boolean focus) {

                super.getListCellRendererComponent(
                        list, value, index, selected, focus);

                if (value instanceof Cliente c) {
                    setText(c.getNombre());
                } else {
                    setText("Seleccione cliente");
                }

                return this;
            }
        });

        // MOSTRAR NOMBRES DE PRODUCTOS
        cmbProducto.setRenderer(
                new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value,
                    int index, boolean selected,
                    boolean focus) {

                super.getListCellRendererComponent(
                        list, value, index, selected, focus);

                if (value instanceof Producto p) {
                    setText(p.toString());
                } else {
                    setText("Seleccione producto");
                }

                return this;
            }
        });

        // EVENTOS
        cmbProducto.addActionListener(e ->
                mostrarInformacionProducto());

        btnAgregar.addActionListener(e ->
                ejecutarSeguro(this::agregarProducto));

        btnQuitar.addActionListener(e ->
                ejecutarSeguro(this::quitarProducto));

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
                ejecutarSeguro(this::listar));

        tablaPedidos.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()
                            && tablaPedidos.getSelectedRow() >= 0) {

                        ejecutarSeguro(this::seleccionarPedido);
                    }
                });

        ejecutarSeguro(() -> {
            cargarCombos();
            listar();
        });
    }

    // CREAR MODELO DE TABLA
    private DefaultTableModel crearModelo(String[] columnas) {

        return new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    // PERSONALIZAR TABLAS
    private void personalizarTabla(JTable tabla) {

        tabla.setRowHeight(26);

        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabla.getTableHeader().setBackground(AZUL);
        tabla.getTableHeader().setForeground(Color.WHITE);
    }

    // CREAR BOTONES
    private JButton crearBoton(String texto, Color color) {

        JButton boton = new JButton(texto);

        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return boton;
    }

    // CARGAR CLIENTES Y PRODUCTOS
    private void cargarCombos() {

        cmbCliente.removeAllItems();
        cmbProducto.removeAllItems();

        cmbCliente.addItem(null);
        cmbProducto.addItem(null);

        for (Cliente c : new ClienteDAO().listarTodos()) {
            cmbCliente.addItem(c);
        }

        for (Producto p : new ProductoDAO().listarTodos()) {
            cmbProducto.addItem(p);
        }
    }

    // MOSTRAR PRECIO Y STOCK
    private void mostrarInformacionProducto() {

        Producto p =
                (Producto) cmbProducto.getSelectedItem();

        if (p == null) {

            lblPrecio.setText("Precio: $0.00");
            lblStock.setText("Stock: 0");

            return;
        }

        lblPrecio.setText(String.format(
                "Precio: $%.2f", p.getPrecio()));

        lblStock.setText(
                "Stock: " + p.getCantidad()
                + " " + (p.getUnidadMedida() == null
                        ? "" : p.getUnidadMedida()));
    }

    // AGREGAR PRODUCTO
    private void agregarProducto() {

        Producto producto =
                (Producto) cmbProducto.getSelectedItem();

        if (producto == null) {

            throw new IllegalArgumentException(
                    "Seleccione un producto.");
        }

        int cantidad = Integer.parseInt(
                txtCantidad.getText().trim());

        if (cantidad <= 0) {

            throw new IllegalArgumentException(
                    "Ingrese una cantidad mayor a cero.");
        }

        for (DetallePedido detalle : detalles) {

            if (detalle.getProducto().getId()
                    .equals(producto.getId())
                    && Double.compare(
                            detalle.getPrecioUnitario(),
                            producto.getPrecio()) == 0) {

                detalle.setCantidad(Math.addExact(
                        detalle.getCantidad(), cantidad));

                actualizarDetalles();
                return;
            }
        }

        detalles.add(new DetallePedido(
                producto,
                cantidad,
                producto.getPrecio()));

        actualizarDetalles();
    }

    // QUITAR PRODUCTO
    private void quitarProducto() {

        int fila = tablaDetalles.getSelectedRow();

        if (fila < 0) {

            throw new IllegalArgumentException(
                    "Seleccione un producto del detalle.");
        }

        detalles.remove(
                tablaDetalles.convertRowIndexToModel(fila));

        actualizarDetalles();
    }

    // ACTUALIZAR TABLA Y TOTAL
    private void actualizarDetalles() {

        modeloDetalles.setRowCount(0);

        double total = 0;

        for (DetallePedido d : detalles) {

            Producto p = d.getProducto();

            modeloDetalles.addRow(new Object[]{
                p.getCodigo(),
                p.getNombre(),
                d.getCantidad(),
                p.getUnidadMedida(),
                String.format("%.2f", d.getPrecioUnitario()),
                String.format("%.2f", d.getSubtotal())
            });

            total += d.getSubtotal();
        }

        lblTotal.setText(String.format(
                "TOTAL: $%,.2f", total));
    }

    // OBTENER DATOS DEL PEDIDO
    private Pedido obtenerPedido() {

        Cliente cliente =
                (Cliente) cmbCliente.getSelectedItem();

        if (cliente == null) {

            throw new IllegalArgumentException(
                    "Seleccione un cliente.");
        }

        if (detalles.isEmpty()) {

            throw new IllegalArgumentException(
                    "Agregue al menos un producto.");
        }

        LocalDate fecha = LocalDate.parse(
                txtFecha.getText().trim());

        Pedido pedido = new Pedido(
                fecha,
                (String) cmbEstado.getSelectedItem(),
                cliente);

        for (DetallePedido d : detalles) {

            DetallePedido copia = new DetallePedido(
                    d.getProducto(),
                    d.getCantidad(),
                    d.getPrecioUnitario());

            copia.setId(d.getId());

            pedido.agregarDetalle(copia);
        }

        return pedido;
    }

    // GUARDAR PEDIDO
    private void guardar() {

        if (!txtId.getText().isEmpty()) {

            throw new IllegalArgumentException(
                    "Presione Limpiar para crear un pedido nuevo.");
        }

        dao.guardar(obtenerPedido());

        JOptionPane.showMessageDialog(
                this, "Pedido guardado correctamente.");

        recargar();
    }

    // BUSCAR PEDIDO
    private void buscar() {

        String valor = JOptionPane.showInputDialog(
                this, "Ingrese el ID del pedido:");

        if (valor == null || valor.isBlank()) {
            return;
        }

        Pedido pedido = dao.buscarPorId(
                Long.parseLong(valor.trim()));

        if (pedido == null) {

            JOptionPane.showMessageDialog(
                    this, "Pedido no encontrado.");

            return;
        }

        llenarFormulario(pedido);
    }

    // ACTUALIZAR PEDIDO
    private void actualizar() {

        if (txtId.getText().isEmpty()) {

            throw new IllegalArgumentException(
                    "Seleccione un pedido.");
        }

        Pedido pedido = obtenerPedido();

        pedido.setId(
                Long.parseLong(txtId.getText()));

        dao.actualizar(pedido);

        JOptionPane.showMessageDialog(
                this, "Pedido actualizado correctamente.");

        recargar();
    }

    // ELIMINAR PEDIDO
    private void eliminar() {

        if (txtId.getText().isEmpty()) {

            throw new IllegalArgumentException(
                    "Seleccione un pedido.");
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "Desea eliminar el pedido seleccionado?",
                "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {

            dao.eliminar(
                    Long.parseLong(txtId.getText()));

            JOptionPane.showMessageDialog(
                    this, "Pedido eliminado correctamente.");

            recargar();
        }
    }

    // LISTAR PEDIDOS
    private void listar() {

        modeloPedidos.setRowCount(0);

        for (Pedido p : dao.listarTodos()) {

            modeloPedidos.addRow(new Object[]{
                p.getId(),
                p.getFecha(),
                p.getCliente().getNombre(),
                p.getEstado(),
                String.format("%.2f", p.getTotal())
            });
        }
    }

    // SELECCIONAR PEDIDO
    private void seleccionarPedido() {

        int fila = tablaPedidos.getSelectedRow();

        if (fila >= 0) {

            int filaModelo =
                    tablaPedidos.convertRowIndexToModel(fila);

            Long id = ((Number) modeloPedidos
                    .getValueAt(filaModelo, 0)).longValue();

            Pedido pedido = dao.buscarPorId(id);

            if (pedido != null) {
                llenarFormulario(pedido);
            }
        }
    }

    // LLENAR FORMULARIO
    private void llenarFormulario(Pedido p) {

        txtId.setText(String.valueOf(p.getId()));
        txtFecha.setText(p.getFecha().toString());

        cmbEstado.setSelectedItem(p.getEstado());
        cmbCliente.setSelectedIndex(0);

        for (int i = 1; i < cmbCliente.getItemCount(); i++) {

            if (cmbCliente.getItemAt(i).getId()
                    .equals(p.getCliente().getId())) {

                cmbCliente.setSelectedIndex(i);
                break;
            }
        }

        detalles.clear();
        detalles.addAll(p.getDetalles());

        actualizarDetalles();
    }

    // LIMPIAR
    private void limpiar() {

        tablaPedidos.clearSelection();
        tablaDetalles.clearSelection();

        txtId.setText("");
        txtFecha.setText(LocalDate.now().toString());
        txtCantidad.setText("1");

        cmbEstado.setSelectedIndex(0);

        if (cmbCliente.getItemCount() > 0) {
            cmbCliente.setSelectedIndex(0);
        }

        if (cmbProducto.getItemCount() > 0) {
            cmbProducto.setSelectedIndex(0);
        }

        detalles.clear();

        actualizarDetalles();
    }

    // RECARGAR DATOS
    private void recargar() {

        limpiar();
        cargarCombos();
        listar();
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

        } catch (java.time.format.DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese la fecha en formato AAAA-MM-DD.",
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
