package cl.locopepe.locopepe.model;

import java.util.Arrays;


public abstract class Pedido {

    public static final String[] ESTADOS = {"Recibido ", "En preparación", "Entregado", "Cancelado"};
    private final String codigo;

    private Cliente cliente;
    private String estado = ESTADOS[0];

    private int cantidad;

    protected Pedido(String codigo, Cliente cliente, int cantidad) {

        if (codigo == null || !codigo.matches("\\d{3}")) {   //puede ser otro tipo de codigo
            throw new IllegalArgumentException("El código debe tener el formato 001, con 3 digitos");
        }
        this.codigo = codigo;

        setCliente(cliente);
        setCantidad(cantidad);

    }

    public String getCodigo() {

        return codigo;
    }

    public Cliente getCliente() {

        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe indicar un cliente ");
        }
        this.cliente = cliente;
    }
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        if (!Arrays.asList(ESTADOS).contains(estado)) {
            throw new IllegalArgumentException("Seleccione un estado valido ");
        }
        this.estado = estado;
    }
    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 1 || cantidad > 5) {
            throw new IllegalArgumentException("La cantidad debe estar entre 1 y 5 ");
        }
        this.cantidad = cantidad;
    }
    public abstract String getTipo();

    public abstract int calcularValor();
}
