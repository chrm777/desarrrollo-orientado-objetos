package cl.locopepe.locopepe.model;


import java.util.Arrays;


public class PedidoPapas extends Pedido implements Preparable {

    public static final String tipos = "Papas fritas";
    public static final String[] tamanos = {"S", "M", "L", "XL"};  //tamaños pueden variar
    public static final String[] toppings = {"Sin topping", "Encebollado", "Carne Mechada", "Queso Cheddar, ",
                                            "Choclo con crema" , "Salsa Tartara" , "Salsa BBQ" , "Salsa Especial"};   //despues le agregamos toppings!


    private static final int[] precios_tamanos = {900, 1500, 2100, 2900};  // precios nuevos
    private static final int[] precios_toppings = {0, 600, 1200, 800, 1000, 500, 500, 10000};


    private String tamano;

    private String topping;

    public PedidoPapas(String codigo, Cliente cliente, int cantidad, String tamano, String topping) {
        super(codigo, cliente, cantidad);
        setTamano(tamano);
        setTopping(topping);
    }
    public String getTamano() {
        return tamano;
    }
    public void setTamano(String tamano) {

        if (!Arrays.asList(tamanos).contains(tamano)) {
            throw new IllegalArgumentException("Seleccione un tamaño valido ");
        }
        this.tamano = tamano;
    }
    public String getTopping() {
        return topping;
    }
    public void setTopping(String topping) {
        if (!Arrays.asList(toppings).contains(topping)) {
            throw new IllegalArgumentException("Seleccione un topping valido ");
        }
        this.topping = topping;

    }
    @Override

    public String getTipo() {
        return tipos;
    }

    @Override

    public int calcularValor() {

        int base = precios_tamanos[Arrays.asList(tamanos).indexOf(tamano)];

        int extra = precios_toppings[Arrays.asList(toppings).indexOf(topping)];

        return (base + extra) * getCantidad();

    }


    public int tiempoPreparacionMin() {
        return 5 + Arrays.asList(tamanos).indexOf(tamano) * 2;
    }


}
