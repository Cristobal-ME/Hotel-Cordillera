package cl.duoc.hotelcordillera.service;

import cl.duoc.hotelcordillera.dao.PersistenciaException;
import cl.duoc.hotelcordillera.model.Huesped;

public class HuespedService {
    // ===============================================
    // VALIDACIÓN GENERAL
    // ===============================================
    public void validarHuesped(Huesped huesped) {
        if (huesped == null) {
            throw new IllegalArgumentException("El huésped no puede ser nulo");
        }
        validarRut(huesped.getRut());
        validarNombreCompleto(huesped.getNombre());
        validarTelefono(huesped.getTelefono());
        validarCorreo(huesped.getCorreo());
    }
    // ===============================================
    // VALIDACIONES INDIVIDUALES
    // ===============================================
    /** Se valida que el RUT del huésped cumpla con el formato, incluya guíon
     * y que no incluya puntos*/
    private void validarRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("RUT inválido: No puede ser nulo ni estar vacío");
        }
        String formato = "^[0-9]{7,8}-[0-9kK]$";
        if (!rut.trim().matches(formato)) {
            throw new IllegalArgumentException("RUT inválido: Formato no aceptado");
        }
    }
    /** Se valida que el nombre del huésped tenga una cantidad
     * de caracteres de 3 a 100.*/
    private void validarNombreCompleto(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Nombre inválido: No puede ser nulo ni estar vacío");
        }
        if (nombre.trim().length() < 3 || nombre.trim().length() > 100) {
            throw new IllegalArgumentException("Nombre inválido: Debe tener entre 1 o 100 caracteres");
        }
    }
    /** Se valida que el telefono del huésped sea de 9 digitos númericos*/
    private void validarTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("Teléfono inválido: No puede ser nulo ni estar vacío");
        }
        String formato = "^[0-9]{9}$";
        if (!telefono.trim().matches(formato)) {
            throw new IllegalArgumentException("Teléfono inválido: Deben ser 9 dígitos numéricos");
        }
    }
    /** Se valida que el correo cumpla con el formato estandar*/
    private void validarCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("Correo inválido: No puede ser nulo ni esta vacío");
        }
        String formato = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!correo.trim().toLowerCase().matches(formato)) {
            throw new IllegalArgumentException("Correo inválido: Formato no aceptado");
        }
    }
}
