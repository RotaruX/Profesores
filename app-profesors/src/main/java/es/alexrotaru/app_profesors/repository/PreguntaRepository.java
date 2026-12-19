package es.alexrotaru.app_profesors.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import es.alexrotaru.app_profesors.Pregunta;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    // Busca todas las preguntas de un profesor concreto (su banco personal).
    // Spring entiende "ProfesorId" porque Pregunta tiene un campo "profesor",
    // y ese Profesor tiene a su vez un campo "id" -> profesor.id
    List<Pregunta> findByProfesorId(Long profesorId);

    // Carga solo las preguntas cuyos IDs estan en la lista Y pertenecen a este profesor (evita IDOR)
    List<Pregunta> findByIdInAndProfesorId(Collection<Long> ids, Long profesorId);

    // Cuenta el total de preguntas en el banco del profesor
    long countByProfesorId(Long profesorId);

    // Consulta SQL nativa para quitar la pregunta de la tabla intermedia examen_preguntas
    // antes de borrarla de la tabla preguntas (evita error de clave foranea en MySQL).
    @Modifying
    @Query(value = "DELETE FROM examen_preguntas WHERE pregunta_id = :preguntaId", nativeQuery = true)
    void desvincularDeExamenes(@Param("preguntaId") Long preguntaId);
}
