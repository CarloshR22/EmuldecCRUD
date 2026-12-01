
package com.emuldec.emuldeccrud.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, length = 30)
    private String estado;

    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(nullable = false)
    private double total = 0.0;

    @OneToMany(
            mappedBy = "pedido",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<DetallePedido> detalles = new ArrayList<>();

    // CONSTRUCTOR VACIO
    public Pedido() {
    }

    // CONSTRUCTOR ORIGINAL
    public Pedido(LocalDate fecha, String estado,
            Cliente cliente) {

        this.fecha = fecha;
        this.estado = estado;
        this.cliente = cliente;
    }

    // AGREGAR PRODUCTO AL PEDIDO
    public void agregarDetalle(DetallePedido detalle) {

        detalles.add(detalle);
        detalle.setPedido(this);

        calcularTotal();
    }

    // ELIMINAR DETALLE
    public void eliminarDetalle(DetallePedido detalle) {

        detalles.remove(detalle);
        detalle.setPedido(null);

        calcularTotal();
    }

    // CALCULAR TOTAL DEL PEDIDO
    public void calcularTotal() {

        total = 0.0;

        for (DetallePedido detalle : detalles) {

            total += detalle.getSubtotal();
        }
    }

    // CALCULAR TOTAL ANTES DE GUARDAR
    @PrePersist
    @PreUpdate
    public void actualizarTotal() {

        calcularTotal();
    }

    // GETTERS Y SETTERS

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public double getTotal() {
        return total;
    }

    public List<DetallePedido> getDetalles() {
        return detalles;
    }

    @Override
    public String toString() {
        return "Pedido #" + id;
    }
}
