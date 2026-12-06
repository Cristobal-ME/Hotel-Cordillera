package cl.duoc.hotelcordillera.model;

import java.time.LocalDate;

public class ReservaIndividual extends Reserva{
    // ===============================================
    // ATRIBUTOS
    // ===============================================
    public static final String TIPO = "Individual";
    public static final double COSTO_BASE = 45000;

    private String tipoCama;

    // ===============================================
    // CONSTRUCTOR
    // ===============================================
    public ReservaIndividual(String codigo, LocalDate fechaIngreso, LocalDate fechaSalida,
                             int cantidadHuesped, int numeroHabitacion, int cantidadCamas, String tipoCama) {
        super(codigo, fechaIngreso, fechaSalida, cantidadHuesped, numeroHabitacion, cantidadCamas);
        setTipoCama(tipoCama);
    }

    // ===============================================
    // GETTERS
    // ===============================================
    public String getTipoCama() {return tipoCama;}
    @Override
    public String getTipo() {return TIPO;}

    // ===============================================
    // SETTERS
    // ===============================================
    public void setTipoCama(String tipoCama) {
        if (tipoCama == null || tipoCama.trim().isEmpty()) {
            throw new IllegalArgumentException("Se debe ingresar un tipo de cama: 'Individual' o 'Matrimonial'");
        }
        this.tipoCama = tipoCama;
    }

    // ===============================================
    // MÉTODOS DE CALCULO
    // ===============================================
    /**
     * Calcula el costo total de una reserva de tipo Individual.
     *
     * <p>
     * El cálculo se basa en una tarifa base de
     * <strong>$40.000</strong> por noche,
     * multiplicada por la cantidad de noches reservadas.
     * <p>
     * Si la reserva tiene seleccionada el tipo de cama
     * matrimonial, se aplica un recargo correspondiente.
     *
     * @return Costo total de reserva Individual
     */
    @Override
    public double calcularCostoReserva() {
        int noches = this.cantidadNoches();
        double costo = COSTO_BASE * noches;
        if (this.getTipoCama().equals("Matrimonial")) {
            costo += (10000 * noches);
        }
        return costo;
    }
}
