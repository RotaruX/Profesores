package es.alexrotaru.app_profesors.services;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ValidacionArchivoService {

    private static final long MAX_TAMANO_BYTES = 10L * 1024 * 1024; // 10 MB

    /**
     * Valida que el archivo subido sea realmente un PDF o un DOCX valido:
     * comprueba tamano, extension en lista blanca, Content-Type, magic bytes
     * y apertura real con PDFBox / Apache POI antes de guardarlo en disco.
     */
    public String validarDocumentoExamen(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("No se ha enviado ningún archivo.");
        }

        if (archivo.getSize() > MAX_TAMANO_BYTES) {
            throw new IllegalArgumentException("El archivo supera el tamaño máximo permitido (10 MB).");
        }

        String extension = extraerExtensionSegura(archivo.getOriginalFilename());
        if (!extension.equals(".pdf") && !extension.equals(".docx")) {
            throw new IllegalArgumentException("Formato no permitido. Solo se aceptan archivos PDF (.pdf) o Word (.docx).");
        }

        validarContentType(archivo.getContentType(), extension);

        byte[] bytes;
        try {
            bytes = archivo.getBytes();
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo leer el contenido del archivo.");
        }

        if (extension.equals(".pdf")) {
            validarContenidoPdf(bytes);
        } else {
            validarContenidoDocx(bytes);
        }

        return extension;
    }

    private String extraerExtensionSegura(String nombreOriginal) {
        if (nombreOriginal == null || nombreOriginal.isBlank()) {
            return "";
        }
        int ultimoPunto = nombreOriginal.lastIndexOf('.');
        if (ultimoPunto < 0 || ultimoPunto == nombreOriginal.length() - 1) {
            return "";
        }
        return nombreOriginal.substring(ultimoPunto).toLowerCase(Locale.ROOT);
    }

    private void validarContentType(String contentType, String extension) {
        if (contentType == null || contentType.isBlank()) {
            return;
        }
        String mime = contentType.toLowerCase(Locale.ROOT);
        // Algunos navegadores o clientes envian application/octet-stream para descargas/archivos;
        // rechazamos explicitamente tipos peligrosos (HTML, JS, SVG, texto plano, etc.).
        if (mime.equals("application/octet-stream")) {
            return;
        }
        if (extension.equals(".pdf") && !mime.equals("application/pdf")) {
            throw new IllegalArgumentException("El tipo de archivo no corresponde a un PDF válido.");
        }
        if (extension.equals(".docx")
                && !mime.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document")) {
            throw new IllegalArgumentException("El tipo de archivo no corresponde a un documento Word (.docx) válido.");
        }
    }

    private void validarContenidoPdf(byte[] bytes) {
        // Magic bytes de PDF: "%PDF-" (25 50 44 46 2D)
        if (bytes.length < 5
                || bytes[0] != 0x25
                || bytes[1] != 0x50
                || bytes[2] != 0x44
                || bytes[3] != 0x46
                || bytes[4] != 0x2D) {
            throw new IllegalArgumentException("El archivo no tiene una firma PDF válida.");
        }

        // Comprobacion real con PDFBox para evitar archivos falsos con cabecera "%PDF-" pegada
        try (PDDocument doc = Loader.loadPDF(bytes)) {
            if (doc.getNumberOfPages() < 1) {
                throw new IllegalArgumentException("El PDF no contiene páginas válidas.");
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("El archivo no es un PDF válido o está dañado.");
        }
    }

    private void validarContenidoDocx(byte[] bytes) {
        // Magic bytes de ZIP/DOCX: "PK\x03\x04" (50 4B 03 04)
        if (bytes.length < 4
                || bytes[0] != 0x50
                || bytes[1] != 0x4B
                || bytes[2] != 0x03
                || bytes[3] != 0x04) {
            throw new IllegalArgumentException("El archivo no tiene una firma .docx válida.");
        }

        // Comprobacion real con Apache POI para asegurar que es un Word .docx y no un ZIP cualquiera
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(bytes))) {
            doc.getParagraphs();
        } catch (Exception e) {
            throw new IllegalArgumentException("El archivo no es un documento Word (.docx) válido o está dañado.");
        }
    }
}
