
package com.emuldec.emuldeccrud.vista;

import com.emuldec.emuldeccrud.ProductoDAO;
import com.emuldec.emuldeccrud.PedidoDAO;
import com.emuldec.emuldeccrud.ClienteDAO;
import com.emuldec.emuldeccrud.CategoriaDAO;
import com.emuldec.emuldeccrud.DatosIniciales;
import com.emuldec.emuldeccrud.config.HibernateUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class MenuPrincipal extends JFrame {

    private final Color AZUL = new Color(0, 91, 150);
    private final Color AZUL_OSCURO = new Color(0, 65, 110);
    private final Color CELESTE = new Color(0, 169, 210);
    private final Color FONDO = new Color(241, 245, 249);

    private final JPanel contenido =
            new JPanel(new BorderLayout());

    private final JPanel menu = new JPanel();

    private JButton botonActivo;

    public MenuPrincipal() {

        setTitle("EMULDEC - Sistema de Gestion Empresarial");

        setSize(1350, 800);
        setMinimumSize(new Dimension(1000, 650));

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE);

        setLayout(new BorderLayout());

        // ENCABEZADO
        JPanel encabezado = new JPanel(
                new BorderLayout());

        encabezado.setBackground(AZUL);

        encabezado.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 25, 15, 25));

        JLabel logo = new JLabel("EMULDEC");

        logo.setFont(new Font("Arial", Font.BOLD, 32));
        logo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel(
                "Sistema de Gestion Empresarial");

        subtitulo.setFont(
                new Font("Arial", Font.PLAIN, 16));

        subtitulo.setForeground(Color.WHITE);

        encabezado.add(logo, BorderLayout.WEST);
        encabezado.add(subtitulo, BorderLayout.EAST);

        add(encabezado, BorderLayout.NORTH);

        // MENU LATERAL
        menu.setLayout(
                new BoxLayout(menu, BoxLayout.Y_AXIS));

        menu.setBackground(AZUL_OSCURO);

        menu.setPreferredSize(new Dimension(215, 0));

        menu.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 12, 20, 12));

        JLabel lblMenu = new JLabel("MENU PRINCIPAL");

        lblMenu.setFont(
                new Font("Arial", Font.BOLD, 14));

        lblMenu.setForeground(Color.WHITE);
        lblMenu.setAlignmentX(Component.CENTER_ALIGNMENT);

        menu.add(lblMenu);
        menu.add(Box.createVerticalStrut(25));

        JButton btnInicio = agregarBoton(
                "Inicio", this::mostrarDashboard);

        agregarBoton("Productos", () ->
                mostrarVista(new VistaProductos()));

        agregarBoton("Categorias", () ->
                mostrarVista(new VistaCategorias()));

        agregarBoton("Proveedores", () ->
                mostrarVista(new VistaProveedores()));

        agregarBoton("Clientes", () ->
                mostrarVista(new VistaClientes()));

        agregarBoton("Pedidos", () ->
                mostrarVista(new VistaPedidos()));

        agregarBoton("Consultas JPQL", () ->
                mostrarVista(new VistaConsultas()));

        menu.add(Box.createVerticalGlue());

        agregarBoton("Salir", this::salir);

        add(menu, BorderLayout.WEST);

        // CONTENIDO CENTRAL
        contenido.setBackground(FONDO);

        add(contenido, BorderLayout.CENTER);

        // PIE DE PAGINA
        JPanel pie = new JPanel(new BorderLayout());

        pie.setBackground(AZUL_OSCURO);

        pie.setBorder(
                BorderFactory.createEmptyBorder(
                        8, 15, 8, 15));

        JLabel tecnologia = new JLabel(
                "Java | Hibernate | JPA | PostgreSQL");

        tecnologia.setForeground(Color.WHITE);

        JLabel version = new JLabel(
                "EMULDEC - Version 2.0");

        version.setForeground(Color.WHITE);

        pie.add(tecnologia, BorderLayout.WEST);
        pie.add(version, BorderLayout.EAST);

        add(pie, BorderLayout.SOUTH);

        // CONTROL DE CIERRE
        addWindowListener(
                new java.awt.event.WindowAdapter() {

            @Override
            public void windowClosing(
                    java.awt.event.WindowEvent e) {

                salir();
            }
        });

        activarBoton(btnInicio);

        mostrarDashboard();
    }

    // CREAR BOTONES DEL MENU
    private JButton agregarBoton(
            String texto, Runnable accion) {

        JButton boton = new JButton(texto);

        boton.setFont(
                new Font("Arial", Font.BOLD, 15));

        boton.setForeground(Color.WHITE);
        boton.setBackground(AZUL_OSCURO);

        boton.setFocusPainted(false);
        boton.setBorderPainted(false);

        boton.setHorizontalAlignment(
                SwingConstants.LEFT);

        boton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 48));

        boton.setAlignmentX(Component.CENTER_ALIGNMENT);

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        boton.addActionListener(e -> {

            try {

                accion.run();

                if (!"Salir".equals(texto)) {
                    activarBoton(boton);
                }

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        menu.add(boton);
        menu.add(Box.createVerticalStrut(8));

        return boton;
    }

    // RESALTAR MODULO ACTIVO
    private void activarBoton(JButton boton) {

        if (botonActivo != null) {

            botonActivo.setBackground(AZUL_OSCURO);
        }

        botonActivo = boton;

        botonActivo.setBackground(CELESTE);
    }

    // MOSTRAR VISTA
    private void mostrarVista(JPanel vista) {

        contenido.removeAll();

        contenido.add(vista, BorderLayout.CENTER);

        contenido.revalidate();
        contenido.repaint();
    }

    // DASHBOARD PRINCIPAL
    private void mostrarDashboard() {

        ProductoDAO productoDAO = new ProductoDAO();
        PedidoDAO pedidoDAO = new PedidoDAO();

        long productos = productoDAO.contarProductos();

        long categorias =
                new CategoriaDAO().listarTodos().size();

        long clientes =
                new ClienteDAO().listarTodos().size();

        long pedidos = pedidoDAO.contarPedidos();

        long pendientes = pedidoDAO.contarPendientes();

        double inventario =
                productoDAO.calcularValorInventario();

        double ventas =
                pedidoDAO.calcularTotalVentas();

        JPanel dashboard = new JPanel(
                new BorderLayout(20, 20));

        dashboard.setBackground(FONDO);

        dashboard.setBorder(
                BorderFactory.createEmptyBorder(
                        25, 25, 25, 25));

        // TITULO DEL DASHBOARD
        JPanel bienvenida = new JPanel(
                new GridLayout(2, 1, 5, 5));

        bienvenida.setBackground(FONDO);

        JLabel titulo = new JLabel(
                "Panel de control");

        titulo.setFont(
                new Font("Arial", Font.BOLD, 30));

        titulo.setForeground(AZUL);

        JLabel descripcion = new JLabel(
                "Bienvenido al sistema EMULDEC | "
                + LocalDate.now());

        descripcion.setFont(
                new Font("Arial", Font.PLAIN, 15));

        bienvenida.add(titulo);
        bienvenida.add(descripcion);

        dashboard.add(bienvenida, BorderLayout.NORTH);

        // TARJETAS DE INDICADORES
        JPanel tarjetas = new JPanel(
                new GridLayout(2, 3, 15, 15));

        tarjetas.setBackground(FONDO);

        tarjetas.add(crearTarjeta(
                "PRODUCTOS REGISTRADOS",
                String.valueOf(productos),
                "Catalogo de productos",
                AZUL));

        tarjetas.add(crearTarjeta(
                "CATEGORIAS",
                String.valueOf(categorias),
                "Clasificacion de productos",
                CELESTE));

        tarjetas.add(crearTarjeta(
                "CLIENTES",
                String.valueOf(clientes),
                "Clientes registrados",
                AZUL));

        tarjetas.add(crearTarjeta(
                "VALOR DEL INVENTARIO",
                String.format("$%,.2f", inventario),
                "Valor de existencias",
                CELESTE));

        tarjetas.add(crearTarjeta(
                "PEDIDOS REGISTRADOS",
                String.valueOf(pedidos),
                "Pendientes: " + pendientes,
                AZUL));

        tarjetas.add(crearTarjeta(
                "VENTAS ENTREGADAS",
                String.format("$%,.2f", ventas),
                "Total de pedidos entregados",
                CELESTE));

        dashboard.add(tarjetas, BorderLayout.CENTER);

        // INFORMACION INFERIOR
        JPanel informacion = new JPanel(
                new BorderLayout(10, 10));

        informacion.setBackground(Color.WHITE);

        informacion.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(215, 225, 235)),
                        BorderFactory.createEmptyBorder(
                                20, 20, 20, 20)));

        JLabel lblEmpresa = new JLabel(
                "Sistema de gestion EMULDEC");

        lblEmpresa.setFont(
                new Font("Arial", Font.BOLD, 20));

        lblEmpresa.setForeground(AZUL);

        JTextArea texto = new JTextArea(
                "Gestion de emulsiones asfalticas, "
                + "asfaltos modificados, sellantes, "
                + "mezclas asfalticas y aditivos.\n\n"
                + "Control de inventario, clientes, "
                + "proveedores y pedidos mediante "
                + "persistencia de datos con Hibernate y JPA.");

        texto.setEditable(false);
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setBackground(Color.WHITE);

        texto.setFont(
                new Font("Arial", Font.PLAIN, 15));

        texto.setRows(4);

        JButton btnActualizar = new JButton(
                "Actualizar indicadores");

        btnActualizar.setBackground(AZUL);
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.setFocusPainted(false);

        btnActualizar.addActionListener(e -> {

            try {

                mostrarDashboard();

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this, ex.getMessage());
            }
        });

        informacion.add(lblEmpresa, BorderLayout.NORTH);
        informacion.add(texto, BorderLayout.CENTER);
        informacion.add(btnActualizar, BorderLayout.SOUTH);

        dashboard.add(informacion, BorderLayout.SOUTH);

        mostrarVista(dashboard);
    }

    // CREAR TARJETAS
    private JPanel crearTarjeta(
            String titulo,
            String valor,
            String descripcion,
            Color color) {

        JPanel tarjeta = new JPanel(
                new BorderLayout(5, 10));

        tarjeta.setBackground(Color.WHITE);

        tarjeta.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                5, 0, 0, 0, color),
                        BorderFactory.createEmptyBorder(
                                15, 15, 15, 15)));

        JLabel lblTitulo = new JLabel(titulo);

        lblTitulo.setFont(
                new Font("Arial", Font.BOLD, 13));

        lblTitulo.setForeground(
                new Color(80, 95, 110));

        JLabel lblValor = new JLabel(valor);

        lblValor.setFont(
                new Font("Arial", Font.BOLD, 30));

        lblValor.setForeground(color);

        JLabel lblDescripcion =
                new JLabel(descripcion);

        lblDescripcion.setFont(
                new Font("Arial", Font.PLAIN, 12));

        tarjeta.add(lblTitulo, BorderLayout.NORTH);
        tarjeta.add(lblValor, BorderLayout.CENTER);
        tarjeta.add(lblDescripcion, BorderLayout.SOUTH);

        return tarjeta;
    }

    // CERRAR SISTEMA
    private void salir() {

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "Desea salir del sistema EMULDEC?",
                "Cerrar sistema",
                JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {

            HibernateUtil.shutdown();

            dispose();

            System.exit(0);
        }
    }

    // METODO PRINCIPAL
    public static void main(String[] args) {

        try {

            UIManager.setLookAndFeel(
                    UIManager.getCrossPlatformLookAndFeelClassName());

            // CARGAR CATALOGO AUTOMATICAMENTE
            //DatosIniciales.cargar();

            SwingUtilities.invokeLater(() -> {

                try {

                    new MenuPrincipal().setVisible(true);

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                            null,
                            e.getMessage(),
                            "Error al iniciar",
                            JOptionPane.ERROR_MESSAGE);
                }
            });

        } catch (Exception | ExceptionInInitializerError e) {

            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo iniciar EMULDEC:\n"
                    + e.getMessage(),
                    "Error de conexion",
                    JOptionPane.ERROR_MESSAGE);

            e.printStackTrace();
        }
    }
}
