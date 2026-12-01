
package com.emuldec.emuldeccrud;

import com.emuldec.emuldeccrud.config.HibernateUtil;
import com.emuldec.emuldeccrud.model.Cliente;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

public class ClienteDAO {

    // GUARDAR CLIENTE
    public void guardar(Cliente cliente) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction transaccion = session.beginTransaction();

            try {
                session.persist(cliente);
                transaccion.commit();

            } catch (RuntimeException e) {
                if (transaccion.isActive()) {
                    transaccion.rollback();
                }
                throw e;
            }
        }
    }

    // LISTAR CLIENTES
    public List<Cliente> listarTodos() {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                    "FROM Cliente ORDER BY id",
                    Cliente.class).list();
        }
    }

    // BUSCAR CLIENTE
    public Cliente buscarPorId(Long id) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.get(Cliente.class, id);
        }
    }

    // ACTUALIZAR CLIENTE
    public void actualizar(Cliente cliente) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction transaccion = session.beginTransaction();

            try {
                session.merge(cliente);
                transaccion.commit();

            } catch (RuntimeException e) {
                if (transaccion.isActive()) {
                    transaccion.rollback();
                }
                throw e;
            }
        }
    }

    // ELIMINAR CLIENTE
    public void eliminar(Long id) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction transaccion = session.beginTransaction();

            try {
                Cliente cliente = session.get(
                        Cliente.class, id);

                if (cliente == null) {
                    throw new IllegalArgumentException(
                            "Cliente no encontrado.");
                }

                session.remove(cliente);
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
