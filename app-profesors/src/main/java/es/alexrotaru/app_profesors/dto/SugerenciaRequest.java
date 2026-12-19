package es.alexrotaru.app_profesors.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class SugerenciaRequest {

    @NotNull(message = "Debes seleccionar una pregunta.")
    private Long preguntaId;

    @NotBlank(message = "El texto de la sugerencia es obligatorio.")
    @Size(max = 1000, message = "La sugerencia no puede superar los 1000 caracteres.")
    private String texto;

    public SugerenciaRequest() {}

    public Long getPreguntaId() { return preguntaId; }
    public void setPreguntaId(Long preguntaId) { this.preguntaId = preguntaId; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
}
