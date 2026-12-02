package Procesos;

import java.awt.Component;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableModel;

/**
 *
 * @author milag
 */
public class ExportarReportes {

    public static void exportarAExcel(Component padre, JTable tabla) {
        exportarAExcel(padre, tabla, "Reporte_Matriculas");
    }

    public static void exportarAExcel(Component padre, JTable tabla, String nombreArchivoBase) {
        if (tabla == null || tabla.getRowCount() == 0) {
            MensajeMat.Mostrar("No hay datos en el reporte para exportar");
            return;
        }

        String baseLimpio = sanitizarNombreArchivo(nombreArchivoBase, "Reporte");

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar reporte en Excel");
        chooser.setSelectedFile(new File(baseLimpio + ".csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos CSV para Excel (*.csv)", "csv"));

        if (chooser.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = chooser.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".csv")) {
            archivo = new File(archivo.getAbsolutePath() + ".csv");
        }

        TableModel modelo = tabla.getModel();
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            pw.write('\uFEFF'); // BOM para que Excel reconozca tildes y ñ

            StringBuilder cabecera = new StringBuilder();
            for (int c = 0; c < modelo.getColumnCount(); c++) {
                if (c > 0) {
                    cabecera.append(";");
                }
                cabecera.append(escaparCsv(modelo.getColumnName(c)));
            }
            pw.println(cabecera.toString());

            for (int r = 0; r < modelo.getRowCount(); r++) {
                StringBuilder fila = new StringBuilder();
                for (int c = 0; c < modelo.getColumnCount(); c++) {
                    if (c > 0) {
                        fila.append(";");
                    }
                    Object val = modelo.getValueAt(r, c);
                    fila.append(escaparCsv(val != null ? val.toString() : ""));
                }
                pw.println(fila.toString());
            }

            MensajeMat.Mostrar("Reporte exportado correctamente a:\n" + archivo.getAbsolutePath());
        } catch (IOException ex) {
            MensajeMat.Mostrar("Error al exportar a Excel: " + ex.getMessage());
        }
    }

    public static void exportarAPdf(Component padre, JTable tabla, String tituloReporte) {
        String baseDesdeTitulo = (tituloReporte != null && !tituloReporte.trim().isEmpty())
                ? tituloReporte.trim().replaceAll("\\s+", "_")
                : "Reporte_Matriculas";
        exportarAPdf(padre, tabla, tituloReporte, baseDesdeTitulo);
    }

    public static void exportarAPdf(Component padre, JTable tabla, String tituloReporte, String nombreArchivoBase) {
        if (tabla == null || tabla.getRowCount() == 0) {
            MensajeMat.Mostrar("No hay datos en el reporte para exportar");
            return;
        }

        String tituloFinal = (tituloReporte != null && !tituloReporte.trim().isEmpty())
                ? tituloReporte.trim()
                : "Reporte";
        String baseLimpio = sanitizarNombreArchivo(nombreArchivoBase, "Reporte");

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar reporte en PDF");
        chooser.setSelectedFile(new File(baseLimpio + ".pdf"));
        chooser.setFileFilter(new FileNameExtensionFilter("Documentos PDF (*.pdf)", "pdf"));

        if (chooser.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = chooser.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
            archivo = new File(archivo.getAbsolutePath() + ".pdf");
        }

        TableModel modelo = tabla.getModel();
        List<String> lineas = new ArrayList<>();
        lineas.add(tituloFinal);
        lineas.add("----------------------------------------------------------------------------------------------------");

        StringBuilder cols = new StringBuilder();
        for (int c = 0; c < modelo.getColumnCount(); c++) {
            if (c > 0) {
                cols.append(" | ");
            }
            cols.append(modelo.getColumnName(c));
        }
        lineas.add(cols.toString());
        lineas.add("----------------------------------------------------------------------------------------------------");

        for (int r = 0; r < modelo.getRowCount(); r++) {
            StringBuilder fila = new StringBuilder();
            for (int c = 0; c < modelo.getColumnCount(); c++) {
                if (c > 0) {
                    fila.append(" | ");
                }
                Object val = modelo.getValueAt(r, c);
                fila.append(val != null ? val.toString() : "");
            }
            lineas.add(fila.toString());
        }

        try {
            byte[] pdfBytes = construirPdfSimple(lineas);
            try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(archivo))) {
                bos.write(pdfBytes);
            }
            MensajeMat.Mostrar("Reporte exportado correctamente a:\n" + archivo.getAbsolutePath());
        } catch (IOException ex) {
            MensajeMat.Mostrar("Error al exportar a PDF: " + ex.getMessage());
        }
    }

    private static String sanitizarNombreArchivo(String nombre, String respaldo) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return respaldo;
        }
        String sinAcentos = java.text.Normalizer.normalize(nombre.trim(), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        String limpio = sinAcentos.replaceAll("[\\\\/:*?\"<>|]+", "_").replaceAll("\\s+", "_");
        return limpio.isEmpty() ? respaldo : limpio;
    }

    private static String escaparCsv(String texto) {
        String limpio = texto.replace("\"", "\"\"");
        return "\"" + limpio + "\"";
    }

    private static String escaparPdf(String texto) {
        String sinAcentos = java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private static byte[] construirPdfSimple(List<String> lineas) {
        StringBuilder contenido = new StringBuilder();
        contenido.append("BT\n/F1 9 Tf\n35 750 Td\n14 TL\n");
        for (int i = 0; i < lineas.size(); i++) {
            if (i > 0 && i % 48 == 0) {
                contenido.append("ET\n");
            }
            contenido.append("(").append(escaparPdf(lineas.get(i))).append(") Tj T*\n");
        }
        contenido.append("ET\n");

        String streamData = contenido.toString();
        byte[] streamBytes = streamData.getBytes(StandardCharsets.US_ASCII);

        StringBuilder pdf = new StringBuilder();
        List<Integer> offsets = new ArrayList<>();

        pdf.append("%PDF-1.4\n");

        offsets.add(pdf.length());
        pdf.append("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        offsets.add(pdf.length());
        pdf.append("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        offsets.add(pdf.length());
        pdf.append("3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>\nendobj\n");

        offsets.add(pdf.length());
        pdf.append("4 0 obj\n<< /Length ").append(streamBytes.length).append(" >>\nstream\n");
        pdf.append(streamData);
        pdf.append("endstream\nendobj\n");

        offsets.add(pdf.length());
        pdf.append("5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n");

        int xrefPos = pdf.length();
        pdf.append("xref\n0 ").append(offsets.size() + 1).append("\n");
        pdf.append("0000000000 65535 f \n");
        for (int offset : offsets) {
            pdf.append(String.format("%010d 00000 n \n", offset));
        }
        pdf.append("trailer\n<< /Size ").append(offsets.size() + 1).append(" /Root 1 0 R >>\n");
        pdf.append("startxref\n").append(xrefPos).append("\n%%EOF");

        return pdf.toString().getBytes(StandardCharsets.US_ASCII);
    }
}
