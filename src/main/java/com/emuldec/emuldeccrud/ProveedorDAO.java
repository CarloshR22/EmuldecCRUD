
package com.emuldec.emuldeccrud;

import com.emuldec.emuldeccrud.config.HibernateUtil;
import com.emuldec.emuldeccrud.model.Proveedor;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

public class ProveedorDAO {

    // GUARDAR PROVEEDOR
    public void guardar(Proveedor proveedor) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction transaccion = session.beginTransaction();

            try {
                session.persist(proveedor);
                transaccion.commit();

            } catch (RuntimeException e) {
                if (transaccion.isActive()) {
                    transaccion.rollback();
                }
                throw e;
            }
        }
    }

    // LISTAR PROVEEDORES
    public List<Proveedor> listarTodos() {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                    "FROM Proveedor ORDER BY id",
                    Proveedor.class).list();
        }
    }

    // BUSCAR PROVEEDOR
    public Proveedor buscarPorId(Long id) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.get(Proveedor.class, id);
        }
    }

    // ACTUALIZAR PROVEEDOR
    public void actualizar(Proveedor proveedor) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction transaccion = session.beginTransaction();

            try {
                session.merge(proveedor);
                transaccion.commit();

            } catch (RuntimeException e) {
                if (transaccion.isActive()) {
                    transaccion.rollback();
                }
                throw e;
            }
        }
    }

    // ELIMINAR PROVEEDOR
    public void eliminar(Long id) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction transaccion = session.beginTransaction();

            try {
                Proveedor proveedor = session.get(
                        Proveedor.class, id);

                if (proveedor == null) {
                    throw new IllegalArgumentException(
                            "Proveedor no encontrado.");
                }

                session.remove(proveedor);
                transaccion.commit();

            } catch (RuntimeException e) {
                if (transaccion.isActive()) {
                    transaccion.rollback();
                }
                throw e;
            }
        }
    }
}
