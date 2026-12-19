async function cargarExamenes() {
    const respuesta = await fetch(API_URL + '/examenes', { credentials: 'include' });
    const examenes = await respuesta.json();

    const grid = document.getElementById('examenes-grid');
    const vacio = document.getElementById('examenes-empty');
    grid.innerHTML = '';

    if (examenes.length === 0) {
        vacio.hidden = false;
        return;
    }
    vacio.hidden = true;

    examenes.forEach(examen => {
        const card = document.createElement('div');
        card.className = 'examen-card';
        card.innerHTML =
            '<a href="crear-examen.html?id=' + examen.id + '" class="examen-card-link">' +
                '<div class="examen-card-curso">' + examen.curso + '</div>' +
                '<div class="examen-card-fecha">' + (examen.fecha || 'Sin fecha') + '</div>' +
                '<div class="examen-card-preguntas">' + examen.numeroPreguntas + ' pregunta(s)' +
                    (examen.archivoUrl ? ' · 📄 documento' : '') +
                '</div>' +
            '</a>' +
            '<div class="examen-card-actions">' +
                '<a href="crear-examen.html?id=' + examen.id + '" class="link-btn">Editar</a>' +
                '<button type="button" class="link-btn link-btn--danger btn-eliminar-examen-card">Eliminar</button>' +
            '</div>';

        const btnEliminar = card.querySelector('.btn-eliminar-examen-card');
        btnEliminar.addEventListener('click', async function () {
            const confirmar = confirm('¿Seguro que quieres eliminar este examen? Las preguntas seguirán en tu banco.');
            if (!confirmar) return;

            const resp = await fetch(API_URL + '/examenes/' + examen.id, {
                method: 'DELETE',
                credentials: 'include'
            });

            if (resp.ok) {
                card.remove();
                if (grid.children.length === 0) {
                    vacio.hidden = false;
                }
                mostrarMensajeExito('examenes-mensaje', 'Examen eliminado correctamente.');
            } else {
                const mensaje = await resp.text();
                alert(mensaje);
            }
        });

        grid.appendChild(card);
    });
}

async function iniciar() {
    const profesor = await comprobarSesion();
    if (!profesor) return;

    const params = new URLSearchParams(window.location.search);
    if (params.get('borrado') === '1') {
        mostrarMensajeExito('examenes-mensaje', 'Examen eliminado correctamente.');
        window.history.replaceState({}, '', 'examenes.html');
    }

    cargarExamenes();
}

activarLogout();
iniciar();
