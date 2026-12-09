package cl.duoc.hotelcordillera.model;

import java.time.LocalDate;

public class ReservaFamiliar extends Reserva implements Ampliable{
    // ===============================================
    // ATRIBUTOS
    // ===============================================
    public static final String TIPO = "Familiar";
    public static final double COSTO_BASE = 75000;

    private boolean camaAdicional;

    // ===============================================
    // CONSTRUCTOR
    // ===============================================
    public ReservaFamiliar (String codigo, Huesped huesped, EstadoReserva estado, LocalDate fechaIngreso, LocalDate fechaSalida,
                            int cantidadHuesped, int numeroHabitacion, int cantidadCamas, boolean camaAdicional) {
        super(codigo, huesped, estado, fechaIngreso, fechaSalida, cantidadHuesped, numeroHabitacion, cantidadCamas);
        this.camaAdicional = camaAdicional;
    }

    // ===============================================
    // SETTERS
    // ===============================================
    @Override
    public void setCamaAdicional(boolean camaAdicional) {this.camaAdicional = camaAdicional;}

    // ===============================================
    // GETTERS
    // ===============================================
    @Override public boolean isCamaAdicional() {return camaAdicional;}
    @Override public String getTipo() {return TIPO;}

    // ===============================================
    // MÉTODOS DE CALCULO
    // ===============================================
    /**
     * Calcula el costo total de una reserva de tipo Familiar.
     *
     * <p>
     * El cálculo se basa en una tarifa base de
     * <strong>$75.000</strong> por noche,
     * multiplicada por la cantidad de noches reservadas.
     * <p>
     * Si la reserva supera los 3 huespedes o se habilita una cama
     * adicional, se aplican los cargos correspondientes.
     *
     * @return Costo total de reserva Familiar
     */
    @Override
    public double calcularCostoReserva() {
        int noches = this.cantidadNoches();
        double costo = COSTO_BASE * noches;
        if (this.getCantidadHuesped() > 3) {
            costo+= (((this.getCantidadHuesped() - 3) * 10_000) * noches);
        }
        if (this.isCamaAdicional()) {
            costo+= (8000 * noches);
        }
        return costo;
    }
}
