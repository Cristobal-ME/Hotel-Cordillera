package cl.duoc.hotelcordillera.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public abstract class Reserva {
    // ===============================================
    // ATRIBUTOS
    // ===============================================
    private int id;
    private Huesped huesped;
    private String codigo;
    private LocalDate fechaIngreso;
    private LocalDate fechaSalida;
    private int cantidadHuesped;
    private int numeroHabitacion;
    private int cantidadCamas;

    // ===============================================
    // CONSTRUCTORES
    // ===============================================
    public Reserva (String codigo, Huesped huesped, LocalDate fechaIngreso, LocalDate fechaSalida,
                    int cantidadHuesped, int numeroHabitacion, int cantidadCamas) {
        setCodigo(codigo);
        this.huesped = huesped;
        setFechaIngreso(fechaIngreso);
        setFechaSalida(fechaSalida);
        setCantidadHuesped(cantidadHuesped);
        setNumeroHabitacion(numeroHabitacion);
        setCantidadCamas(cantidadCamas);
    }

    // ===============================================
    // GETTERS
    // ===============================================
    public String getCodigo () {return codigo;}
    public LocalDate getFechaIngreso() {return fechaIngreso;}
    public LocalDate getFechaSalida() {return fechaSalida;}
    public int getCantidadHuesped() {return cantidadHuesped;}
    public int getNumeroHabitacion() {return numeroHabitacion;}
    public int getCantidadCamas() {return cantidadCamas;}
    public Huesped getHuesped() {return huesped;}
    public int getId() {return id;}

    // ===============================================
    // SETTERS
    // ===============================================
    public void setCodigo (String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo no puede estar vacio.");
        }
        this.codigo = codigo.trim();
    }
    public void setFechaIngreso (LocalDate fechaIngreso) {
        if (fechaIngreso == null) {
            throw new IllegalArgumentException("Se debe ingresar una fecha de ingreso");
        }
        this.fechaIngreso = fechaIngreso;
    }
    public void setFechaSalida (LocalDate fechaSalida) {
        if (fechaSalida == null) {
            throw new IllegalArgumentException("Se debe ingresar una fecha de salida.");
        }
        this.fechaSalida = fechaSalida;
    }
    public void setCantidadHuesped (int cantidadHuesped) {
        if (cantidadHuesped < 1) {
            throw new IllegalArgumentException("La cantidad de huespedes no puede ser negativa.");
        }
        this.cantidadHuesped = cantidadHuesped;
    }
    public void setNumeroHabitacion (int numeroHabitacion) {
        if (numeroHabitacion < 0) {
            throw new IllegalArgumentException("El numero de habitacion no puede ser negativo.");
        }
        this.numeroHabitacion = numeroHabitacion;
    }
    public void setCantidadCamas (int cantidadCamas) {
        if (cantidadCamas < 0) {
            throw new IllegalArgumentException("La cantidad de camas no puede ser negativa.");
        }
        this.cantidadCamas = cantidadCamas;
    }
    public void setId(int id) {this.id = id;}
    public void setHuesped(Huesped huesped) {this.huesped = huesped;}
    // ===============================================
    // MÉTODOS PARA IMPLEMENTAR
    // ===============================================
    /** @return Tipo de reserva: "Familiar" o "Individual" */
    public abstract String getTipo();
    /** @return Costo total del tipo de reserva*/
    public abstract double calcularCostoReserva();

    // ===============================================
    // MÉTODOS AUXILIARES
    // ===============================================
    /**
     * Calcula la cantidad de noches, basandose en
     * la fecha de inicio y de salida de la reserva.
     * @return El numero de noches
     */
    public int cantidadNoches() {
        long noches = ChronoUnit.DAYS.between(this.getFechaIngreso(), this.getFechaSalida());
        return (int) noches;
    }
}
