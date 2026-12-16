
package org.example.motosur.model;

import java.time.Year;
import java.util.Objects;
import java.util.regex.Pattern;

// clase abstracta que representa las características comunes
// de todos los vehículos registrados en MotorSur
public abstract class Vehiculo implements Calculable {

    // atributos comunes
    private final String patente;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private long kilometraje;

    // relación con el propietario
    private Propietario propietario;

    // Todo vehículo comienza en estado RECIBIDO.
    private EstadoVehiculo estado;

    // constructor protegido para las clases hijas
    protected Vehiculo(
            String patente,
            String marca,
            String modelo,
            int anioFabricacion,
            long kilometraje,
            String patronPatente) {

        if (patente == null || patente.isBlank()) {
            throw new IllegalArgumentException(
                    "La patente es obligatoria."
            );
        }

        String patenteNormalizada = patente.trim().toUpperCase();

        if (!Pattern.matches(patronPatente, patenteNormalizada)) {
            throw new IllegalArgumentException(
                    "El formato de la patente no es válido."
            );
        }

        this.patente = patenteNormalizada;
        setMarca(marca);
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setKilometraje(kilometraje);

        this.estado = EstadoVehiculo.RECIBIDO;
    }

    // obtiene la patente del vehículo
    public String getPatente() {
        return patente;
    }

    // bbtiene la marca
    public String getMarca() {
        return marca;
    }

    // modifica la marca
    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException(
                    "La marca es obligatoria."
            );
        }

        this.marca = marca.trim();
    }

    // obtiene el modelo
    public String getModelo() {
        return modelo;
    }

    // modifica el modelo
    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException(
                    "El modelo es obligatorio."
            );
        }

        this.modelo = modelo.trim();
    }

    // obtiene el año de fabricación
    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    // modifica el año de fabricación
    public void setAnioFabricacion(int anioFabricacion) {
        int anioActual = Year.now().getValue();

        if (anioFabricacion < 1980 || anioFabricacion > anioActual) {
            throw new IllegalArgumentException(
                    "El año debe estar entre 1980 y " + anioActual + "."
            );
        }

        this.anioFabricacion = anioFabricacion;
    }

    // obtiene el kilometraje
    public long getKilometraje() {
        return kilometraje;
    }

    // modifica el kilometraje
    public void setKilometraje(long kilometraje) {
        if (kilometraje < 0) {
            throw new IllegalArgumentException(
                    "El kilometraje no puede ser negativo."
            );
        }

        this.kilometraje = kilometraje;
    }

    // obtiene el propietario asociado
    public Propietario getPropietario() {
        return propietario;
    }

    // asocia un propietario al vehículo
    public void asignarPropietario(Propietario propietario) {
        this.propietario = Objects.requireNonNull(
                propietario,
                "El propietario es obligatorio."
        );
    }

    // desvincula el propietario si corresponde
    void quitarPropietario(Propietario propietario) {
        if (this.propietario == propietario) {
            this.propietario = null;
        }
    }


    // obtiene el estado actual
    public EstadoVehiculo getEstado() {
        return estado;
    }

    // avanza al siguiente estado
    public void avanzarEstado() {
        this.estado = estado.siguienteEstado();
    }

    // indica el tipo específico de vehículo
    public abstract String getTipo();
}

