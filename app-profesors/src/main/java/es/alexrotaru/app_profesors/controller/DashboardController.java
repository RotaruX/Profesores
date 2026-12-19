package es.alexrotaru.app_profesors.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.alexrotaru.app_profesors.Profesor;
import es.alexrotaru.app_profesors.dto.DashboardResumenResponse;
import es.alexrotaru.app_profesors.repository.ExamenRepository;
import es.alexrotaru.app_profesors.repository.PreguntaRepository;
import es.alexrotaru.app_profesors.repository.ProfesorRepository;
import es.alexrotaru.app_profesors.repository.SugerenciaRepository;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final ExamenRepository examenRepository;
    private final PreguntaRepository preguntaRepository;
    private final SugerenciaRepository sugerenciaRepository;
    private final ProfesorRepository profesorRepository;

    public DashboardController(ExamenRepository examenRepository,
                               PreguntaRepository preguntaRepository,
                               SugerenciaRepository sugerenciaRepository,
                               ProfesorRepository profesorRepository) {
        this.examenRepository = examenRepository;
        this.preguntaRepository = preguntaRepository;
        this.sugerenciaRepository = sugerenciaRepository;
        this.profesorRepository = profesorRepository;
    }

    // Devuelve las metricas reales del profesor autenticado en una sola peticion
    @GetMapping("/resumen")
    public ResponseEntity<?> resumen(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("No hay sesión activa");
        }

        Profesor profesor = profesorRepository.findByCorreo(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Profesor no encontrado"));

        long totalExamenes = examenRepository.countByProfesorId(profesor.getId());
        long totalPreguntas = preguntaRepository.countByProfesorId(profesor.getId());
        long totalDocumentos = examenRepository.countByProfesorIdAndArchivoUrlIsNotNull(profesor.getId());
        long totalSugerencias = sugerenciaRepository.countByProfesorId(profesor.getId());

        DashboardResumenResponse respuesta = new DashboardResumenResponse(
                totalExamenes,
                totalPreguntas,
                totalDocumentos,
                totalSugerencias
        );

        return ResponseEntity.ok(respuesta);
    }
}
