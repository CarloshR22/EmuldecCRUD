
package com.emuldec.emuldeccrud;

import com.emuldec.emuldeccrud.config.HibernateUtil;
import com.emuldec.emuldeccrud.model.Categoria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

public class CategoriaDAO {

    // CREAR CATEGORIA
    public void guardar(Categoria categoria) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction transaccion = session.beginTransaction();

            try {
                session.persist(categoria);
                transaccion.commit();

            } catch (RuntimeException e) {
                if (transaccion.isActive()) {
                    transaccion.rollback();
                }
                throw e;
            }
        }
    }

    // LISTAR CATEGORIAS
    public List<Categoria> listarTodos() {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                    "FROM Categoria ORDER BY id",
                    Categoria.class).list();
        }
    }

    // BUSCAR CATEGORIA
    public Categoria buscarPorId(Long id) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.get(Categoria.class, id);
        }
    }

    // ACTUALIZAR CATEGORIA
    public void actualizar(Categoria categoria) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction transaccion = session.beginTransaction();

            try {
                session.merge(categoria);
                transaccion.commit();

            } catch (RuntimeException e) {
                if (transaccion.isActive()) {
                    transaccion.rollback();
                }
                throw e;
            }
        }
    }

    // ELIMINAR CATEGORIA
    public void eliminar(Long id) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction transaccion = session.beginTransaction();

            try {
                Categoria categoria = session.get(
                        Categoria.class, id);

                if (categoria == null) {
                    throw new IllegalArgumentException(
                            "Categoria no encontrada.");
                }

                session.remove(categoria);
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
