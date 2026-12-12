package cl.locopepe.locopepe.model;

import java.util.Arrays;



public class PedidoPromocion extends Pedido implements Preparable {


    public static final String tipo = "Promocion ";

    public static final String[] PROMOS = {"Combo Individual", "Combo Parejas", "Combo Familiar" , "Combo Definitivo"};   // nomrbes combos


    private String nombre;

    private int descuentoPct;

    public PedidoPromocion(String codigo, Cliente cliente, int cantidad, String nombre, int descuentoPct) {
        super(codigo, cliente, cantidad);
        setNombre(nombre);
        setDescuentoPct(descuentoPct);
    }

    public static int descuentoDe(String nombre) {

        return switch (nombre) {
            case "Combo 1" -> 1500;
            case "Combo 2" -> 2000;
            default -> 0;
        };

    }

    public String getNombre() {

        return nombre;
    }

    public void setNombre(String nombre) {

        if (!Arrays.asList(PROMOS).contains(nombre)) {
            throw new IllegalArgumentException("Seleccione una promocion valida ");
        }
        this.nombre = nombre;
    }

    public int getDescuentoPct() {

        return descuentoPct;
    }

    public void setDescuentoPct(int descuentoPct) {
        if (descuentoPct < 10 || descuentoPct > 30) {
            throw new IllegalArgumentException("El descuento debe estar entre 10 y 30 % ");
        }

        this.descuentoPct = descuentoPct;
    }

    private int precioLista() {

        return switch (nombre) {
            case "Combo Individual" -> 2200;
            case "Combo Parejas" -> 2990;
            case "Combo Familiar" -> 3990;
            case "Combo Definitivo" -> 5990;

            default -> 0;
        };

    }

    @Override
    public String getTipo() {

        return tipo;
    }

    @Override
    public int calcularValor() {

        return precioLista() * getCantidad() * (100 - descuentoPct) / 100;
    }

    @Override
    public int tiempoPreparacionMin() {


        return 5; // 15minutos
    }
}
