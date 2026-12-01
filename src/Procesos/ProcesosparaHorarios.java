package Procesos;

import Entidades.Horario;
import Vistas.Paneles.Horarios;
import java.text.ParseException;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JSpinner;
import Vistas.Utilidades.ComboUtil;
import Persistencia.AlmacenarCursos;
import Entidades.Curso;

public class ProcesosparaHorarios {

    public static void LimpiarEntradas(Horarios h) {
        h.cboAnio.setSelectedIndex(0);
        h.cboDia.setSelectedIndex(0);
        h.cboGrado.setSelectedIndex(0);
        h.cboDocente.setSelectedIndex(0);
        h.cboSalon.setSelectedIndex(0);
        h.cboCurso.setSelectedIndex(0);
        h.spHoraInicio.setValue(horaADate(7, 0));
        h.spHoraFin.setValue(horaADate(8, 0));
    }

    // Muestra en el combo (bloqueado) el docente que dicta el curso elegido
    public static void MostrarDocenteDelCurso(Horarios h) {
        String codigoCurso = ComboUtil.valor(h.cboCurso);
        Curso curso = AlmacenarCursos.Recuperar().buscarPorCodigo(codigoCurso);
        String dni = (curso != null && curso.getDniDocente() != null) ? curso.getDniDocente() : "";
        ComboUtil.seleccionar(h.cboDocente, dni);   // "" deja el texto "Docente del curso"
    }

    public static Horario LeerHorario(Horarios h) {
        String salon = ComboUtil.valor(h.cboSalon);
        String curso = ComboUtil.valor(h.cboCurso);

        if (salon.isEmpty()) {
            throw new IllegalArgumentException("Seleccione el salón");
        }
        if (curso.isEmpty()) {
            throw new IllegalArgumentException("Seleccione el curso");
        }

        // El curso debe existir
        Curso c = AlmacenarCursos.Recuperar().buscarPorCodigo(curso);
        if (c == null) {
            throw new IllegalArgumentException("El curso " + curso + " ya no existe");
        }

        // El curso debe ser del grado seleccionado
        String grado = h.cboGrado.getSelectedItem().toString();
        if (c.getGrado() == null || !c.getGrado().trim().equalsIgnoreCase(grado.trim())) {
            throw new IllegalArgumentException("El curso " + c.getNombre() + " es de "
                    + c.getGrado() + ", no de " + grado.trim());
        }

        // El docente se toma del curso, no del combo
        String dni = (c.getDniDocente() == null) ? "" : c.getDniDocente().trim();
        if (dni.isEmpty()) {
            throw new IllegalArgumentException("El curso " + c.getNombre()
                    + " no tiene docente asignado. Asígnelo en el panel Cursos");
        }

        LocalTime inicio = leerHora(h.spHoraInicio);
        LocalTime fin = leerHora(h.spHoraFin);
        if (!inicio.isBefore(fin)) {
            throw new IllegalArgumentException("La hora de inicio debe ser menor que la hora de fin");
        }

        Horario hor = new Horario();
        hor.setAnio(h.cboAnio.getSelectedItem().toString());
        hor.setGrado(h.cboGrado.getSelectedItem().toString());
        hor.setDia(h.cboDia.getSelectedItem().toString());
        hor.setDniDocente(dni);
        hor.setCodigoSalon(salon);
        hor.setCodigoCurso(curso);
        hor.setHoraInicio(inicio.toString());
        hor.setHoraFin(fin.toString());
        return hor;
    }

    public static void MostrarHorario(Horarios h, Horario hor) {
        h.cboAnio.setSelectedItem(hor.getAnio());
        h.cboGrado.setSelectedItem(hor.getGrado());   // primero el grado: recarga sus cursos
        h.cboDia.setSelectedItem(hor.getDia());
        ComboUtil.seleccionar(h.cboSalon, hor.getCodigoSalon());
        ComboUtil.seleccionar(h.cboCurso, hor.getCodigoCurso());
        MostrarDocenteDelCurso(h);
        LocalTime i = LocalTime.parse(hor.getHoraInicio());
        LocalTime f = LocalTime.parse(hor.getHoraFin());
        h.spHoraInicio.setValue(horaADate(i.getHour(), i.getMinute()));
        h.spHoraFin.setValue(horaADate(f.getHour(), f.getMinute()));
    }

    private static LocalTime leerHora(JSpinner sp) {
        try {
            sp.commitEdit();
        } catch (ParseException ex) {
            throw new IllegalArgumentException("Hora inválida, use el formato HH:mm");
        }
        Date d = (Date) sp.getValue();
        LocalTime t = d.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
        return LocalTime.of(t.getHour(), t.getMinute());
    }

    public static Date horaADate(int hora, int minuto) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, hora);
        c.set(Calendar.MINUTE, minuto);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }
}