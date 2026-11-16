
package com.emuldec.emuldeccrud;

import com.emuldec.emuldeccrud.config.HibernateUtil;
import com.emuldec.emuldeccrud.model.Producto;
import org.hibernate.Session;
import java.util.List;

public class PruebaJPA {

    public static void main(String[] args) {

        try (Session session =
                HibernateUtil.getSessionFactory().openSession()) {

            // CONSULTA 1: PRODUCTOS ORDENADOS POR NOMBRE
            System.out.println(
                    "\n=== PRODUCTOS ORDENADOS POR NOMBRE ===");

            List<Producto> productos = session.createQuery(
                    "SELECT p FROM Producto p "
                    + "ORDER BY p.nombre ASC",
                    Producto.class)
                    .setFirstResult(0)
                    .setMaxResults(5)
                    .getResultList();

            for (Producto p : productos) {
                System.out.println(
                        "ID: " + p.getId()
                        + " | Nombre: " + p.getNombre()
                        + " | Precio: $" + p.getPrecio()
                );
            }

            // CONSULTA 2: PRODUCTOS POR CATEGORIA
            System.out.println(
                    "\n=== PRODUCTOS POR CATEGORIA ===");

            List<Producto> productosCategoria =
                    session.createQuery(
                    "SELECT p FROM Producto p "
                    + "WHERE p.categoria.nombre = :nombre "
                    + "ORDER BY p.precio ASC",
                    Producto.class)
                    .setParameter(
                            "nombre", "Emulsiones asfalticas")
                    .setFirstResult(0)
                    .setMaxResults(5)
                    .getResultList();

            for (Producto p : productosCategoria) {
                System.out.println(
                        "Producto: " + p.getNombre()
                        + " | Precio: $" + p.getPrecio()
                );
            }

            // CONSULTA 3: PRODUCTOS CON PRECIO MAYOR A $40
            System.out.println(
                    "\n=== PRODUCTOS CON PRECIO MAYOR A $40 ===");

            List<Producto> productosPrecio =
                    session.createQuery(
                    "SELECT p FROM Producto p "
                    + "WHERE p.precio > :precio "
                    + "ORDER BY p.precio DESC",
                    Producto.class)
                    .setParameter("precio", 40.0)
                    .setFirstResult(0)
                    .setMaxResults(5)
                    .getResultList();

            for (Producto p : productosPrecio) {
                System.out.println(
                        "Producto: " + p.getNombre()
                        + " | Precio: $" + p.getPrecio()
                );
            }

            // CONSULTA 4: PRODUCTOS POR PROVEEDOR
            System.out.println(
                    "\n=== PRODUCTOS POR PROVEEDOR ===");

            List<Producto> productosProveedor =
                    session.createQuery(
                    "SELECT p FROM Producto p "
                    + "WHERE p.proveedor.nombre = :proveedor "
                    + "ORDER BY p.nombre ASC",
                    Producto.class)
                    .setParameter(
                            "proveedor", "Proveedor EMULDEC")
                    .setFirstResult(0)
                    .setMaxResults(5)
                    .getResultList();

            for (Producto p : productosProveedor) {
                System.out.println(
                        "Producto: " + p.getNombre()
                        + " | Precio: $" + p.getPrecio()
                );
            }

            System.out.println(
                    "\n=== CONSULTAS JPQL FINALIZADAS ===");

        } catch (Exception e) {
            System.err.println(
                    "Error en las consultas JPQL:");
            e.printStackTrace();

        } finally {
            HibernateUtil.shutdown();
        }
    }
}
