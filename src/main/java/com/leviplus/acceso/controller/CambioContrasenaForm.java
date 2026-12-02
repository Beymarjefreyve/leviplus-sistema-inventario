package com.leviplus.acceso.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CambioContrasenaForm {

    @NotBlank(message = "Escribe tu contraseña actual")
    @Size(max = 72, message = "Máximo 72 caracteres")
    private String contrasenaActual;

    @NotBlank(message = "Escribe la nueva contraseña")
    @Size(min = 8, max = 72, message = "Entre 8 y 72 caracteres")
    private String contrasenaNueva;

    @NotBlank(message = "Confirma la nueva contraseña")
    @Size(max = 72, message = "Máximo 72 caracteres")
    private String confirmacion;

    public String getContrasenaActual() {
        return contrasenaActual;
    }

    public void setContrasenaActual(String contrasenaActual) {
        this.contrasenaActual = contrasenaActual;
    }

    public String getContrasenaNueva() {
        return contrasenaNueva;
    }

    public void setContrasenaNueva(String contrasenaNueva) {
        this.contrasenaNueva = contrasenaNueva;
    }

    public String getConfirmacion() {
        return confirmacion;
    }

    public void setConfirmacion(String confirmacion) {
        this.confirmacion = confirmacion;
    }
}
