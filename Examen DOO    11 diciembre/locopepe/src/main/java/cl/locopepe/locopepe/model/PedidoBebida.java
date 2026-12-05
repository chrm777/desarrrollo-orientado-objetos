package cl.locopepe.locopepe.model;



public class PedidoBebida extends Pedido {

    public static final String TIPO = "Bebida";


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
        if (volumenMl < 1 || volumenMl > 2) {
            throw new IllegalArgumentException("El volumen debe estar entre x y z ml."); //esto  se cambia dspues
        }
        this.volumenMl = volumenMl;
    }

    public boolean isConHielo() {
        return conHielo;
    }

    public void setConHielo(boolean conHielo) {    //lo del hielo se púede quitar
        this.conHielo = conHielo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularValor() {
        return volumenMl * ("  ") * getCantidad();  //despues valores reales
    }
}