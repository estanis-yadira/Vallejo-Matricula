package Vistas.Utilidades;

import java.util.ArrayList;
import java.util.List;
import Entidades.Curso;
import Persistencia.AlmacenarCursos;
import Persistencia.AlmacenarDocentes;
import Entidades.Docente;
import ListasEnlazadas.docentes.ListaDocente;
import ListasEnlazadas.docentes.Nodo;
import Persistencia.AlmacenarHorarios;
import Entidades.Horario;
import Persistencia.AlmacenarSalones;
import Entidades.Salon;
import Persistencia.AlmacenarEstudiantes;
import Entidades.Estudiante;

public class Catalogos {

    public static List<Opcion> docentes() {
        List<Opcion> lista = new ArrayList<>();
        ListaDocente docentes = AlmacenarDocentes.Recuperar();

        Nodo nodo = docentes.ini;
        while (nodo != null) {
            Docente d = nodo.doc;
            lista.add(new Opcion(
                    d.getDni(),
                    d.getApellidoP() + ", " + d.getNombre() + " (" + d.getDni() + ")"
            ));
            nodo = nodo.sig;
        }
        return lista;
    }

    public static List<Opcion> cursos() {
        List<Opcion> lista = new ArrayList<>();
        for (Curso c : AlmacenarCursos.Recuperar().obtenerTodos()) {
            lista.add(new Opcion(
                    c.getCodigo(),
                    c.getCodigo() + " - " + c.getNombre()
            ));
        }
        return lista;
    }

    // Solo los cursos de un grado
    public static List<Opcion> cursosPorGrado(String grado) {
        List<Opcion> lista = new ArrayList<>();
        String buscado = (grado == null) ? "" : grado.trim();
        for (Curso c : AlmacenarCursos.Recuperar().obtenerTodos()) {
            if (c.getGrado() != null && c.getGrado().trim().equalsIgnoreCase(buscado)) {
                lista.add(new Opcion(
                        c.getCodigo(),
                        c.getCodigo() + " - " + c.getNombre()
                ));
            }
        }
        return lista;
    }

    public static List<Opcion> salones() {
        List<Opcion> lista = new ArrayList<>();
        for (Salon s : AlmacenarSalones.Recuperar().obtenerTodos()) {
            lista.add(new Opcion(
                    s.getCodigo(), // ← AJUSTAR
                    s.getCodigo() + " - " + s.getGrado() + " " + s.getSeccion()
            ));
        }
        return lista;
    }

    public static List<Opcion> horarios() {
        List<Opcion> lista = new ArrayList<>();

        for (Horario h : AlmacenarHorarios.Recuperar().ObtenerTodos()) {
            lista.add(new Opcion(
                    h.getCodigo(),
                    h.getCodigo() + " - " + h.getGrado() + " - " + h.getDia() + " "
                    + h.getHoraInicio() + "/" + h.getHoraFin() + " (" + h.getCodigoSalon() + ")"
            ));
        }
        return lista;
    }

    public static List<Opcion> estudiantes() {
        List<Opcion> lista = new ArrayList<>();
        for (Estudiante e : AlmacenarEstudiantes.Recuperar().obtenerTodos()) {
            lista.add(new Opcion(
                    e.getDni(),
                    e.getApellidoP() + " " + e.getApellidoM() + ", " + e.getNombre() + " (" + e.getDni() + ")"
            ));
        }
        return lista;
    }
}
