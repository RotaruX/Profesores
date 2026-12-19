async function cargarResumen() {
    try {
        const respuesta = await fetch(API_URL + '/dashboard/resumen', { credentials: 'include' });
        if (!respuesta.ok) return;

        const resumen = await respuesta.json();

        document.getElementById('metric-examenes').textContent = resumen.totalExamenes;
        document.getElementById('metric-preguntas').textContent = resumen.totalPreguntas;
        document.getElementById('metric-documentos').textContent = resumen.totalDocumentos;
        document.getElementById('metric-sugerencias').textContent = resumen.totalSugerencias;

        const sinMateriales =
            resumen.totalExamenes === 0 &&
            resumen.totalPreguntas === 0 &&
            resumen.totalDocumentos === 0 &&
            resumen.totalSugerencias === 0;

        document.getElementById('empty-state').hidden = !sinMateriales;
    } catch (error) {
        console.error('Error al cargar el resumen del panel:', error);
    }
}

async function iniciar() {
    const profesor = await comprobarSesion(); // viene de common.js
    if (!profesor) return; // comprobarSesion ya redirige si no hay sesion

    document.getElementById('saludo').textContent = 'Buenos días, ' + profesor.nombre;
    cargarResumen();
}

activarLogout(); // viene de common.js
iniciar();
