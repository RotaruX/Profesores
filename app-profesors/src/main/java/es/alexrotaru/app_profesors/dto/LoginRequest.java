package es.alexrotaru.app_profesors.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LoginRequest {

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "El correo no tiene un formato válido.")
    @Size(max = 255, message = "El correo es demasiado largo.")
    private String correo;

    @NotBlank(message = "La contraseña es obligatoria.")
    @Size(max = 100, message = "La contraseña es demasiado larga.")
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String correo, String password) {
        this.correo = correo;
        this.password = password;
    }

    public String getCorreo() { return this.correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getPassword() { return this.password; }
    public void setPassword(String password) { this.password = password; }
}
