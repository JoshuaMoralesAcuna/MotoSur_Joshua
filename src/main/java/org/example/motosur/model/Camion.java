
package org.example.motosur.model;

// representa un camión atendido en MotorSur
public class Camion extends Vehiculo {

    // constantes de costos y limites
    private static final double COSTO_BASE = 80000;
    private static final double COSTO_POR_EJE = 15000;

    private static final double CAPACIDAD_MAXIMA = 45;
    private static final int EJES_MINIMOS = 2;
    private static final int EJES_MAXIMOS = 9;

    // atributos propios del camion
    private double capacidadCarga;
    private int cantidadEjes;

    // constructor
    public Camion(
            String patente,
            String marca,
            String modelo,
            int anioFabricacion,
            long kilometraje,
            double capacidadCarga,
            int cantidadEjes) {

        super(
                patente,
                marca,
                modelo,
                anioFabricacion,
                kilometraje,
                "(?:[A-Z]{4}[0-9]{2}|[A-Z]{2}[0-9]{4})"
        );

        setCapacidadCarga(capacidadCarga);
        setCantidadEjes(cantidadEjes);
    }

    // obtiene la capacidad de carga
    public double getCapacidadCarga() {
        return capacidadCarga;
    }

    // modifica la capacidad de carga
    public void setCapacidadCarga(double capacidadCarga) {
        if (!Double.isFinite(capacidadCarga)
                || capacidadCarga <= 0
                || capacidadCarga > CAPACIDAD_MAXIMA) {

            throw new IllegalArgumentException(
                    "La capacidad de carga debe ser mayor a 0 y no superar 45 toneladas."
            );
        }

        this.capacidadCarga = capacidadCarga;
    }

    // obtiene la cantidad de ejes
    public int getCantidadEjes() {
        return cantidadEjes;
    }

    // modifica la cantidad de ejes
    public void setCantidadEjes(int cantidadEjes) {
        if (cantidadEjes < EJES_MINIMOS
                || cantidadEjes > EJES_MAXIMOS) {

            throw new IllegalArgumentException(
                    "Un camión debe tener entre 2 y 9 ejes."
            );
        }

        this.cantidadEjes = cantidadEjes;
    }

    // calcula el costo base según la cantidad de ejes
    @Override
    public double calcularCostoBase() {
        return COSTO_BASE + (cantidadEjes * COSTO_POR_EJE);
    }

    // identifica el tipo de vehículo
    @Override
    public String getTipo() {
        return "Camión";
    }
}

