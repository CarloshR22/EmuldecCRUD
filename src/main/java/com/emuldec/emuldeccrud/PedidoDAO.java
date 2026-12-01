
package com.emuldec.emuldeccrud;

import com.emuldec.emuldeccrud.config.HibernateUtil;
import com.emuldec.emuldeccrud.model.Pedido;
import com.emuldec.emuldeccrud.model.DetallePedido;
import com.emuldec.emuldeccrud.model.Producto;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.LockMode;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class PedidoDAO {

    // GUARDAR PEDIDO
    public void guardar(Pedido pedido) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction tx = session.beginTransaction();

            try {

                validarPedido(pedido);

                ajustarStock(session, null, pedido);

                pedido.calcularTotal();

                session.persist(pedido);

                tx.commit();

            } catch (RuntimeException e) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw e;
            }
        }
    }

    // LISTAR TODOS LOS PEDIDOS
    public List<Pedido> listarTodos() {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                    "SELECT DISTINCT p FROM Pedido p "
                    + "JOIN FETCH p.cliente "
                    + "LEFT JOIN FETCH p.detalles d "
                    + "LEFT JOIN FETCH d.producto "
                    + "ORDER BY p.id",
                    Pedido.class).list();
        }
    }

    // BUSCAR PEDIDO POR ID
    public Pedido buscarPorId(Long id) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                    "SELECT DISTINCT p FROM Pedido p "
                    + "JOIN FETCH p.cliente "
                    + "LEFT JOIN FETCH p.detalles d "
                    + "LEFT JOIN FETCH d.producto "
                    + "WHERE p.id = :id",
                    Pedido.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }

    // ACTUALIZAR PEDIDO
    public void actualizar(Pedido pedido) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction tx = session.beginTransaction();

            try {

                validarPedido(pedido);

                Pedido anterior = session.get(
                        Pedido.class,
                        pedido.getId(),
                        LockMode.PESSIMISTIC_WRITE);

                if (anterior == null) {

                    throw new IllegalArgumentException(
                            "Pedido no encontrado.");
                }

                ajustarStock(session, anterior, pedido);

                pedido.calcularTotal();

                session.merge(pedido);

                tx.commit();

            } catch (RuntimeException e) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw e;
            }
        }
    }

    // ELIMINAR PEDIDO
    public void eliminar(Long id) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Transaction tx = session.beginTransaction();

            try {

                Pedido pedido = session.get(
                        Pedido.class,
                        id,
                        LockMode.PESSIMISTIC_WRITE);

                if (pedido == null) {

                    throw new IllegalArgumentException(
                            "Pedido no encontrado.");
                }

                ajustarStock(session, pedido, null);

                session.remove(pedido);

                tx.commit();

            } catch (RuntimeException e) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw e;
            }
        }
    }

    // VALIDAR PEDIDO
    private void validarPedido(Pedido pedido) {

        if (pedido.getCliente() == null) {

            throw new IllegalArgumentException(
                    "Seleccione un cliente.");
        }

        if (pedido.getFecha() == null) {

            throw new IllegalArgumentException(
                    "Ingrese una fecha.");
        }

        if (pedido.getEstado() == null
                || pedido.getEstado().isBlank()) {

            throw new IllegalArgumentException(
                    "Seleccione un estado.");
        }

        if (pedido.getDetalles().isEmpty()) {

            throw new IllegalArgumentException(
                    "Agregue al menos un producto.");
        }

        for (DetallePedido detalle : pedido.getDetalles()) {

            if (detalle.getProducto() == null
                    || detalle.getProducto().getId() == null
                    || detalle.getCantidad() <= 0
                    || !Double.isFinite(detalle.getPrecioUnitario())
                    || detalle.getPrecioUnitario() < 0) {

                throw new IllegalArgumentException(
                        "Los datos del producto no son validos.");
            }
        }
    }

    // CALCULAR CANTIDADES POR PRODUCTO
    private Map<Long, Integer> obtenerCantidades(
            Pedido pedido) {

        Map<Long, Integer> cantidades = new TreeMap<>();

        if (pedido == null
                || "Cancelado".equalsIgnoreCase(
                        pedido.getEstado())) {

            return cantidades;
        }

        for (DetallePedido detalle : pedido.getDetalles()) {

            Long id = detalle.getProducto().getId();

            cantidades.merge(
                    id,
                    detalle.getCantidad(),
                    Math::addExact);
        }

        return cantidades;
    }

    // AJUSTAR INVENTARIO
    private void ajustarStock(Session session,
            Pedido anterior, Pedido nuevo) {

        Map<Long, Integer> diferencias = new TreeMap<>();

        obtenerCantidades(anterior).forEach(
                (id, cantidad) ->
                        diferencias.merge(
                                id, cantidad, Math::addExact));

        obtenerCantidades(nuevo).forEach(
                (id, cantidad) ->
                        diferencias.merge(
                                id, -cantidad, Math::addExact));

        for (Map.Entry<Long, Integer> entrada
                : diferencias.entrySet()) {

            if (entrada.getValue() == 0) {
                continue;
            }

            Producto producto = session.get(
                    Producto.class,
                    entrada.getKey(),
                    LockMode.PESSIMISTIC_WRITE);

            if (producto == null) {

                throw new IllegalArgumentException(
                        "Producto no encontrado.");
            }

            int nuevoStock = Math.addExact(
                    producto.getCantidad(),
                    entrada.getValue());

            if (nuevoStock < 0) {

                throw new IllegalArgumentException(
                        "Stock insuficiente para: "
                        + producto.getNombre()
                        + ". Disponible: "
                        + producto.getCantidad());
            }

            producto.setCantidad(nuevoStock);
        }
    }

    // CONTAR PEDIDOS
    public long contarPedidos() {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                    "SELECT COUNT(p) FROM Pedido p",
                    Long.class).uniqueResult();
        }
    }

    // CONTAR PEDIDOS PENDIENTES
    public long contarPendientes() {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                    "SELECT COUNT(p) FROM Pedido p "
                    + "WHERE p.estado = :estado",
                    Long.class)
                    .setParameter("estado", "Pendiente")
                    .uniqueResult();
        }
    }

    // CALCULAR TOTAL DE PEDIDOS ENTREGADOS
    public double calcularTotalVentas() {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Double total = session.createQuery(
                    "SELECT SUM(p.total) FROM Pedido p "
                    + "WHERE p.estado = :estado",
                    Double.class)
                    .setParameter("estado", "Entregado")
                    .uniqueResult();

            return total == null ? 0.0 : total;
        }
    }
}
