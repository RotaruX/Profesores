# App Profesores — Requisitos, Estructura y Hoja de Ruta

Documento de referencia del proyecto **App Profesores** (portfolio backend Java / Spring Boot de Alex).

---

## 1. Resumen del Proyecto

**App Profesores** es una aplicación web full stack para que el profesorado organice y reutilice su material docente en torno a tres pilares: **guardar, reutilizar y mejorar**.

Cada profesor tiene su cuenta personal y puede:
- Gestionar un **banco de preguntas** propio.
- Crear y editar **exámenes** seleccionando preguntas de su banco.
- Subir **documentos de examen** (`.pdf` o `.docx`) y extraer preguntas automáticamente por patrones (con revisión editable antes de guardar).
- Anotar **sugerencias de mejora** sobre cada pregunta para perfeccionar el material curso tras curso.

Objetivo de portfolio: demostrar un modelo de datos relacional real, autenticación con sesiones, separación limpia de capas (`controller / service / repository / dto`) y una aplicación funcional de principio a fin.

---

## 2. Tecnologías y Entorno

- **Backend:** Java 21, Spring Boot 4.1.1 (Maven), Spring Web (API REST), Spring Data JPA / Hibernate, Spring Security (sesiones HTTP + BCrypt), Validation.
- **Base de datos:** MySQL en local (XAMPP, solo módulo MySQL).
- **Frontend:** HTML5, CSS3 (variables CSS, Grid, Flexbox, responsive) y JavaScript vanilla (`Fetch API`, `async/await`). Sin frameworks.
- **Procesado de documentos:** Apache PDFBox 3.0.3 (PDF) y Apache POI `poi-ooxml` 5.3.0 (`.docx`).
- **Herramientas:** Eclipse (Java), VS Code (frontend), Git + GitHub Desktop, Postman de escritorio (para gestionar cookies de sesión).
- **Despliegue/Ejecución:** Todo en local primero, sin Docker por decisión consciente.

---

## 3. Estructura del Proyecto

### Backend (`src/main/java/es/alexrotaru/app_profesors/`)
*(Nota: existen paquetes vacíos sobrantes como `model/` y `security/`; las entidades viven directamente en el paquete raíz.)*

```text
es.alexrotaru.app_profesors/
├── AppProfesorsApplication.java
├── Profesor.java
├── Pregunta.java
├── Examen.java
├── Sugerencia.java
├── config/
│   ├── SecurityConfig.java
│   └── WebConfig.java
├── controller/
│   ├── AuthController.java
│   ├── ExamenController.java
│   ├── PreguntaController.java
│   └── SugerenciaController.java
├── dto/
│   ├── ExamenDetalleResponse.java
│   ├── ExamenRequest.java
│   ├── ExamenResponse.java
│   ├── LoginRequest.java
│   ├── PreguntaRequest.java
│   ├── PreguntaResponse.java
│   ├── ProfesorResponse.java
│   ├── RegisterRequest.java
│   ├── SubidaExamenResponse.java
│   ├── SugerenciaRequest.java
│   └── SugerenciaResponse.java
├── repository/
│   ├── ExamenRepository.java
│   ├── PreguntaRepository.java
│   ├── ProfesorRepository.java
│   └── SugerenciaRepository.java
└── services/
    ├── AuthService.java
    └── ExtraccionPreguntasService.java
```

### Frontend (`src/main/resources/static/`)
Servido directamente por Spring Boot (mismo origen). Todas las páginas privadas comparten la barra lateral (`Panel`, `Exámenes`, `Banco de preguntas`, `Sugerencias`, `Perfil`, `Cerrar sesión`), cargan `css/style.css` y cargan `js/common.js` **antes** que su script específico.

```text
static/
├── css/
│   └── style.css
├── js/
│   ├── common.js            # API_URL, comprobarSesion(), activarLogout()
│   ├── login.js
│   ├── register.js
│   ├── dashboard.js
│   ├── examenes.js
│   ├── crear-examen.js
│   ├── subir-examen.js
│   ├── preguntas.js
│   └── sugerencias.js
├── login.html
├── register.html
├── dashboard.html
├── examenes.html
├── crear-examen.html
├── subir-examen.html
├── preguntas.html
├── sugerencias.html
└── perfil.html              # Pendiente de construir/conectar
```

---

## 4. Estado Actual (Probado de Principio a Fin)

### Modelo de datos (JPA)
- **`Profesor`**: `id`, `nombre`, `apellidos`, `fechaNacimiento`, `correo` (único), `dni` (único), `asignatura`, `cursos` (texto libre separado por comas, ej. `"4º ESO C, 4º ESO D, 1º ESO A"`), `password` (BCrypt), `rol` (por defecto `"PROFESOR"`).
- **`Pregunta`**: `id`, `texto`, `asignatura`, `dificultad` (`"facil"` / `"media"` / `"dificil"`), `@ManyToOne` a `Profesor`.
- **`Examen`**: `id`, `curso`, `fecha`, `archivoUrl`, `@ManyToOne` a `Profesor`, `@ManyToMany` a `Pregunta` (tabla intermedia `examen_preguntas`).
- **`Sugerencia`**: `id`, `texto`, `fecha` (`LocalDate.now()` en servidor), `@ManyToOne` a `Pregunta`, `@ManyToOne` a `Profesor`.

### Seguridad, DTOs y Endpoints
- **Nunca se devuelven entidades en respuestas HTTP** (se usan DTOs para no exponer `password` ni datos internos).
- **Sesiones HTTP:** `SecurityConfig` con CSRF desactivado por ahora y `sessionCreationPolicy` `IF_REQUIRED`. Rutas públicas: `/auth/**`, `/`, `/*.html`, `/css/**`, `/js/**`, `/uploads/**`. La protección de vistas HTML privadas la hace `common.js` llamando a `GET /auth/perfil` con `credentials: 'include'`.
- **Propiedad de recursos:** Todos los endpoints de datos verifican sesión (`401`) y que el recurso pertenezca al profesor logueado (`403` si no).
- **Auth:** `POST /auth/register`, `POST /auth/login`, `GET /auth/perfil`, `POST /auth/logout`.
- **Preguntas:** `POST /preguntas`, `GET /preguntas`, `PUT /preguntas/{id}`, `DELETE /preguntas/{id}` (captura `DataIntegrityViolationException` si está en algún examen).
- **Exámenes:** `POST /examenes`, `GET /examenes`, `GET /examenes/{id}`, `PUT /examenes/{id}`, `POST /examenes/{id}/subir`.
- **Sugerencias:** `POST /sugerencias`, `GET /sugerencias`, `GET /sugerencias/pregunta/{id}`, `DELETE /sugerencias/{id}`.
- **Subida y extracción gratuita (sin IA):** `WebConfig` expone `/uploads/examenes/**` desde `app.upload.dir.examenes`. `ExtraccionPreguntasService` extrae texto con PDFBox/POI y separa preguntas por regex (palabra clave + número, o número + puntuación). Nunca guarda automáticamente: devuelve lista para revisión en `subir-examen.html`.

---

## 5. Diseño Visual y Reglas de UX

- **Paleta CSS (`:root` en `style.css`):**
  - Principal: `#172554` (azul noche)
  - Destacados/acciones: `#F97360` (coral)
  - Fondo: `#FFFDF7` (crema)
  - Tarjetas: `#FFFFFF` (blanco)
  - Texto secundario/metadatos: `#64748B` (gris azulado)
  - Positivo: `#10B981` (verde)
  - Avisos/sugerencias: `#F59E0B` (amarillo)
- **Tipografía:** `Fraunces` (títulos) y `Work Sans` (cuerpo y formularios), vía Google Fonts.
- **Responsive:** ordenador, tablet y móvil.
- **Reglas UX obligatorias:**
  - Cards de pregunta expandibles al pasar el ratón solo en dispositivos con ratón (`@media (hover: hover) and (pointer: fine)`) y al tocar/hacer clic en cualquier dispositivo. Botón de selección separado con `stopPropagation`.
  - Navegación entre páginas con `<a href>`, nunca con botones + JS. "Cancelar" debe funcionar siempre.
  - Todo `document.getElementById(...)` en JS debe existir en su HTML correspondiente para evitar errores silenciosos.

---

## 6. Decisiones Técnicas y Elementos Aplazados

### Decisiones técnicas (no cambiar sin acuerdo previo)
1. **Sesiones de Spring Security**, no JWT (mismo origen; revisable en el futuro si se hace PWA/app nativa).
2. **Sin Lombok:** getters, setters y constructores escritos a mano en entidades y DTOs.
3. **HTML públicos en Spring Security** (`/*.html` en `permitAll`); la redirección por sesión la gestiona el frontend vía `/auth/perfil`.
4. **Extracción de preguntas gratuita por patrones (sin IA)** hasta decidir incorporar IA asumiendo su coste.
5. **Revisión obligatoria** antes de guardar preguntas extraídas.
6. **Aislamiento por profesor** en todos los endpoints de datos.
7. **Sin Docker** por ahora.

### Cancelado o aplazado (no retomar sin petición expresa)
- Foto de perfil (cancelada; quedan restos sin usar como `/uploads/fotos/**`).
- Selección de cursos desde lista cerrada en el registro.
- PWA.
- Ideas futuras sin compromiso: biblioteca comunitaria, packs para profesores nuevos, estadísticas por pregunta, rúbricas, generador con IA, marketplace.

---

## 7. Pasos a Seguir (Hoja de Ruta)

### Paso 1 (Actual — En diseño): Adaptaciones de exámenes para alumnado NEAE / TDAH
- **Marco normativo verificado (España):**
  - **LOMLOE (Ley Orgánica 3/2020), art. 71:** ampara al alumnado NEAE (TDAH, dislexia, etc.) y exige medidas de acceso / adaptaciones no significativas en la evaluación.
  - **Normativa autonómica** (decretos/protocolos de atención a la diversidad, PAI) y **Real Decreto 534/2024** (PAU/EBAU) + servicios universitarios (SAPDU).
  - **Adaptaciones habituales:** tiempo extra (25 %–50 % o 15–30 min), pausas, tipografía sin remates (Arial/Verdana/OpenDyslexic) a 14 pt+, interlineado 1,5, verbos clave destacados, menor densidad por página, lectura inicial de enunciados, aula tranquila / primeras filas, y criterios de corrección específicos (p. ej. sin penalización ortográfica en dislexia).
- **Pendiente de decidir antes de implementar:**
  1. **Modelo de datos:** Opción A (campos directos en `Examen`) vs Opción B (entidad `AdaptacionExamen` `1:N` ligada a `Examen`).
  2. **Alcance en `Pregunta`:** si añadir `textoAdaptado` opcional o mantener adaptaciones solo a nivel de examen.
  3. **Uso funcional:** solo ficha/planificación de medidas o preparar datos para futura vista imprimible/exportable.

### Paso 2: Página de Perfil (`perfil.html`)
- Permitir al profesor editar sus datos personales y gestionar sus `cursos` sin depender solo del texto libre del registro.

### Paso 3: Métricas reales en `dashboard.html`
- Conectar las tarjetas de resumen del panel a conteos reales del backend (exámenes, preguntas, sugerencias).

### Paso 4: Evolución futura (tras feedback de profesores reales)
- Valorar extracción con IA.
- Valorar sesiones vs JWT si se da el salto a PWA o app móvil.
- Ajustar prioridades según el feedback recogido con el documento para profesores reales.

---

## 8. Forma de Trabajo Acordada

- **Paso a paso**, validando cada pieza antes de pasar a la siguiente.
- Cuando se modifique un archivo, entregar el **archivo completo** para sustituirlo entero (no parches ni diffs parciales).
- Explicar conceptos nuevos de Java y Spring de forma directa y clara.
- No inventar ni asumir código no visto; pedir el archivo si hace falta.
- Diagnosticar errores con consola del navegador (`F12`) y pestaña `Problems` de Eclipse antes de adivinar.
- Al cerrar cada funcionalidad probada, generar mensaje de commit en español (título y descripción) para **GitHub Desktop**.
