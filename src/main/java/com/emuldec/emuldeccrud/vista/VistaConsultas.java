
package com.emuldec.emuldeccrud.vista;

import com.emuldec.emuldeccrud.config.HibernateUtil;
import com.emuldec.emuldeccrud.model.Producto;
import com.emuldec.emuldeccrud.model.Pedido;

import org.hibernate.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Locale;

public class VistaConsultas extends JPanel {

    private final Color AZUL = new Color(0, 91, 150);
    private final Color CELESTE = new Color(0, 169, 210);
    private final Color FONDO = new Color(241, 245, 249);

    private final JComboBox<String> cmbConsulta =
            new JComboBox<>(new String[]{
                "Todos los productos",
                "Productos por categoria",
                "Productos por proveedor",
                "Productos por precio superior",
                "Productos con stock bajo",
                "Buscar producto por codigo",
                "Todos los pedidos",
                "Pedidos por estado",
                "Pedidos por cliente"
            });

    private final JTextField txtParametro = new JTextField();

    private final JLabel lblParametro =
            new JLabel("Parametro:");

    private final JLabel lblResultados =
            new JLabel("Resultados: 0");

    private final JTextArea txtJPQL =
            new JTextArea(4, 30);

    private final DefaultTableModel modelo =
            new DefaultTableModel() {

                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };

    private final JTable tabla = new JTable(modelo);

    public VistaConsultas() {

        setLayout(new BorderLayout(10, 10));
        setBackground(FONDO);

        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        // TITULO
        JLabel titulo = new JLabel("Consultas JPQL");

        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setForeground(AZUL);

        add(titulo, BorderLayout.NORTH);

        // FORMULARIO
        JPanel formulario = new JPanel(
                new GridLayout(2, 2, 10, 10));

        formulario.setBackground(FONDO);

        formulario.add(new JLabel("Tipo de consulta:"));
        formulario.add(cmbConsulta);

        formulario.add(lblParametro);
        formulario.add(txtParametro);

        // BOTONES
        JButton btnConsultar =
                crearBoton("Ejecutar consulta", CELESTE);

        JButton btnLimpiar =
                crearBoton("Limpiar", AZUL);

        JPanel botones = new JPanel();

        botones.setBackground(FONDO);
        botones.add(btnConsultar);
        botones.add(btnLimpiar);

        // MOSTRAR CODIGO JPQL
        txtJPQL.setEditable(false);
        txtJPQL.setLineWrap(true);
        txtJPQL.setWrapStyleWord(true);

        txtJPQL.setFont(
                new Font("Monospaced", Font.PLAIN, 14));

        txtJPQL.setBackground(new Color(230, 237, 245));

        JPanel panelJPQL = new JPanel(new BorderLayout());

        panelJPQL.setBorder(
                BorderFactory.createTitledBorder(
                        "Consulta JPQL ejecutada"));

        panelJPQL.add(
                new JScrollPane(txtJPQL),
                BorderLayout.CENTER);

        JPanel superior = new JPanel(
                new BorderLayout(10, 10));

        superior.setBackground(FONDO);

        superior.add(formulario, BorderLayout.NORTH);
        superior.add(botones, BorderLayout.CENTER);
        superior.add(panelJPQL, BorderLayout.SOUTH);

        // TABLA
        tabla.setRowHeight(28);

        tabla.getTableHeader().setBackground(AZUL);
        tabla.getTableHeader().setForeground(Color.WHITE);

        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        lblResultados.setFont(
                new Font("Arial", Font.BOLD, 15));

        lblResultados.setForeground(AZUL);

        JPanel centro = new JPanel(
                new BorderLayout(10, 10));

        centro.setBackground(FONDO);

        centro.add(superior, BorderLayout.NORTH);

        centro.add(
                new JScrollPane(tabla),
                BorderLayout.CENTER);

        centro.add(lblResultados, BorderLayout.SOUTH);

        add(centro, BorderLayout.CENTER);

        // EVENTOS
        cmbConsulta.addActionListener(e ->
                cambiarParametro());

        btnConsultar.addActionListener(e ->
                ejecutarConsulta());

        btnLimpiar.addActionListener(e ->
                limpiar());

        cambiarParametro();
    }

    // PERSONALIZAR BOTONES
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

    // CAMBIAR PARAMETRO
    private void cambiarParametro() {

        txtParametro.setText("");
        txtParametro.setEnabled(true);

        switch (cmbConsulta.getSelectedIndex()) {

            case 0, 6 -> {

                lblParametro.setText("No requiere parametro:");
                txtParametro.setEnabled(false);
            }

            case 1 ->
                lblParametro.setText("Nombre de categoria:");

            case 2 ->
                lblParametro.setText("Nombre de proveedor:");

            case 3 ->
                lblParametro.setText("Precio minimo:");

            case 4 ->
                lblParametro.setText("Stock maximo:");

            case 5 ->
                lblParametro.setText("Codigo del producto:");

            case 7 ->
                lblParametro.setText("Estado del pedido:");

            case 8 ->
                lblParametro.setText("Nombre del cliente:");
        }
    }

    // EJECUTAR CONSULTAS
    private void ejecutarConsulta() {

        modelo.setRowCount(0);
        txtJPQL.setText("");
        lblResultados.setText("Resultados: 0");

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            String parametro =
                    txtParametro.getText().trim();

            String baseProductos =
                    "SELECT p FROM Producto p "
                    + "LEFT JOIN FETCH p.categoria c "
                    + "LEFT JOIN FETCH p.proveedor pr ";

            String basePedidos =
                    "SELECT p FROM Pedido p "
                    + "JOIN FETCH p.cliente c ";

            String jpql;

            switch (cmbConsulta.getSelectedIndex()) {

                // TODOS LOS PRODUCTOS
                case 0 -> {

                    jpql = baseProductos
                            + "ORDER BY p.id";

                    txtJPQL.setText(jpql);

                    mostrarProductos(
                            session.createQuery(
                                    jpql, Producto.class)
                                    .list());
                }

                // PRODUCTOS POR CATEGORIA
                case 1 -> {

                    validarParametro(parametro);

                    jpql = baseProductos
                            + "WHERE LOWER(c.nombre) LIKE :nombre "
                            + "ORDER BY p.nombre";

                    txtJPQL.setText(jpql);

                    mostrarProductos(
                            session.createQuery(
                                    jpql, Producto.class)
                                    .setParameter("nombre",
                                            convertirBusqueda(parametro))
                                    .list());
                }

                // PRODUCTOS POR PROVEEDOR
                case 2 -> {

                    validarParametro(parametro);

                    jpql = baseProductos
                            + "WHERE LOWER(pr.nombre) LIKE :nombre "
                            + "ORDER BY p.nombre";

                    txtJPQL.setText(jpql);

                    mostrarProductos(
                            session.createQuery(
                                    jpql, Producto.class)
                                    .setParameter("nombre",
                                            convertirBusqueda(parametro))
                                    .list());
                }

                // PRODUCTOS POR PRECIO
                case 3 -> {

                    validarParametro(parametro);

                    double precio =
                            Double.parseDouble(parametro);

                    if (!Double.isFinite(precio) || precio < 0) {

                        throw new IllegalArgumentException(
                                "Ingrese un precio valido.");
                    }

                    jpql = baseProductos
                            + "WHERE p.precio > :precio "
                            + "ORDER BY p.precio";

                    txtJPQL.setText(jpql);

                    mostrarProductos(
                            session.createQuery(
                                    jpql, Producto.class)
                                    .setParameter("precio", precio)
                                    .list());
                }

                // PRODUCTOS CON STOCK BAJO
                case 4 -> {

                    validarParametro(parametro);

                    int stock = Integer.parseInt(parametro);

                    if (stock < 0) {

                        throw new IllegalArgumentException(
                                "Ingrese un stock valido.");
                    }

                    jpql = baseProductos
                            + "WHERE p.cantidad <= :stock "
                            + "ORDER BY p.cantidad";

                    txtJPQL.setText(jpql);

                    mostrarProductos(
                            session.createQuery(
                                    jpql, Producto.class)
                                    .setParameter("stock", stock)
                                    .list());
                }

                // BUSCAR PRODUCTO POR CODIGO
                case 5 -> {

                    validarParametro(parametro);

                    jpql = baseProductos
                            + "WHERE UPPER(p.codigo) = :codigo";

                    txtJPQL.setText(jpql);

                    mostrarProductos(
                            session.createQuery(
                                    jpql, Producto.class)
                                    .setParameter("codigo",
                                            parametro.toUpperCase(Locale.ROOT))
                                    .list());
                }

                // TODOS LOS PEDIDOS
                case 6 -> {

                    jpql = basePedidos
                            + "ORDER BY p.fecha DESC";

                    txtJPQL.setText(jpql);

                    mostrarPedidos(
                            session.createQuery(
                                    jpql, Pedido.class)
                                    .list());
                }

                // PEDIDOS POR ESTADO
                case 7 -> {

                    validarParametro(parametro);

                    jpql = basePedidos
                            + "WHERE LOWER(p.estado) = :estado "
                            + "ORDER BY p.fecha DESC";

                    txtJPQL.setText(jpql);

                    mostrarPedidos(
                            session.createQuery(
                                    jpql, Pedido.class)
                                    .setParameter("estado",
                                            parametro.toLowerCase(Locale.ROOT))
                                    .list());
                }

                // PEDIDOS POR CLIENTE
                case 8 -> {

                    validarParametro(parametro);

                    jpql = basePedidos
                            + "WHERE LOWER(c.nombre) LIKE :nombre "
                            + "ORDER BY p.fecha DESC";

                    txtJPQL.setText(jpql);

                    mostrarPedidos(
                            session.createQuery(
                                    jpql, Pedido.class)
                                    .setParameter("nombre",
                                            convertirBusqueda(parametro))
                                    .list());
                }
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese un valor numerico valido.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Error en la consulta",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // MOSTRAR PRODUCTOS
    private void mostrarProductos(List<Producto> productos) {

        modelo.setRowCount(0);

        modelo.setColumnIdentifiers(new String[]{
            "ID", "Codigo", "Producto", "Precio ($)",
            "Stock", "Unidad", "Categoria",
            "Proveedor", "Valor inventario ($)"
        });

        double totalInventario = 0;

        for (Producto p : productos) {

            double valor =
                    p.getPrecio() * p.getCantidad();

            totalInventario += valor;

            modelo.addRow(new Object[]{
                p.getId(),
                p.getCodigo(),
                p.getNombre(),
                String.format("%.2f", p.getPrecio()),
                p.getCantidad(),
                p.getUnidadMedida(),

                p.getCategoria() == null
                ? "Sin categoria"
                : p.getCategoria().getNombre(),

                p.getProveedor() == null
                ? "Sin proveedor"
                : p.getProveedor().getNombre(),

                String.format("%.2f", valor)
            });
        }

        ajustarColumnas(new int[]{
            45, 90, 260, 90, 70,
            100, 210, 180, 150
        });

        lblResultados.setText(String.format(
                "Resultados: %d | Valor inventario: $%,.2f",
                productos.size(),
                totalInventario));
    }

    // MOSTRAR PEDIDOS
    private void mostrarPedidos(List<Pedido> pedidos) {

        modelo.setRowCount(0);

        modelo.setColumnIdentifiers(new String[]{
            "ID", "Fecha", "Cliente", "Estado", "Total ($)"
        });

        double total = 0;

        for (Pedido p : pedidos) {

            modelo.addRow(new Object[]{
                p.getId(),
                p.getFecha(),
                p.getCliente().getNombre(),
                p.getEstado(),
                String.format("%.2f", p.getTotal())
            });

            total += p.getTotal();
        }

        ajustarColumnas(new int[]{
            60, 120, 260, 130, 130
        });

        lblResultados.setText(String.format(
                "Resultados: %d | Total de pedidos: $%,.2f",
                pedidos.size(),
                total));
    }

    // AJUSTAR COLUMNAS
    private void ajustarColumnas(int[] anchos) {

        for (int i = 0; i < anchos.length; i++) {

            tabla.getColumnModel().getColumn(i)
                    .setPreferredWidth(anchos[i]);
        }
    }

    // VALIDAR PARAMETRO
    private void validarParametro(String parametro) {

        if (parametro.isEmpty()) {

            throw new IllegalArgumentException(
                    "Ingrese un parametro para la consulta.");
        }
    }

    // PREPARAR BUSQUEDA PARCIAL
    private String convertirBusqueda(String texto) {

        return "%" + texto.toLowerCase(Locale.ROOT) + "%";
    }

    // LIMPIAR
    private void limpiar() {

        cmbConsulta.setSelectedIndex(0);

        txtParametro.setText("");
        txtJPQL.setText("");

        modelo.setRowCount(0);
        modelo.setColumnCount(0);

        lblResultados.setText("Resultados: 0");

        cambiarParametro();
    }
}
