
package org.example.motosur.model;

// representa una motocicleta atendida en MotorSur
public class Motocicleta extends Vehiculo {

    // tipos de uso permitidos
    public enum Uso {
        URBANA,
        DEPORTIVA,
        TODOTERRENO
    }

    // constantes de costos
    private static final double COSTO_BASE = 28000;
    private static final double RECARGO_CILINDRADA = 7000;
    private static final int CILINDRADA_LIMITE = 250;

    // atributos propios de la motocicleta
    private int cilindrada;
    private Uso uso;

    // constructor
    public Motocicleta(
            String patente,
            String marca,
            String modelo,
            int anioFabricacion,
            long kilometraje,
            int cilindrada,
            Uso uso) {

        super(
                patente,
                marca,
                modelo,
                anioFabricacion,
                kilometraje,
                "[A-Z]{3}[0-9]{2}"
        );

        setCilindrada(cilindrada);
        setUso(uso);
    }

    // obtiene la cilindrada
    public int getCilindrada() {
        return cilindrada;
    }

    // modifica la cilindrada
    public void setCilindrada(int cilindrada) {
        if (cilindrada < 50 || cilindrada > 2000) {
            throw new IllegalArgumentException(
                    "La cilindrada debe estar entre 50 y 2000 cc."
            );
        }

        this.cilindrada = cilindrada;
    }

    // obtiene el tipo de uso
    public Uso getUso() {
        return uso;
    }

    // modifica el tipo de uso
    public void setUso(Uso uso) {
        if (uso == null) {
            throw new IllegalArgumentException(
                    "El tipo de uso es obligatorio."
            );
        }

        this.uso = uso;
    }

    // calcula el costo base según la cilindrada
    @Override
    public double calcularCostoBase() {

        double costo = COSTO_BASE;

        if (cilindrada > CILINDRADA_LIMITE) {
            costo += RECARGO_CILINDRADA;
        }

        return costo;
    }

    // identifica el tipo de vehículo
    @Override
    public String getTipo() {
        return "Motocicleta";
    }
}

