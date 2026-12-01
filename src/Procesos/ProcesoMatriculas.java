package Procesos;

import Entidades.Matricula;
import Arreglos.ArregloMatriculas;
import Entidades.Estudiante;
import Arreglos.ArregloCursos;
import Entidades.Curso;
import Entidades.Horario;
import java.util.List;
import java.util.TreeSet;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author milag
 */
public class ProcesoMatriculas {

    public static final String[] TITULOS_MATRICULA = {"N.º", "Código", "DNI Estudiante", "Año Lectivo", "Grado", "Salón", "Fecha", "Estado"};

    public static final String[] TITULOS_REPORTE = {"N.º", "DNI", "Estudiante", "Apoderado", "Teléfono", "Año Lectivo", "Grado", "Salón", "Fecha Matrícula"};

    public static String generarCodigo(ArregloMatriculas arreglo, String anioLectivo) {
        int correlativo = arreglo.getCantidad() + 1;
        String codigo;
        do {
            codigo = String.format("MAT-%s-%03d", anioLectivo.trim(), correlativo);
            correlativo++;
        } while (arreglo.buscarPorCodigo(codigo) != null);
        return codigo;
    }

    public static String nombreCompletoEstudiante(Estudiante est) {
        if (est == null) {
            return "";
        }
        return unirNoVacio(est.getNombre(), est.getApellidoP(), est.getApellidoM());
    }

    public static String nombreCompletoApoderado(Estudiante est) {
        if (est == null) {
            return "";
        }
        return unirNoVacio(
                est.getNombreApoderado(),
                est.getApellidoPApoderado(),
                est.getApellidoMApoderado());
    }

    public static void mostrarMatriculas(JTable tabla, Matricula[] lista) {
        DefaultTableModel modelo = new DefaultTableModel(null, TITULOS_MATRICULA) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla.setModel(modelo);
        for (int i = 0; i < lista.length; i++) {
            modelo.addRow(lista[i].RegistroMatricula(i + 1));
        }
    }

    public static void mostrarReporte(JTable tabla, ArregloMatriculas arreglo,
            Arreglos.ArregloEstudiantes estudiantes,
            String anioLectivo, String grado, String codigoSalon) {
        DefaultTableModel modelo = new DefaultTableModel(null, TITULOS_REPORTE) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla.setModel(modelo);

        Matricula[] filtradas = arreglo.filtrar(anioLectivo, grado, codigoSalon);
        Object[][] filas = new Object[filtradas.length][TITULOS_REPORTE.length];

        for (int i = 0; i < filtradas.length; i++) {
            Matricula m = filtradas[i];
            Estudiante est = estudiantes.buscarPorDni(m.getDniEstudiante());
            filas[i] = new Object[]{
                i + 1,
                m.getDniEstudiante(),
                est != null ? nombreCompletoEstudiante(est) : "No registrado",
                est != null ? nombreCompletoApoderado(est) : "-",
                est != null ? est.getTelefonoApoderado() : "-",
                m.getAñoLectivo(),
                m.getGrado(),
                m.getCodigoSalon(),
                m.getFechaMatricula()
            };
        }

        ordenarEstudiantes(filas);

        for (int i = 0; i < filas.length; i++) {
            filas[i][0] = i + 1;
            modelo.addRow(filas[i]);
        }
    }

    public static final String[] DIAS = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes"};

    // Dibuja el horario de un salón en cuadrícula: filas = horas, columnas = días
    public static void mostrarHorarioSalon(JTable tabla, List<Horario> horarios, ArregloCursos cursos) {
        String[] titulos = {"Hora", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla.setModel(modelo);

        // 1) Franjas horarias distintas, ordenadas ("07:00 - 08:00", "08:00 - 09:00", ...)
        TreeSet<String> franjas = new TreeSet<>();
        for (Horario h : horarios) {
            franjas.add(h.getHoraInicio() + " - " + h.getHoraFin());
        }

        // 2) Una fila por franja; en cada día se coloca el nombre del curso
        for (String franja : franjas) {
            Object[] fila = new Object[titulos.length];
            fila[0] = franja;
            for (int d = 0; d < DIAS.length; d++) {
                StringBuilder celda = new StringBuilder();
                for (Horario h : horarios) {
                    String franjaH = h.getHoraInicio() + " - " + h.getHoraFin();
                    if (franjaH.equals(franja) && DIAS[d].equalsIgnoreCase(h.getDia().trim())) {
                        if (celda.length() > 0) {
                            celda.append(" / ");
                        }
                        celda.append(nombreCurso(cursos, h.getCodigoCurso()));
                    }
                }
                fila[d + 1] = celda.toString();
            }
            modelo.addRow(fila);
        }
    }

    private static String nombreCurso(ArregloCursos cursos, String codigoCurso) {
        Curso c = cursos.buscarPorCodigo(codigoCurso);
        return (c != null) ? c.getNombre() : codigoCurso;
    }

    private static String unirNoVacio(String a, String b, String c) {
        StringBuilder sb = new StringBuilder();
        if (a != null && !a.trim().isEmpty()) {
            sb.append(a.trim());
        }
        if (b != null && !b.trim().isEmpty()) {
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(b.trim());
        }
        if (c != null && !c.trim().isEmpty()) {
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(c.trim());
        }
        return sb.toString();
    }

    //ordenamiento de estudiantes (A-Z)
    public static void ordenarEstudiantes(Object[][] filas) {
        if (filas == null || filas.length <= 1) {
            return;
        }
        for (int i = 0; i < filas.length - 1; i++) {
            for (int j = 0; j < filas.length - 1 - i; j++) {
                String nombreA = filas[j][2] != null ? filas[j][2].toString().trim() : "";
                String nombreB = filas[j + 1][2] != null ? filas[j + 1][2].toString().trim() : "";

                int cmp = nombreA.compareToIgnoreCase(nombreB);
                if (cmp == 0) {
                    String dniA = filas[j][1] != null ? filas[j][1].toString() : "";
                    String dniB = filas[j + 1][1] != null ? filas[j + 1][1].toString() : "";
                    cmp = dniA.compareToIgnoreCase(dniB);
                }

                if (cmp > 0) {
                    Object[] temp = filas[j];
                    filas[j] = filas[j + 1];
                    filas[j + 1] = temp;
                }
            }
        }
    }
}
