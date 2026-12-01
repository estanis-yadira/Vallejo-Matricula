package Controlador;

import Persistencia.AlmacenarSalones;
import Persistencia.AlmacenarMatriculas;
import Persistencia.AlmacenarEstudiantes;
import Procesos.MensajeMat;
import Procesos.ProcesoMatriculas;
import Entidades.Matricula;
import Entidades.Salon;
import Entidades.Estudiante;
import Arreglos.ArregloMatriculas;
import Arreglos.ArregloSalones;
import Arreglos.ArregloEstudiantes;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import Persistencia.AlmacenarCursos;
import Persistencia.AlmacenarHorarios;
import Vistas.Paneles.Matriculas;
import Vistas.Utilidades.ComboUtil;

/**
 *
 * @author milag
 */
public class ControladorMatriculas implements ActionListener {

    private final Matriculas vista;
    private ArregloMatriculas arregloMatriculas;
    private ArregloEstudiantes arregloEstudiantes;
    private ArregloSalones arregloSalones;
    private Estudiante estudianteActual; //alumno consultado
    private Matricula matriculaActual;
    private String codigoEnEdicion = null;

    public ControladorMatriculas(Matriculas vista) {
        this.vista = vista;
        recargarDatos();

        this.vista.btnConsultar.addActionListener(this);
        this.vista.btnGuardar.addActionListener(this);
        this.vista.btnCancelar.addActionListener(this);
        this.vista.btnEditar.addActionListener(this);
        this.vista.btnEliminar.addActionListener(this);

        // Cada vez que cambia el salón se redibuja su horario
        this.vista.cboSalon.addActionListener(e -> mostrarHorario());

        limpiarPanel();
    }

    public void recargarDatos() {
        arregloMatriculas = AlmacenarMatriculas.Recuperar();
        arregloEstudiantes = AlmacenarEstudiantes.Recuperar();
        arregloSalones = AlmacenarSalones.Recuperar();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (e.getSource() == vista.btnConsultar) {
            consultarEstudiante();
        } else if (origen == vista.btnEditar) {
            habilitarEdicion();
        } else if (origen == vista.btnGuardar) {
            guardarMatricula();
        } else if (origen == vista.btnEliminar) {
            eliminarMatricula();
        } else if (origen == vista.btnCancelar) {
            cancelar();
        }
    }

    private void consultarEstudiante() {
        recargarDatos();
        String dni = ComboUtil.valor(vista.cboBuscarEstudiante);
        if (dni.isEmpty()) {
            limpiarPanel();
            MensajeMat.Mostrar("Seleccione un estudiante para consultar");
            return;
        }

        Estudiante est = arregloEstudiantes.buscarPorDni(dni);
        if (est == null) {
            limpiarPanel();
            MensajeMat.Mostrar("No se encontró un estudiante registrado con el DNI " + dni);
            return;
        }

        estudianteActual = est;
        String anio = vista.cbAñoLectivo.getSelectedItem().toString();
        matriculaActual = arregloMatriculas.buscarPorDniAño(dni, anio);
        mostrarEstadoAlumno();
    }

    // Pinta el panel según si el alumno consultado tiene o no matrícula
    private void mostrarEstadoAlumno() {
        if (matriculaActual != null) {
            vista.cbAñoLectivo.setSelectedItem(matriculaActual.getAñoLectivo());
            vista.cbGrado.setSelectedItem(matriculaActual.getGrado());
            ComboUtil.seleccionar(vista.cboSalon, matriculaActual.getCodigoSalon());
            vista.txtFechaMatricula.setText(matriculaActual.getFechaMatricula());
            bloquearCampos(true);
            vista.btnEditar.setEnabled(true);
            vista.btnEliminar.setEnabled(true);
        } else {
            vaciarCampos(false);   // conserva el año lectivo consultado
            bloquearCampos(false);
            vista.btnEditar.setEnabled(false);
            vista.btnEliminar.setEnabled(false);
        }
        actualizarTarjetaEstudiante(estudianteActual, matriculaActual);
        mostrarHorario();
    }

    private void habilitarEdicion() {
        if (matriculaActual == null) {
            return;
        }
        bloquearCampos(false);
        vista.btnEditar.setEnabled(false);
    }

    private void cancelar() {
        if (estudianteActual == null) {
            limpiarPanel();
        } else {
            mostrarEstadoAlumno();   // descarta los cambios y vuelve a lo guardado
        }
    }

    private void guardarMatricula() {
        if (estudianteActual == null) {
            MensajeMat.Mostrar("Primero consulte a un estudiante");
            return;
        }
        recargarDatos();

        String dni = estudianteActual.getDni();
        String anio = vista.cbAñoLectivo.getSelectedItem().toString().trim();
        String grado = vista.cbGrado.getSelectedItem().toString().trim();
        String codigoSalon = ComboUtil.valor(vista.cboSalon);
        String fecha = vista.txtFechaMatricula.getText().trim();

        if (codigoSalon.isEmpty()) {
            MensajeMat.Mostrar("Seleccione el salón");
            return;
        }
        if (fecha.isEmpty() || fecha.contains(" ")) {   // máscara incompleta
            fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }

        Salon salon = arregloSalones.buscarPorCodigo(codigoSalon);
        if (salon == null) {
            MensajeMat.Mostrar("No existe un salón registrado con el código " + codigoSalon);
            return;
        }
        if (!salon.getGrado().trim().equalsIgnoreCase(grado)) {
            MensajeMat.Mostrar("El salón " + codigoSalon + " pertenece a " + salon.getGrado()
                    + ", no coincide con el grado seleccionado (" + grado + ")");
            return;
        }

        // Al editar, la propia matrícula no cuenta para la capacidad.
        // Se busca de nuevo porque recargarDatos() creó objetos nuevos.
        Matricula ignorar = (matriculaActual != null)
                ? arregloMatriculas.buscarPorCodigo(matriculaActual.getCodigoMatricula())
                : null;
        int ocupados = arregloMatriculas.contMatriculadosSalonAño(codigoSalon, anio, ignorar);
        if (ocupados >= salon.getCapacidad()) {
            MensajeMat.Mostrar("El salón " + codigoSalon + " alcanzó su capacidad máxima ("
                    + salon.getCapacidad() + ") para el año " + anio);
            return;
        }

        // Punto 5: aviso si el salón no tiene horarios registrados
        if (AlmacenarHorarios.Recuperar().buscarPorSalon(codigoSalon).isEmpty()) {
            int resp = MensajeMat.Preguntar("Salón sin horario",
                    "El salón " + codigoSalon + " no tiene horarios registrados.\n"
                    + "¿Desea guardar la matrícula de todos modos?");
            if (resp != 0) {
                return;
            }
        }

        if (matriculaActual == null) {
            // ---- REGISTRAR NUEVA ----
            if (arregloMatriculas.buscarPorDniAño(dni, anio) != null) {
                MensajeMat.Mostrar("El estudiante ya cuenta con matrícula registrada en el año " + anio);
                return;
            }
            String nuevoCodigo = ProcesoMatriculas.generarCodigo(arregloMatriculas, anio);
            Matricula nueva = new Matricula(nuevoCodigo, dni, anio, grado, codigoSalon, fecha, "MATRICULADO");
            if (!arregloMatriculas.agregar(nueva)) {
                MensajeMat.Mostrar("No se pudo registrar la matrícula");
                return;
            }
            matriculaActual = nueva;
            MensajeMat.Mostrar("Matrícula registrada con código " + nuevoCodigo);
        } else {
            // ---- ACTUALIZAR EXISTENTE ----
            String codigo = matriculaActual.getCodigoMatricula();
            Matricula actualizada = new Matricula(codigo, dni, anio, grado, codigoSalon, fecha,
                    matriculaActual.getEstado());
            if (!arregloMatriculas.actualizar(codigo, actualizada)) {
                MensajeMat.Mostrar("No se pudo actualizar la matrícula (verifique duplicidad por año lectivo)");
                return;
            }
            matriculaActual = actualizada;
            MensajeMat.Mostrar("Matrícula " + codigo + " actualizada");
        }

        AlmacenarMatriculas.Guardar(arregloMatriculas);
        mostrarEstadoAlumno();   // vuelve a bloquear los campos
    }

    private void eliminarMatricula() {
        if (matriculaActual == null) {
            MensajeMat.Mostrar("El estudiante no tiene una matrícula para eliminar");
            return;
        }
        String codigo = matriculaActual.getCodigoMatricula();
        int resp = MensajeMat.Preguntar("Confirmar eliminación",
                "¿Desea eliminar la matrícula " + codigo + " de "
                + ProcesoMatriculas.nombreCompletoEstudiante(estudianteActual) + "?");
        if (resp != 0) {
            return;
        }

        recargarDatos();
        if (!arregloMatriculas.eliminar(codigo)) {
            MensajeMat.Mostrar("No se pudo eliminar la matrícula " + codigo);
            return;
        }
        AlmacenarMatriculas.Guardar(arregloMatriculas);
        matriculaActual = null;
        MensajeMat.Mostrar("Matrícula eliminada");
        mostrarEstadoAlumno();   // campos vacíos y editables
    }

    private void actualizarTarjetaEstudiante(Estudiante est, Matricula mat) {
        String anio = vista.cbAñoLectivo.getSelectedItem() != null
                ? vista.cbAñoLectivo.getSelectedItem().toString()
                : "2026";

        vista.lblApoderado.setText("Apoderado:");

        if (est == null) {
            vista.lblEstudiante.setText("Nombre del estudiante");
            vista.lblNombreApod.setText("Nombre del apoderado");
            vista.btnEstado.setText("Sin matrícula " + anio);
            return;
        }

        vista.lblEstudiante.setText(ProcesoMatriculas.nombreCompletoEstudiante(est));
        String apo = ProcesoMatriculas.nombreCompletoApoderado(est);
        vista.lblNombreApod.setText(apo.isEmpty() ? "No registrado" : apo);

        if (mat != null) {
            vista.btnEstado.setText("Matriculado " + anio + " (" + mat.getGrado() + ")");
        } else {
            vista.btnEstado.setText("Sin matrícula " + anio);
        }
    }

    private void mostrarHorario() {
        String codigoSalon = ComboUtil.valor(vista.cboSalon);
        ProcesoMatriculas.mostrarHorarioSalon(
                vista.tblHorario,
                AlmacenarHorarios.Recuperar().buscarPorSalon(codigoSalon),
                AlmacenarCursos.Recuperar());
    }

    private void bloquearCampos(boolean bloquear) {
        vista.cbAñoLectivo.setEnabled(!bloquear);
        vista.cbGrado.setEnabled(!bloquear);
        vista.cboSalon.setEnabled(!bloquear);
        vista.txtFechaMatricula.setEnabled(!bloquear);
        vista.btnGuardar.setEnabled(!bloquear);
    }

    private void vaciarCampos(boolean reiniciarAnio) {
        if (reiniciarAnio && vista.cbAñoLectivo.getItemCount() > 0) {
            vista.cbAñoLectivo.setSelectedIndex(0);
        }
        if (vista.cbGrado.getItemCount() > 0) {
            vista.cbGrado.setSelectedIndex(0);
        }
        if (vista.cboSalon.getItemCount() > 0) {
            vista.cboSalon.setSelectedIndex(0);
        }
        vista.txtFechaMatricula.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    }

    // Estado inicial: ningún alumno consultado
    private void limpiarPanel() {
        estudianteActual = null;
        matriculaActual = null;
        vaciarCampos(true);
        bloquearCampos(false);
        vista.btnEditar.setEnabled(false);
        vista.btnEliminar.setEnabled(false);
        actualizarTarjetaEstudiante(null, null);
        mostrarHorario();
    }
}
