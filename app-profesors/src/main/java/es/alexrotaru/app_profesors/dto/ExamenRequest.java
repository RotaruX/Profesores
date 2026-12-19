package es.alexrotaru.app_profesors.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ExamenRequest {

    @NotBlank(message = "El curso es obligatorio.")
    @Size(max = 255, message = "El curso no puede superar los 255 caracteres.")
    private String curso;

    private LocalDate fecha;
    private List<Long> preguntaIds; // ids de las preguntas seleccionadas

    public ExamenRequest() {}

    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public List<Long> getPreguntaIds() { return preguntaIds; }
    public void setPreguntaIds(List<Long> preguntaIds) { this.preguntaIds = preguntaIds; }
}
