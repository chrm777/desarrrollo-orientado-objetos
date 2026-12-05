package cl.locopepe.locopepe.model;




public class PedidoPromocion extends Pedido implements Preparable {
    public static final String TIPO = "Promocion";

    private static final int PRECIO_BASE = 1;   //sdaksbd

    private String nombre;
    private int descuentoPct;

    public PedidoPromocion(String codigo, Cliente cliente, int cantidad, String nombre, int descuentoPct) {
        super(codigo, cliente, cantidad);
        setNombre(nombre);
        setDescuentoPct(descuentoPct);
    }


    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la promocion no puede estar vacio.");
        }
        this.nombre = nombre.trim();
    }

    public int getDescuentoPct() {
        return descuentoPct;
    }

    public void setDescuentoPct(int descuentoPct) {
        if (descuentoPct < 5 || descuentoPct > 50) {
            throw new IllegalArgumentException("El descuento debe estar entre 5 y 50 %.");
        }
        this.descuentoPct = descuentoPct;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularValor() {
        return PRECIO_BASE * getCantidad() * (100 - descuentoPct) / 100;
    }

    @Override
    public int tiempoPreparacionMin()

    {
        return 15;  //15 minutos para todo? yeah

    }


}

