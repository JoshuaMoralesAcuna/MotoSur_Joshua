
package org.example.motosur.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// representa al propietario de uno o varios vehículos
public class Propietario {

    // cantidad máxima de vehículos permitidos por propietario
    public static final int MAX_VEHICULOS = 3;

    // atributos del propietario
    private final String rut;
    private String nombreCompleto;
    private String telefono;

    // relación uno a muchos con Vehiculo
    private final List<Vehiculo> vehiculos;

    // constructor
    public Propietario(
            String rut,
            String nombreCompleto,
            String telefono) {

        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException(
                    "El RUT es obligatorio."
            );
        }

        this.rut = rut.trim();
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);

        this.vehiculos = new ArrayList<>();
    }

    // oobtiene el RUT
    public String getRut() {
        return rut;
    }

    // obtiene el nombre completo
    public String getNombreCompleto() {
        return nombreCompleto;
    }

    // modifica el nombre
    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre completo es obligatorio."
            );
        }

        this.nombreCompleto = nombreCompleto.trim();
    }

    // obtiene el teléfono
    public String getTelefono() {
        return telefono;
    }

    // modifica el teléfono
    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.matches("[0-9]{9}")) {
            throw new IllegalArgumentException(
                    "El teléfono debe contener exactamente 9 dígitos."
            );
        }

        this.telefono = telefono;
    }

    // obtiene una lista no modificable de vehículos
    public List<Vehiculo> getVehiculos() {
        return Collections.unmodifiableList(vehiculos);
    }

    // obtiene la cantidad de vehículos asociados
    public int getCantidadVehiculos() {
        return vehiculos.size();
    }

    // comprueba si el propietario puede recibir otro vehículo
    public boolean puedeAgregarVehiculo() {
        return vehiculos.size() < MAX_VEHICULOS;
    }

    // agrega un vehículo al propietario
    public void agregarVehiculo(Vehiculo vehiculo) {

        if (vehiculo == null) {
            throw new IllegalArgumentException(
                    "El vehículo no puede ser nulo."
            );
        }

        if (!puedeAgregarVehiculo()) {
            throw new IllegalStateException(
                    "El propietario no puede tener más de 3 vehículos."
            );
        }

        if (vehiculos.contains(vehiculo)) {
            throw new IllegalArgumentException(
                    "El vehículo ya está asociado a este propietario."
            );
        }

        if (vehiculo.getPropietario() != null
                && vehiculo.getPropietario() != this) {
            throw new IllegalStateException(
                    "El vehículo ya pertenece a otro propietario."
            );
        }

        vehiculos.add(vehiculo);
        vehiculo.asignarPropietario(this);
    }

    // elimina un vehículo de la relación
    public void quitarVehiculo(Vehiculo vehiculo) {

        if (vehiculo == null) {
            throw new IllegalArgumentException(
                    "El vehículo no puede ser nulo."
            );
        }

        if (vehiculos.remove(vehiculo)) {
            // la asociación se actualizará desde el propietario
            vehiculo.quitarPropietario(this);
        }
    }

    // indica si corresponde aplicar el descuento del 10%
    public boolean tieneDescuento() {
        return vehiculos.size() >= 3;
    }
}

