package cl.locopepe.locopepe.model;

public class Cliente {



    private final String rut;
    private String nombre;
    
    public Cliente(String rut, String nombre) {
        if (rut == null || !rut.trim().matches("\\d{7,8}")) {  //esto igual se puede cambiar a con el digito veri

            throw new IllegalArgumentException("El RUT debe tener el formato 12345678, sin digito el verificador");
        }

        this.rut = rut.trim().toUpperCase();
        setNombre(nombre);
    }
    public String getRut() {
        return rut;

    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacio.");
        }
        this.nombre = nombre.trim();
    }


    @Override

    public String toString()
    {
        return nombre + " (" + rut + ")";
    }

}
