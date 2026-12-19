package es.alexrotaru.app_profesors.dto;

// DTO que agrupa los contadores del panel principal del profesor.
// Solo lleva numeros agregados, sin exponer entidades ni datos internos.
public class DashboardResumenResponse {
    private long totalExamenes;
    private long totalPreguntas;
    private long totalDocumentos;
    private long totalSugerencias;

    public DashboardResumenResponse() {
    }

    public DashboardResumenResponse(long totalExamenes, long totalPreguntas,
                                    long totalDocumentos, long totalSugerencias) {
        this.totalExamenes = totalExamenes;
        this.totalPreguntas = totalPreguntas;
        this.totalDocumentos = totalDocumentos;
        this.totalSugerencias = totalSugerencias;
    }

    public long getTotalExamenes() { return totalExamenes; }
    public void setTotalExamenes(long totalExamenes) { this.totalExamenes = totalExamenes; }

    public long getTotalPreguntas() { return totalPreguntas; }
    public void setTotalPreguntas(long totalPreguntas) { this.totalPreguntas = totalPreguntas; }

    public long getTotalDocumentos() { return totalDocumentos; }
    public void setTotalDocumentos(long totalDocumentos) { this.totalDocumentos = totalDocumentos; }

    public long getTotalSugerencias() { return totalSugerencias; }
    public void setTotalSugerencias(long totalSugerencias) { this.totalSugerencias = totalSugerencias; }
}
