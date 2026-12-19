package es.alexrotaru.app_profesors.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;

import es.alexrotaru.app_profesors.Examen;
import es.alexrotaru.app_profesors.Pregunta;
import es.alexrotaru.app_profesors.Profesor;
import es.alexrotaru.app_profesors.dto.ExamenDetalleResponse;
import es.alexrotaru.app_profesors.dto.ExamenRequest;
import es.alexrotaru.app_profesors.dto.ExamenResponse;
import es.alexrotaru.app_profesors.dto.PreguntaResponse;
import es.alexrotaru.app_profesors.dto.SubidaExamenResponse;
import es.alexrotaru.app_profesors.repository.ExamenRepository;
import es.alexrotaru.app_profesors.repository.PreguntaRepository;
import es.alexrotaru.app_profesors.repository.ProfesorRepository;
import es.alexrotaru.app_profesors.services.ExtraccionPreguntasService;
import es.alexrotaru.app_profesors.services.ValidacionArchivoService;

@RestController
@RequestMapping("/examenes")
public class ExamenController {

    private final ExamenRepository examenRepository;
    private final PreguntaRepository preguntaRepository;
    private final ProfesorRepository profesorRepository;
    private final ExtraccionPreguntasService extraccionPreguntasService;
    private final ValidacionArchivoService validacionArchivoService;

    @Value("${app.upload.dir.examenes}")
    private String uploadDirExamenes;

    public ExamenController(ExamenRepository examenRepository,
                            PreguntaRepository preguntaRepository,
                            ProfesorRepository profesorRepository,
                            ExtraccionPreguntasService extraccionPreguntasService,
                            ValidacionArchivoService validacionArchivoService) {
        this.examenRepository = examenRepository;
        this.preguntaRepository = preguntaRepository;
        this.profesorRepository = profesorRepository;
        this.extraccionPreguntasService = extraccionPreguntasService;
        this.validacionArchivoService = validacionArchivoService;
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody ExamenRequest datos, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("No hay sesión activa");
        }

        Profesor profesor = profesorRepository.findByCorreo(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Profesor no encontrado"));

        List<Pregunta> preguntas = cargarPreguntasDelProfesor(datos.getPreguntaIds(), profesor.getId());
        if (preguntas == null) {
            return ResponseEntity.status(403).body("Has incluido preguntas que no existen o no te pertenecen");
        }

        Examen examen = new Examen(datos.getCurso().trim(), datos.getFecha(), profesor);
        if (!preguntas.isEmpty()) {
            examen.setPreguntas(preguntas);
        }

        Examen guardado = examenRepository.save(examen);
        return ResponseEntity.ok(aRespuesta(guardado));
    }

    @GetMapping
    public ResponseEntity<?> listar(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("No hay sesión activa");
        }

        Profesor profesor = profesorRepository.findByCorreo(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Profesor no encontrado"));

        List<ExamenResponse> examenes = examenRepository.findByProfesorId(profesor.getId())
                .stream()
                .map(this::aRespuesta)
                .collect(Collectors.toList());

        return ResponseEntity.ok(examenes);
    }

    // Devuelve un examen concreto, CON el detalle completo de sus preguntas
    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable Long id, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("No hay sesión activa");
        }

        Profesor profesor = profesorRepository.findByCorreo(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Profesor no encontrado"));

        Examen examen = examenRepository.findById(id).orElse(null);
        if (examen == null) {
            return ResponseEntity.status(404).body("Examen no encontrado");
        }

        // Comprobamos que el examen es SUYO, no de otro profesor
        if (!examen.getProfesor().getId().equals(profesor.getId())) {
            return ResponseEntity.status(403).body("No tienes permiso para ver este examen");
        }

        return ResponseEntity.ok(aDetalle(examen));
    }

    // Actualiza un examen existente: curso, fecha, y la lista de preguntas
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @Valid @RequestBody ExamenRequest datos,
                                        Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("No hay sesión activa");
        }

        Profesor profesor = profesorRepository.findByCorreo(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Profesor no encontrado"));

        Examen examen = examenRepository.findById(id).orElse(null);
        if (examen == null) {
            return ResponseEntity.status(404).body("Examen no encontrado");
        }

        if (!examen.getProfesor().getId().equals(profesor.getId())) {
            return ResponseEntity.status(403).body("No tienes permiso para editar este examen");
        }

        if (datos.getPreguntaIds() != null) {
            List<Pregunta> preguntas = cargarPreguntasDelProfesor(datos.getPreguntaIds(), profesor.getId());
            if (preguntas == null) {
                return ResponseEntity.status(403).body("Has incluido preguntas que no existen o no te pertenecen");
            }
            examen.setPreguntas(preguntas);
        }

        examen.setCurso(datos.getCurso().trim());
        examen.setFecha(datos.getFecha());

        Examen actualizado = examenRepository.save(examen);
        return ResponseEntity.ok(aDetalle(actualizado));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> eliminar(@PathVariable Long id, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("No hay sesión activa");
        }

        Profesor profesor = profesorRepository.findByCorreo(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Profesor no encontrado"));

        Examen examen = examenRepository.findById(id).orElse(null);
        if (examen == null) {
            return ResponseEntity.status(404).body("Examen no encontrado");
        }

        if (!examen.getProfesor().getId().equals(profesor.getId())) {
            return ResponseEntity.status(403).body("No tienes permiso para eliminar este examen");
        }

        // Si habia un documento subido en disco, lo borramos tambien sin fallar si ya no existe
        if (examen.getArchivoUrl() != null && !examen.getArchivoUrl().isBlank()) {
            String nombreArchivo = Paths.get(examen.getArchivoUrl()).getFileName().toString();
            try {
                Path carpetaDestino = Paths.get(uploadDirExamenes).toAbsolutePath().normalize();
                Path rutaArchivo = carpetaDestino.resolve(nombreArchivo).normalize();
                if (rutaArchivo.startsWith(carpetaDestino)) {
                    Files.deleteIfExists(rutaArchivo);
                }
            } catch (IOException ignored) {
            }
        }

        // Al borrar el examen, JPA elimina automaticamente sus filas en examen_preguntas
        // (sin borrar las preguntas del banco personal del profesor).
        examenRepository.delete(examen);
        return ResponseEntity.ok("Examen eliminado");
    }

    @PostMapping("/{id}/subir")
    public ResponseEntity<?> subirDocumento(@PathVariable Long id,
                                            @RequestParam("archivo") MultipartFile archivo,
                                            Authentication authentication) {

        if (authentication == null) {
            return ResponseEntity.status(401).body("No hay sesión activa");
        }

        Profesor profesor = profesorRepository.findByCorreo(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Profesor no encontrado"));

        Examen examen = examenRepository.findById(id).orElse(null);
        if (examen == null) {
            return ResponseEntity.status(404).body("Examen no encontrado");
        }
        if (!examen.getProfesor().getId().equals(profesor.getId())) {
            return ResponseEntity.status(403).body("No tienes permiso para modificar este examen");
        }

        // Validacion estricta en backend: tamano, extension blanca, MIME, magic bytes y apertura real
        String extension;
        try {
            extension = validacionArchivoService.validarDocumentoExamen(archivo);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

        try {
            String nombreArchivo = "examen_" + examen.getId() + "_" + System.currentTimeMillis() + extension;

            Path carpetaDestino = Paths.get(uploadDirExamenes).toAbsolutePath().normalize();
            Files.createDirectories(carpetaDestino);

            Path rutaArchivo = carpetaDestino.resolve(nombreArchivo).normalize();
            if (!rutaArchivo.startsWith(carpetaDestino)) {
                return ResponseEntity.badRequest().body("Ruta de archivo no válida");
            }

            archivo.transferTo(rutaArchivo);

            String url = "/uploads/examenes/" + nombreArchivo;
            examen.setArchivoUrl(url);
            examenRepository.save(examen);

            // Intentamos detectar preguntas. Si falla (ej. PDF escaneado como imagen),
            // seguimos igualmente: el archivo valido ya esta guardado.
            List<String> preguntasDetectadas = new ArrayList<>();
            try {
                String texto = extraccionPreguntasService.extraerTexto(rutaArchivo, extension);
                preguntasDetectadas = extraccionPreguntasService.extraerPreguntas(texto);
            } catch (Exception e) {
                // lista vacia, no pasa nada
            }

            return ResponseEntity.ok(new SubidaExamenResponse(examen.getId(), url, preguntasDetectadas));

        } catch (IOException e) {
            return ResponseEntity.status(500).body("Error al guardar el archivo");
        }
    }

    // Verifica que todas las preguntas solicitadas existan y pertenezcan al profesor autenticado
    private List<Pregunta> cargarPreguntasDelProfesor(List<Long> preguntaIds, Long profesorId) {
        if (preguntaIds == null || preguntaIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> idsUnicos = new LinkedHashSet<>(preguntaIds);
        List<Pregunta> preguntas = preguntaRepository.findByIdInAndProfesorId(idsUnicos, profesorId);
        if (preguntas.size() != idsUnicos.size()) {
            return null;
        }
        return preguntas;
    }

    private ExamenResponse aRespuesta(Examen e) {
        return new ExamenResponse(e.getId(), e.getCurso(), e.getFecha(), e.getPreguntas().size(), e.getArchivoUrl());
    }

    private ExamenDetalleResponse aDetalle(Examen e) {
        List<PreguntaResponse> preguntas = e.getPreguntas().stream()
                .map(p -> new PreguntaResponse(p.getId(), p.getTexto(), p.getAsignatura(), p.getDificultad()))
                .collect(Collectors.toList());
        return new ExamenDetalleResponse(e.getId(), e.getCurso(), e.getFecha(), preguntas, e.getArchivoUrl());
    }
}
