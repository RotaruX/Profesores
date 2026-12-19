package es.alexrotaru.app_profesors.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PreguntaRequest {

    @NotBlank(message = "El enunciado de la pregunta es obligatorio.")
    @Size(max = 2000, message = "El enunciado no puede superar los 2000 caracteres.")
    private String texto;

    @Size(max = 255, message = "La asignatura no puede superar los 255 caracteres.")
    private String asignatura;

    @Size(max = 50, message = "La dificultad no puede superar los 50 caracteres.")
    private String dificultad;

    public PreguntaRequest() {}

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public String getAsignatura() { return asignatura; }
    public void setAsignatura(String asignatura) { this.asignatura = asignatura; }
    public String getDificultad() { return dificultad; }
    public void setDificultad(String dificultad) { this.dificultad = dificultad; }
}
