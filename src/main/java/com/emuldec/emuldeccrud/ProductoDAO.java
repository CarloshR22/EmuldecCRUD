
package com.emuldec.emuldeccrud;

import com.emuldec.emuldeccrud.config.HibernateUtil;
import com.emuldec.emuldeccrud.model.Producto;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class ProductoDAO {

    // GUARDAR PRODUCTO
    public void guardar(Producto producto) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction tx = session.beginTransaction();

            try {
                session.persist(producto);
                tx.commit();

            } catch (RuntimeException e) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw e;
            }
        }
    }

    // LISTAR TODOS LOS PRODUCTOS
    public List<Producto> listarTodos() {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                    "SELECT p FROM Producto p "
                    + "LEFT JOIN FETCH p.categoria "
                    + "LEFT JOIN FETCH p.proveedor "
                    + "ORDER BY p.id",
                    Producto.class).list();
        }
    }

    // BUSCAR PRODUCTO POR ID
    public Producto buscarPorId(Long id) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                    "SELECT p FROM Producto p "
                    + "LEFT JOIN FETCH p.categoria "
                    + "LEFT JOIN FETCH p.proveedor "
                    + "WHERE p.id = :id",
                    Producto.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }

    // BUSCAR PRODUCTO POR CODIGO
    public Producto buscarPorCodigo(String codigo) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                    "SELECT p FROM Producto p "
                    + "LEFT JOIN FETCH p.categoria "
                    + "LEFT JOIN FETCH p.proveedor "
                    + "WHERE p.codigo = :codigo",
                    Producto.class)
                    .setParameter("codigo", codigo)
                    .uniqueResult();
        }
    }

    // BUSCAR PRODUCTOS POR NOMBRE
    public List<Producto> buscarPorNombre(String nombre) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                    "SELECT p FROM Producto p "
                    + "LEFT JOIN FETCH p.categoria "
                    + "LEFT JOIN FETCH p.proveedor "
                    + "WHERE LOWER(p.nombre) LIKE :nombre "
                    + "ORDER BY p.nombre",
                    Producto.class)
                    .setParameter("nombre",
                            "%" + nombre.toLowerCase() + "%")
                    .list();
        }
    }

    // ACTUALIZAR PRODUCTO
    public void actualizar(Producto producto) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction tx = session.beginTransaction();

            try {
                session.merge(producto);
                tx.commit();

            } catch (RuntimeException e) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw e;
            }
        }
    }

    // ELIMINAR PRODUCTO
    public void eliminar(Long id) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction tx = session.beginTransaction();

            try {

                Producto producto =
                        session.get(Producto.class, id);

                if (producto == null) {
                    throw new IllegalArgumentException(
                            "Producto no encontrado.");
                }

                session.remove(producto);
                tx.commit();

            } catch (RuntimeException e) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw e;
            }
        }
    }

    // CALCULAR VALOR TOTAL DEL INVENTARIO
    public double calcularValorInventario() {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Double total = session.createQuery(
                    "SELECT SUM(p.precio * p.cantidad) "
                    + "FROM Producto p",
                    Double.class).uniqueResult();

            return total == null ? 0.0 : total;
        }
    }

    // CONTAR PRODUCTOS REGISTRADOS
    public long contarProductos() {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                    "SELECT COUNT(p) FROM Producto p",
                    Long.class).uniqueResult();
        }
    }
}
