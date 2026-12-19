let profesorActual = null;
let preguntasSeleccionadas = new Set();

const params = new URLSearchParams(window.location.search);
const examenId = params.get('id');

async function iniciar() {
    profesorActual = await comprobarSesion();
    if (!profesorActual) return;

    if (examenId) {
        document.querySelector('.dashboard-title').textContent = 'Editar examen';
        document.getElementById('btn-guardar-examen').textContent = 'Guardar cambios';
        document.getElementById('btn-eliminar-examen').hidden = false;
        await cargarExamenExistente();
    }

    rellenarCursos();
    cargarPreguntas();
}

async function cargarExamenExistente() {
    const respuesta = await fetch(API_URL + '/examenes/' + examenId, { credentials: 'include' });
    if (!respuesta.ok) {
        alert('No se pudo cargar el examen.');
        window.location.href = 'examenes.html';
        return;
    }
    const examen = await respuesta.json();

    document.getElementById('examen-fecha').value = examen.fecha || '';
    document.getElementById('examen-curso').dataset.valorInicial = examen.curso;

    examen.preguntas.forEach(p => preguntasSeleccionadas.add(p.id));

    if (examen.archivoUrl) {
        const enlace = document.getElementById('ver-documento-link');
        enlace.href = API_URL + examen.archivoUrl;
        enlace.hidden = false;
    }
}

function rellenarCursos() {
    const select = document.getElementById('examen-curso');
    select.innerHTML = '';

    const cursos = (profesorActual.cursos || '')
        .split(',').map(c => c.trim()).filter(c => c.length > 0);

    cursos.forEach(curso => {
        const option = document.createElement('option');
        option.value = curso;
        option.textContent = curso;
        select.appendChild(option);
    });

    if (select.dataset.valorInicial) {
        select.value = select.dataset.valorInicial;
    }

    actualizarCursoActual();
    select.addEventListener('change', actualizarCursoActual);
}

function actualizarCursoActual() {
    const select = document.getElementById('examen-curso');
    const texto = select.value ? ('Curso: ' + select.value) : 'Selecciona el curso para este examen.';
    document.getElementById('curso-actual').textContent = texto;
}

function alternarSeleccionPregunta(card) {
    const id = Number(card.dataset.id);
    if (preguntasSeleccionadas.has(id)) {
        preguntasSeleccionadas.delete(id);
        card.classList.remove('pregunta-card--seleccionada');
    } else {
        preguntasSeleccionadas.add(id);
        card.classList.add('pregunta-card--seleccionada');
    }
}

async function cargarPreguntas() {
    const respuesta = await fetch(API_URL + '/preguntas', { credentials: 'include' });
    const preguntas = await respuesta.json();

    const grid = document.getElementById('preguntas-grid');
    const vacio = document.getElementById('preguntas-vacio');
    grid.innerHTML = '';

    if (preguntas.length === 0) {
        vacio.hidden = false;
        return;
    }
    vacio.hidden = true;

    preguntas.forEach(pregunta => {
        const card = document.createElement('div');
        card.className = 'pregunta-card';
        card.dataset.id = pregunta.id;
        if (preguntasSeleccionadas.has(pregunta.id)) {
            card.classList.add('pregunta-card--seleccionada');
        }

        card.innerHTML =
            '<button type="button" class="pregunta-card-check" aria-label="Seleccionar pregunta"></button>' +
            '<p class="pregunta-card-texto">' + pregunta.texto + '</p>' +
            (pregunta.asignatura ? '<span class="pregunta-card-tag">' + pregunta.asignatura + '</span>' : '') +
            '<div class="pregunta-card-actions">' +
                '<button type="button" class="link-btn link-btn--danger btn-eliminar-pregunta">Eliminar</button>' +
            '</div>';

        // Pulsar en cualquier parte de la tarjeta (incluido el circulo) selecciona o deselecciona la pregunta
        card.addEventListener('click', function () {
            alternarSeleccionPregunta(card);
        });

        const btnEliminar = card.querySelector('.btn-eliminar-pregunta');
        btnEliminar.addEventListener('click', async function (evento) {
            evento.stopPropagation();
            const confirmar = confirm('¿Seguro que quieres eliminar esta pregunta? Se quitará de los exámenes en los que aparezca y se borrarán sus sugerencias.');
            if (!confirmar) return;

            const resp = await fetch(API_URL + '/preguntas/' + pregunta.id, {
                method: 'DELETE',
                credentials: 'include'
            });

            if (resp.ok) {
                preguntasSeleccionadas.delete(pregunta.id);
                card.remove();
                if (grid.children.length === 0) {
                    vacio.hidden = false;
                }
                mostrarMensajeExito('preguntas-mensaje', 'Pregunta eliminada correctamente.');
            } else {
                const mensaje = await resp.text();
                alert(mensaje);
            }
        });

        grid.appendChild(card);
    });
}

document.getElementById('btn-anadir-pregunta').addEventListener('click', async function () {
    const texto = document.getElementById('nueva-pregunta-texto').value.trim();
    const asignatura = document.getElementById('nueva-pregunta-asignatura').value.trim();
    const dificultad = document.getElementById('nueva-pregunta-dificultad').value;

    if (!texto) {
        alert('Escribe el enunciado de la pregunta.');
        return;
    }

    const respuesta = await fetch(API_URL + '/preguntas', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify({ texto, asignatura, dificultad })
    });

    if (respuesta.ok) {
        document.getElementById('nueva-pregunta-texto').value = '';
        document.getElementById('nueva-pregunta-asignatura').value = '';
        cargarPreguntas();
    } else {
        alert('No se pudo guardar la pregunta.');
    }
});

document.getElementById('btn-eliminar-examen').addEventListener('click', async function () {
    if (!examenId) return;

    const confirmar = confirm('¿Seguro que quieres eliminar este examen? Las preguntas seguirán en tu banco.');
    if (!confirmar) return;

    const respuesta = await fetch(API_URL + '/examenes/' + examenId, {
        method: 'DELETE',
        credentials: 'include'
    });

    if (respuesta.ok) {
        window.location.href = 'examenes.html?borrado=1';
    } else {
        const mensaje = await respuesta.text();
        alert(mensaje);
    }
});

document.getElementById('btn-guardar-examen').addEventListener('click', async function () {
    const curso = document.getElementById('examen-curso').value;
    const fecha = document.getElementById('examen-fecha').value;
    const errorBox = document.getElementById('form-error');
    errorBox.hidden = true;

    if (!curso) {
        errorBox.textContent = 'Selecciona un curso.';
        errorBox.hidden = false;
        return;
    }

    const url = examenId ? API_URL + '/examenes/' + examenId : API_URL + '/examenes';
    const metodo = examenId ? 'PUT' : 'POST';

    try {
        const respuesta = await fetch(url, {
            method: metodo,
            headers: { 'Content-Type': 'application/json' },
            credentials: 'include',
            body: JSON.stringify({
                curso: curso,
                fecha: fecha || null,
                preguntaIds: Array.from(preguntasSeleccionadas)
            })
        });

        if (respuesta.ok) {
            window.location.href = 'examenes.html';
        } else {
            const mensaje = await respuesta.text();
            errorBox.textContent = mensaje;
            errorBox.hidden = false;
        }
    } catch (error) {
        errorBox.textContent = 'No se pudo conectar con el servidor.';
        errorBox.hidden = false;
    }
});

activarLogout();
iniciar();
