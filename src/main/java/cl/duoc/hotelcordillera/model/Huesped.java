package cl.duoc.hotelcordillera.model;

public class Huesped {
    // ===============================================
    // ATRIBUTOS
    // ===============================================
    private int id;
    private String rut;
    private String nombre;
    private String telefono;
    private String correo;

    // ===============================================
    // CONSTRUCTOR
    // ===============================================
    public Huesped (String rut, String nombre, String telefono, String correo) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
    }

    // ===============================================
    // GETTER
    // ===============================================
    public String getRut() {return rut;}
    public String getNombre() {return nombre;}
    public String getTelefono() {return telefono;}
    public String getCorreo() {return correo;}
    public int getId() {return id;}

    // ===============================================
    // SETTER
    // ===============================================
    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("Se debe ingresar un RUT.");
        }
        this.rut = rut;
    }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Se debe ingresar el nombre asociado al huesped.");
        }
        this.nombre = nombre;
    }
    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("Se debe ingresar un numero de telefono.");
        }
        this.telefono = telefono;
    }
    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("Se debe ingresar un correo electronico.");
        }
        this.correo = correo;
    }
    public void setId(int id) {this.id = id;}
}
