package cl.duoc.hotelcordillera.model;

import java.time.LocalDate;

public class ReservaIndividual extends Reserva{
    // ===============================================
    // ATRIBUTOS
    // ===============================================
    public static final String TIPO = "Individual";
    public static final double COSTO_BASE = 45000;

    private TipoCama tipoCama;

    // ===============================================
    // CONSTRUCTOR
    // ===============================================
    public ReservaIndividual(String codigo, Huesped huesped, EstadoReserva estado, LocalDate fechaIngreso, LocalDate fechaSalida,
                             int cantidadHuesped, int numeroHabitacion, int cantidadCamas, TipoCama tipoCama) {
        super(codigo, huesped, estado, fechaIngreso, fechaSalida, cantidadHuesped, numeroHabitacion, cantidadCamas);
        setTipoCama(tipoCama);
    }

    // ===============================================
    // GETTERS
    // ===============================================
    public TipoCama getTipoCama() {return tipoCama;}
    @Override
    public String getTipo() {return TIPO;}

    // ===============================================
    // SETTERS
    // ===============================================
    public void setTipoCama(TipoCama tipoCama) {
        if (tipoCama == null ) {
            throw new IllegalArgumentException("Se debe ingresar un tipo de cama");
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
        if (this.getTipoCama().name().equals("MATRIMONIAL")) {
            costo += (10000 * noches);
        }
        return costo;
    }
}
