package cl.locopepe.locopepe.model;


import java.util.Arrays;

public class PedidoBebida extends Pedido {

    public static final String TIPO = "Bebida";

    public static final Integer[] VOLUMENES = {450, 700, 1000};


    private int volumenMl;

    private boolean conHielo;

    public PedidoBebida(String codigo, Cliente cliente, int cantidad, int volumenMl, boolean conHielo) {

        super(codigo, cliente, cantidad);
        setVolumenMl(volumenMl);
        this.conHielo = conHielo;
    }

    public int getVolumenMl() {
        return volumenMl;
    }

    public void setVolumenMl(int volumenMl) {

        if (!Arrays.asList(VOLUMENES).contains(volumenMl)) {
            throw new IllegalArgumentException("Seleccione un volumen válido.");
        }

        this.volumenMl = volumenMl;

    }

    public boolean isConHielo() {
        return conHielo;
    }

    public void setConHielo(boolean conHielo) {    //lo del hielo se púede quitar
        this.conHielo = conHielo;
    }   //quitar huielodspes

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularValor() {
        return (volumenMl * getCantidad());  //despues valores reales
    }
}