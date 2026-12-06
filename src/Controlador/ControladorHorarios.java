package Controlador;

import Persistencia.AlmacenarDocentes;
import Persistencia.AlmacenarHorarios;
import Arreglos.ArregloHorarios;
import Entidades.Horario;
import ListasEnlazadas.horario.ListaHorario;
import Procesos.horario.Mensaje;
import ListasEnlazadas.horario.Nodo;
import Procesos.ProcesosparaHorarios;
import Vistas.Paneles.Horarios;
import Vistas.Utilidades.Catalogos;
import Vistas.Utilidades.ComboUtil;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ControladorHorarios implements ActionListener {

    Horarios vista;
    ListaHorario lista;
    Nodo encontrado = null;
    ArregloHorarios arreglo;

    public ControladorHorarios(Horarios vista) {
        this.vista = vista;
        lista = AlmacenarHorarios.Recuperar();

        // Da código a los horarios antiguos que no lo tenían
        lista.AsignarCodigosFaltantes();
        AlmacenarHorarios.Guardar(lista);
        sincronizarArreglo();

        vista.btnGuardar.addActionListener(this);
        vista.btnConsultar.addActionListener(this);
        vista.btnEliminar.addActionListener(this);
        vista.btnCancelar.addActionListener(this);
        vista.btnEditar.addActionListener(this);

        // Al cambiar el curso, se muestra su docente
        vista.cboCurso.addActionListener(e -> ProcesosparaHorarios.MostrarDocenteDelCurso(vista));

        // Al hacer clic en una fila, se muestran sus datos bloqueados
        vista.tblHorario.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarHorarioSeleccionado();
            }
        });

        ProcesosparaHorarios.LimpiarEntradas(vista);
        habilitarEdicion(true);
        lista.MostrarLista(vista.tblHorario, lista);
        cargarBuscador();
    }

    // Carga en el formulario (bloqueado) el horario de la fila seleccionada
    private void mostrarHorarioSeleccionado() {
        Nodo nodo = nodoSeleccionado();
        if (nodo == null) {
            return;   // no hay fila seleccionada
        }
        encontrado = nodo;
        ProcesosparaHorarios.MostrarHorario(vista, nodo.hor);
        ComboUtil.seleccionar(vista.cboBuscarHorario, nodo.hor.getCodigo());
        habilitarEdicion(false);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == vista.btnConsultar) {
            String codigoBuscado = ComboUtil.valor(vista.cboBuscarHorario);

            // La opción "Todos los horarios" vuelve al formulario de registro.
            if (codigoBuscado.isEmpty()) {
                encontrado = null;
                lista.MostrarLista(vista.tblHorario, lista);
                vista.tblHorario.clearSelection();
                ProcesosparaHorarios.LimpiarEntradas(vista);
                habilitarEdicion(true);
                return;
            }

            Nodo nodo = lista.BuscarPorCodigo(codigoBuscado);

            if (nodo == null) {
                Mensaje.Mostrar("No se encontró un horario con el código " + codigoBuscado);
                return;
            }

            encontrado = nodo;
            lista.MostrarHorarios(vista.tblHorario, new Horario[]{nodo.hor});
            vista.tblHorario.clearSelection();
            ProcesosparaHorarios.MostrarHorario(vista, nodo.hor);
            habilitarEdicion(false);
        }

        // Los datos ya están cargados (por clic en la tabla o por Consultar):
        // Editar solo desbloquea los campos
        if (e.getSource() == vista.btnEditar) {
            if (encontrado == null) {
                Mensaje.Mostrar("Seleccione un horario de la tabla o consúltelo primero.");
                return;
            }
            habilitarEdicion(true);
            vista.cboDia.requestFocusInWindow();
        }

        if (e.getSource() == vista.btnEliminar) {
            Nodo aEliminar = nodoSeleccionado();
            if (aEliminar == null) {
                aEliminar = encontrado;
            }
            if (aEliminar != null) {
                int resp = Mensaje.Preguntar("Confirmar!!",
                        "Desea eliminar el horario " + aEliminar.hor.getCodigo()
                        + " del " + aEliminar.hor.getDia()
                        + " " + aEliminar.hor.getHoraInicio() + "-" + aEliminar.hor.getHoraFin()
                        + " (salón " + aEliminar.hor.getCodigoSalon() + ")?");
                if (resp == 0) {
                    lista.EliminarHorario(aEliminar);
                    sincronizarArreglo();
                    AlmacenarHorarios.Guardar(lista);
                    terminarOperacion();
                }
            } else {
                Mensaje.Mostrar("Seleccione un horario de la tabla o realice una búsqueda");
            }
        }

        if (e.getSource() == vista.btnGuardar) {
            try {
                Horario hor = ProcesosparaHorarios.LeerHorario(vista);

                if (!validar(hor, encontrado == null ? null : encontrado.hor)) {
                    return;
                }

                if (encontrado == null) {
                    hor.setCodigo(lista.GenerarCodigo());
                    lista.InsertarAlFinal(new Nodo(hor));
                    Mensaje.Mostrar("Horario registrado. Código: " + hor.getCodigo());
                } else {
                    hor.setCodigo(encontrado.hor.getCodigo());   // conserva el código al editar
                    encontrado.hor = hor;
                    Mensaje.Mostrar("Horario actualizado");
                }

                sincronizarArreglo();
                AlmacenarHorarios.Guardar(lista);
                terminarOperacion();
            } catch (IllegalArgumentException ex) {
                Mensaje.Mostrar(ex.getMessage());
            }
        }

        if (e.getSource() == vista.btnCancelar) {
            encontrado = null;
            ProcesosparaHorarios.LimpiarEntradas(vista);
            habilitarEdicion(true);
            vista.cboBuscarHorario.setSelectedIndex(0);
            lista.MostrarLista(vista.tblHorario, lista);
            vista.tblHorario.clearSelection();
        }
    }

    private boolean validar(Horario hor, Horario ignorar) {
        if (AlmacenarDocentes.Recuperar().BuscarDocente(hor.getDniDocente()) == null) {
            Mensaje.Mostrar("No existe un docente registrado con el DNI " + hor.getDniDocente());
            return false;
        }
        String cruce = arreglo.motivoCruce(hor, ignorar);
        if (cruce != null) {
            Mensaje.Mostrar(cruce);
            return false;
        }
        return true;
    }

    private void habilitarEdicion(boolean habilitar) {
        vista.cboAnio.setEnabled(habilitar);
        vista.cboGrado.setEnabled(habilitar);
        vista.cboDia.setEnabled(habilitar);
        vista.cboSalon.setEnabled(habilitar);
        vista.cboCurso.setEnabled(habilitar);
        vista.spHoraInicio.setEnabled(habilitar);
        vista.spHoraFin.setEnabled(habilitar);
        vista.btnGuardar.setEnabled(habilitar);

        // El docente se asigna automáticamente según el curso.
        vista.cboDocente.setEnabled(false);
    }

    private void terminarOperacion() {
        lista.MostrarLista(vista.tblHorario, lista);
        ProcesosparaHorarios.LimpiarEntradas(vista);
        habilitarEdicion(true);
        cargarBuscador();
        vista.cboBuscarHorario.setSelectedIndex(0);
        encontrado = null;
    }

    // Llena el combo de búsqueda con los horarios actuales
    private void cargarBuscador() {
        ComboUtil.cargar(vista.cboBuscarHorario, Catalogos.horarios(), "Todos los horarios");
    }

    private Nodo nodoSeleccionado() {
        int fila = vista.tblHorario.getSelectedRow();
        if (fila == -1) {
            return null;
        }
        // La columna 1 de la tabla es el código del horario
        int filaModelo = vista.tblHorario.convertRowIndexToModel(fila);
        Object valor = vista.tblHorario.getModel().getValueAt(filaModelo, 1);
        if (valor == null) {
            return null;
        }
        String codigo = valor.toString();
        return lista.BuscarPorCodigo(codigo);
    }

    private void sincronizarArreglo() {
        arreglo = new ArregloHorarios();
        Nodo aux = lista.ini;
        while (aux != null) {
            arreglo.agregar(aux.hor);
            aux = aux.sig;
        }
    }
}
