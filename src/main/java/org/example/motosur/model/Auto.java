
package org.example.motosur.model;

// representa un automóvil atendido en MotorSur
public class Auto extends Vehiculo {

    // valores permitidos para el combustible
    public enum Combustible {
        BENCINA,
        DIESEL,
        ELECTRICO
    }

    // cnstantes de costos
    private static final double COSTO_BASE = 45000;
    private static final double RECARGO_DIESEL = 12000;
    private static final double DESCUENTO_ELECTRICO = 10000;

    // atributos propios del automóvil
    private int cantidadPuertas;
    private Combustible combustible;

    // constructor
    public Auto(
            String patente,
            String marca,
            String modelo,
            int anioFabricacion,
            long kilometraje,
            int cantidadPuertas,
            Combustible combustible) {

        super(
                patente,
                marca,
                modelo,
                anioFabricacion,
                kilometraje,
                "(?:[A-Z]{4}[0-9]{2}|[A-Z]{2}[0-9]{4})"
        );

        setCantidadPuertas(cantidadPuertas);
        setCombustible(combustible);
    }

    // bbtiene la cantidad de puertas
    public int getCantidadPuertas() {
        return cantidadPuertas;
    }

    // modifica la cantidad de puertas
    public void setCantidadPuertas(int cantidadPuertas) {
        if (cantidadPuertas < 2 || cantidadPuertas > 5) {
            throw new IllegalArgumentException(
                    "Un automóvil debe tener entre 2 y 5 puertas."
            );
        }

        this.cantidadPuertas = cantidadPuertas;
    }

    // obtiene el tipo de combustible
    public Combustible getCombustible() {
        return combustible;
    }

    // modifica el tipo de combustible
    public void setCombustible(Combustible combustible) {
        if (combustible == null) {
            throw new IllegalArgumentException(
                    "El combustible es obligatorio."
            );
        }

        this.combustible = combustible;
    }

    // calcula el costo base según el combustible
    @Override
    public double calcularCostoBase() {

        double costo = COSTO_BASE;

        switch (combustible) {
            case DIESEL:
                costo += RECARGO_DIESEL;
                break;

            case ELECTRICO:
                costo -= DESCUENTO_ELECTRICO;
                break;

            case BENCINA:
                break;
        }

        return costo;
    }

    // identifica el tipo de vehículo
    @Override
    public String getTipo() {
        return "Auto";
    }
}

