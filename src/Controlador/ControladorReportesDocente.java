package Controlador;

import Persistencia.AlmacenarCursos;
import Arreglos.ArregloCursos;
import Entidades.Curso;
import Persistencia.AlmacenarDocentes;
import Entidades.Docente;
import Persistencia.AlmacenarHorarios;
import Entidades.Horario;
import Procesos.MensajeMat;
import Vistas.Paneles.ReportesDocentes;
import Vistas.Utilidades.Catalogos;
import Vistas.Paneles.*;
import Procesos.*;
import Vistas.Utilidades.ComboUtil;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author yadie
 */
public class ControladorReportesDocente implements ActionListener {

    private static final String[] TITULOS = {
        "N.º", "Nombres", "Apellidos", "Curso", "Grado", "Salón", "Día", "Hora inicio", "Hora fin"
    };

    private final ReportesDocentes vista;

    public ControladorReportesDocente(ReportesDocentes vista) {
        this.vista = vista;
        this.vista.btnConsulta.addActionListener(this);
        this.vista.btnPdf.addActionListener(this);
        this.vista.btnExcel.addActionListener(this);
        // Llena el combo y el reporte ahora, y cada vez que se muestra el panel
        ComboUtil.alMostrar(vista, () -> {
            ComboUtil.cargar(vista.cbDocente, Catalogos.docentes(), "Todos los docentes");
            cargarReporte(false);
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnConsulta) {
            cargarReporte(true);
            } else if (e.getSource() == vista.btnPdf) {
                ExportarReportes.exportarAPdf(
                    vista, vista.tblCursos, "Reporte de Cursos por Docente", "Reporte_Cursos_Docente");
        } else if (e.getSource() == vista.btnExcel) {
            ExportarReportes.exportarAExcel(vista, vista.tblCursos, "Reporte_Cursos_Docente");
        }
    }

    private void cargarReporte(boolean avisarSiVacio) {
        String dni = ComboUtil.valor(vista.cbDocente);
        String anio = vista.cbAñoLectivo.getSelectedItem() != null
                ? vista.cbAñoLectivo.getSelectedItem().toString().trim() : "";

        DefaultTableModel modelo = new DefaultTableModel(null, TITULOS) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        vista.tblCursos.setModel(modelo);

        ArregloCursos cursos = AlmacenarCursos.Recuperar();
        var docentes = AlmacenarDocentes.Recuperar();
        int n = 0;

        for (Horario h : AlmacenarHorarios.Recuperar().ObtenerTodos()) {
            boolean coincideDocente = dni.isEmpty() || h.getDniDocente().equals(dni);
            boolean coincideAnio = h.getAnio().equals(anio);

            if (coincideDocente && coincideAnio) {
                Curso c = cursos.buscarPorCodigo(h.getCodigoCurso());

                // Se busca el docente de ESTE horario por su DNI
                var nodo = docentes.BuscarDocente(h.getDniDocente());
                Docente d = (nodo != null) ? nodo.doc : null;

                n++;
                modelo.addRow(new Object[]{
                    n,
                    d != null ? d.getNombre() : "No registrado",
                    d != null ? (d.getApellidoP() + " " + d.getApellidoM()).trim() : "-",
                    c != null ? c.getNombre() : "No registrado",
                    h.getGrado(),
                    h.getCodigoSalon(),
                    h.getDia(),
                    h.getHoraInicio(),
                    h.getHoraFin()
                });
            }
        }
        if (n == 0 && avisarSiVacio) {
            MensajeMat.Mostrar("No se encontraron cursos para el docente y año seleccionados");
        }
    }
}
