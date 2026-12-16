package org.example.motosur.model;

// estados permitidos para un vehículo dentro del taller
public enum EstadoVehiculo {

    RECIBIDO,
    EN_REPARACION,
    LISTO,
    ENTREGADO;

    // obtiene el siguiente estado del vehículo.
    public EstadoVehiculo siguienteEstado() {

        if (this == ENTREGADO) {
            throw new IllegalStateException(
                    "El vehículo ya fue entregado y no puede avanzar de estado."
            );
        }

        return values()[ordinal() + 1];
    }

    // indica si el vehículo puede avanzar al siguiente estado.
    public boolean puedeAvanzar() {
        return this != ENTREGADO;
    }
}

