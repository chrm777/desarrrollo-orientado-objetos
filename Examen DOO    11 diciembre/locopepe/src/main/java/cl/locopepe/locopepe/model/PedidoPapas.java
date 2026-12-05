package cl.locopepe.locopepe.model;


import java.util.Arrays;


public class PedidoPapas extends Pedido implements Preparable {

    public static final String TIPO = "Papas fritas";
    public static final String[] TAMANOS = {"S", "M", "L", "XL"};  //tamaños pueden variar
    public static final String[] TOPPINGS = {"Sin topping", "x", "x", "x"};   //despues le agregamos toppings!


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

        if (!Arrays.asList(TAMANOS).contains(tamano)) {
            throw new IllegalArgumentException("Seleccione un tamaño valido.");
        }
        this.tamano = tamano;
    }
    public String getTopping() {
        return topping;
    }
    public void setTopping(String topping) {
        if (!Arrays.asList(TOPPINGS).contains(topping)) {
            throw new IllegalArgumentException("Seleccione un topping valido.");
        }
        this.topping = topping;
    }
    @Override
    public String getTipo() {
        return TIPO;
    }
    @Override
    public int calcularValor() {
        int base = switch (tamano) {
            case "S" -> 0;  //despues ponemos valores reales
            case "M" -> 0;
            case "L" -> 0;
            default -> 0;
        };
        int extra = topping.equals(TOPPINGS[0]) ? 0 : 800;   //aqui igual despues le ponemos
                                                               //valores reales y eso
        return (base + extra) * getCantidad();
    }
    @Override

    public int tiempoPreparacionMin() {
        return 5 + Arrays.asList(TAMANOS).indexOf(tamano) * 2;
    }
}
