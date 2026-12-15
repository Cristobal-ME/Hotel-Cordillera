package cl.duoc.hotelcordillera.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public abstract class Reserva {
    // ===============================================
    // ATRIBUTOS
    // ===============================================
    private Huesped huesped;
    private String codigo;
    private EstadoReserva estado = EstadoReserva.SOLICITADA;
    private LocalDate fechaIngreso;
    private LocalDate fechaSalida;
    private int cantidadHuesped;
    private int numeroHabitacion;
    private int cantidadCamas;

    // ===============================================
    // CONSTRUCTOR
    // ===============================================
    public Reserva (String codigo, Huesped huesped, LocalDate fechaIngreso, LocalDate fechaSalida,
                    int cantidadHuesped, int numeroHabitacion, int cantidadCamas) {
        setCodigo(codigo);
        setHuesped(huesped);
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
    public Huesped getHuesped() {return huesped;}
    public EstadoReserva getEstado() {return estado;}
    public LocalDate getFechaIngreso() {return fechaIngreso;}
    public LocalDate getFechaSalida() {return fechaSalida;}
    public int getCantidadHuesped() {return cantidadHuesped;}
    public int getNumeroHabitacion() {return numeroHabitacion;}
    public int getCantidadCamas() {return cantidadCamas;}

    // ===============================================
    // SETTERS
    // ===============================================
    public void setCodigo (String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo no puede estar vacio.");
        }
        this.codigo = codigo.trim();
    }
    public void setHuesped (Huesped huesped) {
        if (huesped == null) {
            throw new IllegalArgumentException("El huesped no puede estar vacio");
        }
        this.huesped = huesped;
    }
    public void setEstado(EstadoReserva estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede estar vacío");
        }

        this.estado = estado;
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
    public void cambiarEstado(EstadoReserva nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El estado no puede estar vacío");
        }
        switch (this.estado) {
            case SOLICITADA -> {
                if (nuevoEstado != EstadoReserva.CONFIRMADA) {
                    throw new IllegalArgumentException("Una reserva solicitada solo puede confirmarse");
                }
            }
            case CONFIRMADA -> {
                if (nuevoEstado != EstadoReserva.EN_CURSO) {
                    throw new IllegalArgumentException("Una reserva confirmada solo puede mantenerse en curso");
                }
            }
            case EN_CURSO -> {
                if (nuevoEstado != EstadoReserva.FINALIZADA) {
                    throw new IllegalArgumentException("Una reserva en curso solo puede finalizarse");
                }
            }
            case FINALIZADA -> {
                throw new IllegalArgumentException("Una reserva finalizada no puede cambiar de estado");
            }
        }
        this.estado = nuevoEstado;
    }
    /**
     * Calcula la cantidad de noches, basandose en
     * la fecha de inicio y de salida de la reserva.
     * @return El numero de noches
     */
    public int cantidadNoches() {
        long noches = ChronoUnit.DAYS.between(this.getFechaIngreso(), this.getFechaSalida());
        return (int) noches;
    }

    /** Calcula el costo total de una reserva y añade un descuento del 10%
     * a todas las reservas de un huésped que tenga 3 o más.*/
    public double calcularCostoFinal(int cantidadReservas) {
        double costoBase = calcularCostoReserva();

        if (cantidadReservas >= 3) {
            return costoBase * 0.90;
        }

        return costoBase;
    }
}
