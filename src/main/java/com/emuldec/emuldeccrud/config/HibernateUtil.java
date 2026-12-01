
package com.emuldec.emuldeccrud.config;

import com.emuldec.emuldeccrud.model.Producto;
import com.emuldec.emuldeccrud.model.Categoria;
import com.emuldec.emuldeccrud.model.Proveedor;
import com.emuldec.emuldeccrud.model.Cliente;
import com.emuldec.emuldeccrud.model.Pedido;
import com.emuldec.emuldeccrud.model.DetallePedido;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private static final SessionFactory sessionFactory =
            construirSessionFactory();

    private static SessionFactory construirSessionFactory() {

        try {

            Configuration configuration = new Configuration();

            // CARGAR CONFIGURACION DE POSTGRESQL
            configuration.configure("hibernate.cfg.xml");

            // REGISTRAR ENTIDADES JPA
            configuration.addAnnotatedClass(Producto.class);
            configuration.addAnnotatedClass(Categoria.class);
            configuration.addAnnotatedClass(Proveedor.class);
            configuration.addAnnotatedClass(Cliente.class);
            configuration.addAnnotatedClass(Pedido.class);
            configuration.addAnnotatedClass(DetallePedido.class);

            // CONSTRUIR SESSION FACTORY
            return configuration.buildSessionFactory();

        } catch (Exception e) {

            System.err.println(
                    "Error al inicializar Hibernate: "
                    + e.getMessage());

            throw new ExceptionInInitializerError(e);
        }
    }

    // OBTENER SESSION FACTORY
    public static SessionFactory getSessionFactory() {

        return sessionFactory;
    }

    // CERRAR CONEXION
    public static void shutdown() {

        if (sessionFactory != null
                && !sessionFactory.isClosed()) {

            sessionFactory.close();
        }
    }
}
