
package Controlador;

import Persistencia.AlmacenarMatriculas;
import Persistencia.AlmacenarEstudiantes;
import Procesos.ExportarReportes;
import Procesos.MensajeMat;
import Procesos.ProcesoMatriculas;
import Arreglos.ArregloMatriculas;
import Arreglos.ArregloEstudiantes;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import Vistas.Paneles.*;
import Vistas.Utilidades.ComboUtil;

/**
 *
 * @author milag
 */
public class ControladorReportes implements ActionListener {
   private final Reportes vista;
    private ArregloMatriculas arregloMatriculas;
    private ArregloEstudiantes arregloEstudiantes;

    public ControladorReportes(Reportes vista) {
        this.vista = vista;
        recargarDatos();

        this.vista.btnConsulta.addActionListener(this);
        this.vista.btnExportarPdf.addActionListener(this);
        this.vista.btnExportarExcel.addActionListener(this);

        cargarReporte(false);
    }

    public void recargarDatos() {
        arregloMatriculas = AlmacenarMatriculas.Recuperar();
        arregloEstudiantes = AlmacenarEstudiantes.Recuperar();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnConsulta) {
            cargarReporte(true);
        } else if (e.getSource() == vista.btnExportarPdf) {
            System.out.println("Clic en PDF");
            ExportarReportes.exportarAPdf(
                    vista, vista.tblReportes, "Reporte de Estudiantes Matriculados");
        } else if (e.getSource() == vista.btnExportarExcel) {
            System.out.println("Clic en Excel");
            ExportarReportes.exportarAExcel(vista, vista.tblReportes);
        }
    }

    public void cargarReporte(boolean mostrarAvisoSiVacio) {
        recargarDatos();

        String anio = vista.cbAñoLectivo.getSelectedItem() != null
                ? vista.cbAñoLectivo.getSelectedItem().toString().trim() : "Todos";
        String grado = vista.cbGrado.getSelectedItem() != null
                ? vista.cbGrado.getSelectedItem().toString().trim() : "Todos";
        String salon = ComboUtil.valor(vista.cboSalon);

        ProcesoMatriculas.mostrarReporte(
                vista.tblReportes, arregloMatriculas, arregloEstudiantes, anio, grado, salon);

        if (mostrarAvisoSiVacio && vista.tblReportes.getRowCount() == 0) {
            MensajeMat.Mostrar("No se encontraron matrículas con los filtros seleccionados");
        }
    }
}
