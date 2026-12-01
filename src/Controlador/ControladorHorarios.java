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

        ProcesosparaHorarios.LimpiarEntradas(vista);
        lista.MostrarLista(vista.tblHorario, lista);
        cargarBuscador();
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == vista.btnConsultar) {
            String codigoBuscado = ComboUtil.valor(vista.cboBuscarHorario);

            if (codigoBuscado.isEmpty()) {
                encontrado = null;
                lista.MostrarLista(vista.tblHorario, lista);
                return;
            }

            Nodo nodo = lista.BuscarPorCodigo(codigoBuscado);

            if (nodo == null) {
                encontrado = null;
                Mensaje.Mostrar("No se encontró un horario con el código " + codigoBuscado);
                return;
            }

            encontrado = nodo;
            lista.MostrarHorarios(vista.tblHorario, new Horario[]{nodo.hor});
            ProcesosparaHorarios.MostrarHorario(vista, nodo.hor);
        }

        if (e.getSource() == vista.btnEditar) {
            Nodo seleccionado = nodoSeleccionado();
            if (seleccionado == null) {
                Mensaje.Mostrar("Seleccione un horario de la tabla");
                return;
            }
            encontrado = seleccionado;
            ProcesosparaHorarios.MostrarHorario(vista, encontrado.hor);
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

    private void terminarOperacion() {
        lista.MostrarLista(vista.tblHorario, lista);
        ProcesosparaHorarios.LimpiarEntradas(vista);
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
        String codigo = vista.tblHorario.getValueAt(fila, 1).toString();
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
