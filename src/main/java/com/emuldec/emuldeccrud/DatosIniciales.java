
package com.emuldec.emuldeccrud;

import com.emuldec.emuldeccrud.config.HibernateUtil;
import com.emuldec.emuldeccrud.model.Categoria;
import com.emuldec.emuldeccrud.model.Producto;
import com.emuldec.emuldeccrud.model.Cliente;
import com.emuldec.emuldeccrud.model.Proveedor;

import org.hibernate.Session;
import org.hibernate.Transaction;

public class DatosIniciales {

    public static void cargar() {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction tx = session.beginTransaction();

            try {

                // CATEGORIAS
                Categoria emulsiones = crearCategoria(
                        session, "Emulsiones asfalticas");

                Categoria asfaltos = crearCategoria(
                        session, "Asfalto modificado");

                Categoria sellantes = crearCategoria(
                        session, "Sellantes y pegamentos asfalticos");

                Categoria mezclas = crearCategoria(
                        session, "Mezcla asfaltica en frio");

                Categoria sellantesFrio = crearCategoria(
                        session, "Sellantes en frio");

                Categoria aditivos = crearCategoria(
                        session, "Aditivos");

                // EMULSIONES ASFALTICAS

                crearProducto(session,
                        "EM-001",
                        "CQS-1h-P",
                        "Emulsion asfaltica modificada.",
                        2.80, 5000,
                        "Galon", "Por definir",
                        emulsiones);

                crearProducto(session,
                        "EM-002",
                        "CSS-1h",
                        "Emulsion asfaltica de rotura lenta.",
                        2.10, 8000,
                        "Galon", "Por definir",
                        emulsiones);

                crearProducto(session,
                        "EM-003",
                        "CSS-1h-P",
                        "Emulsion asfaltica modificada con polimeros.",
                        2.65, 6000,
                        "Galon", "Por definir",
                        emulsiones);

                // ASFALTO MODIFICADO

                crearProducto(session,
                        "AM-001",
                        "PMA - RET PG70-22",
                        "Asfalto modificado con polimeros elastomericos RET.",
                        850.00, 120,
                        "Tonelada", "Por definir",
                        asfaltos);

                crearProducto(session,
                        "AM-002",
                        "PMA - SBS PG70-22",
                        "Asfalto modificado con polimeros elastomericos SBS.",
                        920.00, 150,
                        "Tonelada", "Por definir",
                        asfaltos);

                crearProducto(session,
                        "AM-003",
                        "Asfalto-caucho",
                        "Asfalto modificado con caucho.",
                        780.00, 100,
                        "Tonelada", "Por definir",
                        asfaltos);

                // SELLANTES Y PEGAMENTOS

                crearProducto(session,
                        "SP-001",
                        "SELLAFLEX",
                        "Sellante asfaltico.",
                        3.50, 800,
                        "Kilogramo", "Por definir",
                        sellantes);

                crearProducto(session,
                        "SP-002",
                        "SELLAFLEX-J",
                        "Sellante asfaltico para juntas.",
                        4.20, 650,
                        "Kilogramo", "Por definir",
                        sellantes);

                // MEZCLA ASFALTICA EN FRIO

                crearProducto(session,
                        "MF-001",
                        "EMULMIX",
                        "Mezcla asfaltica en frio.",
                        12.50, 1200,
                        "Funda 25 kg", "Funda de 25 kg",
                        mezclas);

                // SELLANTES EN FRIO

                crearProducto(session,
                        "SF-001",
                        "EMULFLEX",
                        "Sellante asfaltico en frio.",
                        18.50, 450,
                        "Galon", "Por definir",
                        sellantesFrio);

                // ADITIVOS

                crearProducto(session,
                        "AD-001",
                        "ASFALPLUS",
                        "Aditivo para aplicaciones asfalticas.",
                        8.50, 300,
                        "Litro", "Por definir",
                        aditivos);

                // CLIENTES DE DEMOSTRACION

                crearCliente(session,
                        "Constructora Andina DEMO",
                        "0000000000",
                        "Quito");

                crearCliente(session,
                        "Infraestructura Vial DEMO",
                        "0000000000",
                        "Guayaquil");

                crearCliente(session,
                        "Constructora del Austro DEMO",
                        "0000000000",
                        "Cuenca");

                // PROVEEDORES DE DEMOSTRACION

                crearProveedor(session,
                        "Proveedor de asfaltos DEMO",
                        "Contacto de demostracion");

                crearProveedor(session,
                        "Proveedor de polimeros DEMO",
                        "Contacto de demostracion");

                crearProveedor(session,
                        "Proveedor de aditivos DEMO",
                        "Contacto de demostracion");

                tx.commit();

                System.out.println(
                        "Catalogo EMULDEC cargado correctamente.");

            } catch (RuntimeException e) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw e;
            }
        }
    }

    // CREAR CATEGORIA SIN DUPLICADOS

    private static Categoria crearCategoria(
            Session session, String nombre) {

        Categoria categoria = session.createQuery(
                "FROM Categoria c "
                + "WHERE LOWER(c.nombre) = LOWER(:nombre)",
                Categoria.class)
                .setParameter("nombre", nombre)
                .setMaxResults(1)
                .uniqueResult();

        if (categoria == null) {

            categoria = new Categoria(nombre);

            session.persist(categoria);
        }

        return categoria;
    }

    // CREAR PRODUCTO SIN DUPLICADOS

    private static void crearProducto(
            Session session,
            String codigo,
            String nombre,
            String descripcion,
            double precio,
            int cantidad,
            String unidad,
            String presentacion,
            Categoria categoria) {

        Producto existente = session.createQuery(
                "FROM Producto p WHERE p.codigo = :codigo",
                Producto.class)
                .setParameter("codigo", codigo)
                .uniqueResult();

        if (existente == null) {

            Producto producto = new Producto(
                    codigo,
                    nombre,
                    descripcion,
                    precio,
                    cantidad,
                    unidad,
                    presentacion,
                    categoria,
                    null);

            session.persist(producto);
        }
    }

    // CREAR CLIENTE SIN DUPLICADOS

    private static void crearCliente(
            Session session,
            String nombre,
            String telefono,
            String direccion) {

        Cliente existente = session.createQuery(
                "FROM Cliente c WHERE c.nombre = :nombre",
                Cliente.class)
                .setParameter("nombre", nombre)
                .setMaxResults(1)
                .uniqueResult();

        if (existente == null) {

            Cliente cliente = new Cliente();

            cliente.setNombre(nombre);
            cliente.setTelefono(telefono);
            cliente.setDireccion(direccion);

            session.persist(cliente);
        }
    }

    // CREAR PROVEEDOR SIN DUPLICADOS

    private static void crearProveedor(
            Session session,
            String nombre,
            String contacto) {

        Proveedor existente = session.createQuery(
                "FROM Proveedor p WHERE p.nombre = :nombre",
                Proveedor.class)
                .setParameter("nombre", nombre)
                .setMaxResults(1)
                .uniqueResult();

        if (existente == null) {

            Proveedor proveedor = new Proveedor(
                    nombre, contacto);

            session.persist(proveedor);
        }
    }

    // EJECUCION INDEPENDIENTE

    public static void main(String[] args) {

        try {

            cargar();

        } finally {

            HibernateUtil.shutdown();
        }
    }
}
