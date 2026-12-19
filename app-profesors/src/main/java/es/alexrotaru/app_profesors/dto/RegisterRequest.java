package es.alexrotaru.app_profesors.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.")
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios.")
    @Size(max = 150, message = "Los apellidos no pueden superar los 150 caracteres.")
    private String apellidos;

    @NotNull(message = "La fecha de nacimiento es obligatoria.")
    @Past(message = "La fecha de nacimiento debe ser anterior a hoy.")
    private LocalDate fechaNacimiento;

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "El correo no tiene un formato válido.")
    @Size(max = 255, message = "El correo es demasiado largo.")
    private String correo;

    @NotBlank(message = "El DNI es obligatorio.")
    @Size(max = 20, message = "El DNI no es válido.")
    private String dni;

    @NotBlank(message = "La asignatura es obligatoria.")
    @Size(max = 255, message = "La asignatura no puede superar los 255 caracteres.")
    private String asignatura;

    @NotBlank(message = "Los cursos son obligatorios.")
    @Size(max = 255, message = "Los cursos no pueden superar los 255 caracteres.")
    private String cursos;

    @NotBlank(message = "La contraseña es obligatoria.")
    @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres.")
    private String password;

    public RegisterRequest() {
    }

    public RegisterRequest(String nombre, String apellidos, LocalDate fechaNacimiento,
                           String correo, String dni, String asignatura, String cursos, String password) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.correo = correo;
        this.dni = dni;
        this.asignatura = asignatura;
        this.cursos = cursos;
        this.password = password;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getAsignatura() { return asignatura; }
    public void setAsignatura(String asignatura) { this.asignatura = asignatura; }

    public String getCursos() { return cursos; }
    public void setCursos(String cursos) { this.cursos = cursos; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
