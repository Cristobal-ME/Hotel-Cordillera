package cl.duoc.hotelcordillera.model;

public interface Ampliable {
    /** @return True si cama adicional fue seleccionada*/
    boolean isCamaAdicional();
    /** Establece el atributo camaAdicional como true.*/
    void setCamaAdicional(boolean camaAdicional);
}
