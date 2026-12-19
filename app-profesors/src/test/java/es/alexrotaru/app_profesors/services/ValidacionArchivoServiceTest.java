package es.alexrotaru.app_profesors.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class ValidacionArchivoServiceTest {

    private final ValidacionArchivoService servicio = new ValidacionArchivoService();

    @Test
    void rechazaArchivoHtml() {
        MockMultipartFile html = new MockMultipartFile(
                "archivo", "malicioso.html", "text/html",
                "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8));

        assertThrows(IllegalArgumentException.class, () -> servicio.validarDocumentoExamen(html));
    }

    @Test
    void rechazaHtmlRenombradoAPdf() {
        MockMultipartFile htmlFalso = new MockMultipartFile(
                "archivo", "examen.pdf", "application/pdf",
                "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8));

        assertThrows(IllegalArgumentException.class, () -> servicio.validarDocumentoExamen(htmlFalso));
    }

    @Test
    void rechazaPdfConMagicBytesFalsificados() {
        MockMultipartFile pdfFalso = new MockMultipartFile(
                "archivo", "examen.pdf", "application/pdf",
                "%PDF-1.4\n<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8));

        assertThrows(IllegalArgumentException.class, () -> servicio.validarDocumentoExamen(pdfFalso));
    }

    @Test
    void rechazaArchivoFalsoRenombradoADocx() {
        MockMultipartFile docxFalso = new MockMultipartFile(
                "archivo", "examen.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "PK\u0003\u0004no-es-un-word".getBytes(StandardCharsets.UTF_8));

        assertThrows(IllegalArgumentException.class, () -> servicio.validarDocumentoExamen(docxFalso));
    }

    @Test
    void aceptaPdfReal() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (PDDocument doc = new PDDocument()) {
            doc.addPage(new PDPage());
            doc.save(out);
        }

        MockMultipartFile pdfReal = new MockMultipartFile(
                "archivo", "examen.pdf", "application/pdf", out.toByteArray());

        assertEquals(".pdf", servicio.validarDocumentoExamen(pdfReal));
    }

    @Test
    void aceptaDocxReal() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (XWPFDocument doc = new XWPFDocument()) {
            doc.createParagraph().createRun().setText("1. Pregunta de prueba");
            doc.write(out);
        }

        MockMultipartFile docxReal = new MockMultipartFile(
                "archivo", "examen.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                out.toByteArray());

        assertEquals(".docx", servicio.validarDocumentoExamen(docxReal));
    }
}
