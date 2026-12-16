
package org.example.motosur.repository;

import org.example.motosur.model.Auto;
import org.example.motosur.model.Camion;
import org.example.motosur.model.EstadoVehiculo;
import org.example.motosur.model.Motocicleta;
import org.example.motosur.model.Propietario;
import org.example.motosur.model.Vehiculo;

import java.util.ArrayList;
import java.util.List;

// gestiona los vehículos y aplica las reglas del taller
public class GestorVehiculos {

    private static final int MAX_AUTOS = 10;
    private static final int MAX_MOTOCICLETAS = 6;
    private static final int MAX_CAMIONES = 3;

    private final List<Vehiculo> vehiculos;

    public GestorVehiculos() {
        this.vehiculos = new ArrayList<>();
    }

    // registra un vehículo si cumple las reglas del taller
    public void registrarVehiculo(Vehiculo vehiculo) {

        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo.");
        }

        if (vehiculo.getPropietario() == null) {
            throw new IllegalArgumentException("El vehículo debe tener un propietario.");
        }

        if (!vehiculo.getPropietario().puedeAgregarVehiculo()) {
            throw new IllegalStateException(
                    "El propietario ya tiene el máximo de 3 vehículos."
            );
        }

        if (buscarPorPatente(vehiculo.getPatente()) != null) {
            throw new IllegalStateException(
                    "Ya existe un vehículo con esa patente."
            );
        }

        if (!hayCupoDisponible(vehiculo)) {
            throw new IllegalStateException(
                    "Se alcanzó el máximo permitido de vehículos de este tipo."
            );
        }

        vehiculo.getPropietario().agregarVehiculo(vehiculo);
        vehiculos.add(vehiculo);
    }

    // comprueba si todavía existe espacio para ese tipo de vehículo
    private boolean hayCupoDisponible(Vehiculo nuevoVehiculo) {

        int cantidad = 0;

        for (Vehiculo vehiculo : vehiculos) {

            if (vehiculo.getEstado() == EstadoVehiculo.ENTREGADO) {
                continue;
            }

            if (nuevoVehiculo instanceof Auto && vehiculo instanceof Auto) {
                cantidad++;
            } else if (nuevoVehiculo instanceof Motocicleta
                    && vehiculo instanceof Motocicleta) {
                cantidad++;
            } else if (nuevoVehiculo instanceof Camion
                    && vehiculo instanceof Camion) {
                cantidad++;
            }
        }

        if (nuevoVehiculo instanceof Auto) {
            return cantidad < MAX_AUTOS;
        }

        if (nuevoVehiculo instanceof Motocicleta) {
            return cantidad < MAX_MOTOCICLETAS;
        }

        if (nuevoVehiculo instanceof Camion) {
            return cantidad < MAX_CAMIONES;
        }

        return false;
    }

    // busca un vehículo utilizando su patente
    public Vehiculo buscarPorPatente(String patente) {

        if (patente == null || patente.isBlank()) {
            return null;
        }

        for (Vehiculo vehiculo : vehiculos) {
            if (vehiculo.getPatente().equalsIgnoreCase(patente.trim())) {
                return vehiculo;
            }
        }

        return null;
    }

    // devuelve los vehículos registrados
    public List<Vehiculo> obtenerVehiculos() {
        return new ArrayList<>(vehiculos);
    }

    // calcula el costo final aplicando el descuento del propietario
    public double calcularCostoFinal(Vehiculo vehiculo) {

        double costo = vehiculo.calcularCostoBase();

        if (vehiculo.getPropietario().tieneDescuento()) {
            costo = costo * 0.90;
        }

        return costo;
    }


    // avanza el vehículo al siguiente estado
    public void avanzarEstado(Vehiculo vehiculo) {

        if (vehiculo == null || !vehiculos.contains(vehiculo)) {
            throw new IllegalArgumentException(
                    "El vehículo no está registrado."
            );
        }

        if (!vehiculo.getEstado().puedeAvanzar()) {
            throw new IllegalStateException(
                    "El vehículo ya fue entregado y no puede avanzar."
            );
        }

        vehiculo.avanzarEstado();
    }

    // elimina un vehículo si todavía no ha sido entregado
    public void eliminarVehiculo(Vehiculo vehiculo) {

        if (vehiculo == null || !vehiculos.contains(vehiculo)) {
            throw new IllegalArgumentException(
                    "El vehículo no está registrado."
            );
        }

        if (vehiculo.getEstado() == EstadoVehiculo.ENTREGADO) {
            throw new IllegalStateException(
                    "No se puede eliminar un vehículo entregado."
            );
        }

        vehiculos.remove(vehiculo);
        vehiculo.getPropietario().quitarVehiculo(vehiculo);
    }

}

