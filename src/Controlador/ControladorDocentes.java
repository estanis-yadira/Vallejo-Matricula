package Controlador;

import Arreglos.ArregloDocentes;
import Persistencia.AlmacenarDocentes;
import Entidades.Docente;
import ListasEnlazadas.docentes.ListaDocente;
import Procesos.docente.Mensaje;
import ListasEnlazadas.docentes.Nodo;
import Procesos.ProcesosparaDocentes;
import java.awt.event.ActionListener;
import Vistas.Paneles.Docentes;
import Vistas.Utilidades.Catalogos;
import Vistas.Utilidades.ComboUtil;
import java.awt.event.ActionEvent;

public class ControladorDocentes implements ActionListener {

    Docentes vista;
    Docente doc;
    ListaDocente lista;
    Nodo encontrado = null;
    ArregloDocentes arreglo;

    public ControladorDocentes(Docentes vista) {
        this.vista = vista;
        lista = AlmacenarDocentes.Recuperar();
        sincronizarArreglo();

        vista.btnGuardar.addActionListener(this);
        vista.btnConsultar.addActionListener(this);
        vista.btnEliminar.addActionListener(this);
        vista.btnCancelar.addActionListener(this);
        vista.btnEditar.addActionListener(this);

        // Al hacer clic en una fila, se muestran sus datos bloqueados
        vista.tblDocente.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDocenteSeleccionado();
            }
        });

        ProcesosparaDocentes.LimpiarEntradas(vista);
        lista.MostrarLista(vista.tblDocente, lista);
        cargarBuscador();
    }

    // Carga en el formulario (bloqueado) al docente de la fila seleccionada
    private void mostrarDocenteSeleccionado() {
        int fila = vista.tblDocente.getSelectedRow();
        if (fila == -1) {
            return;   // se limpió la selección: no hacer nada
        }
        int filaModelo = vista.tblDocente.convertRowIndexToModel(fila);
        String dni = vista.tblDocente.getModel().getValueAt(filaModelo, 1).toString();

        Nodo nodo = lista.BuscarDocente(dni);
        if (nodo == null) {
            return;
        }

        encontrado = nodo;
        ProcesosparaDocentes.MostrarDocentes(vista, nodo.doc);
        ComboUtil.seleccionar(vista.cboBuscarDocente, dni);
        habilitarEdicion(false);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == vista.btnConsultar) {
            String dniBuscado = ComboUtil.valor(vista.cboBuscarDocente);

            if (dniBuscado.isEmpty()) {
                Mensaje.Mostrar("Seleccione un docente para consultar");
                return;
            }

            Docente docenteEncontrado = arreglo.buscarPorDni(dniBuscado);
            Nodo nodo = lista.BuscarDocente(dniBuscado);

            if (docenteEncontrado == null || nodo == null) {
                Mensaje.Mostrar("No se encontró al docente seleccionado");
                return;
            }

            encontrado = nodo;
            vista.tblDocente.clearSelection();
            ProcesosparaDocentes.MostrarDocentes(vista, docenteEncontrado);
            habilitarEdicion(false);
        }

        // Los datos ya están cargados (por clic en la tabla o por Consultar):
        // Editar solo desbloquea los campos
        if (e.getSource() == vista.btnEditar) {
            if (encontrado == null) {
                Mensaje.Mostrar("Seleccione un docente de la tabla o consúltelo primero");
                return;
            }
            habilitarEdicion(true);
            vista.txtNombreDocente.requestFocusInWindow();
        }

        if (e.getSource() == vista.btnEliminar) {
            if (encontrado != null) {
                int resp = Mensaje.Preguntar("Confirmar!!",
                        "Desea eliminar al docente con DNI: " + encontrado.doc.getDni());
                if (resp == 0) {
                    lista.EliminarDocente(encontrado);
                    sincronizarArreglo();
                    AlmacenarDocentes.Guardar(lista);
                    lista.MostrarLista(vista.tblDocente, lista);   // <- refrescar
                    ProcesosparaDocentes.LimpiarEntradas(vista);
                    habilitarEdicion(true);
                    cargarBuscador();
                    encontrado = null;
                }
            } else {
                Mensaje.Mostrar("Debe de realizar una búsqueda");
            }
        }
        if (e.getSource() == vista.btnGuardar) {
            try {
                Docente doc = ProcesosparaDocentes.LeerDocente(vista);

                if (encontrado == null) {
                    // REGISTRO NUEVO
                    if (lista.BuscarDocente(doc.getDni()) != null) {
                        Mensaje.Mostrar("Ya existe un docente con el DNI " + doc.getDni());
                        return;
                    }
                    lista.InsertarAlFinal(new Nodo(doc));
                    Mensaje.Mostrar("Docente registrado");
                } else {
                    // ACTUALIZAR EL YA GUARDADO
                    Nodo repetido = lista.BuscarDocente(doc.getDni());
                    if (repetido != null && repetido != encontrado) {
                        Mensaje.Mostrar("Ya existe otro docente con el DNI " + doc.getDni());
                        return;
                    }
                    encontrado.doc = doc;
                    Mensaje.Mostrar("Docente actualizado");
                }

                sincronizarArreglo();
                AlmacenarDocentes.Guardar(lista);
                lista.MostrarLista(vista.tblDocente, lista);
                ProcesosparaDocentes.LimpiarEntradas(vista);
                habilitarEdicion(true);
                cargarBuscador();
                encontrado = null;

            } catch (NumberFormatException ex) {
                Mensaje.Mostrar("El teléfono debe ser numérico");
            }

        }
        if (e.getSource() == vista.btnCancelar) {
            encontrado = null;
            ProcesosparaDocentes.LimpiarEntradas(vista);
            habilitarEdicion(true);
            vista.cboBuscarDocente.setSelectedIndex(0);
            vista.tblDocente.clearSelection();
        }
    }

    private void habilitarEdicion(boolean habilitar) {
        vista.txtDniDocente.setEditable(habilitar);
        vista.txtNombreDocente.setEditable(habilitar);
        vista.txtApellidoDocente.setEditable(habilitar);
        vista.txtApellido2Docente.setEditable(habilitar);
        vista.txtEspecialidad.setEditable(habilitar);
        vista.txtCorreo.setEditable(habilitar);
        vista.txtTelefono.setEditable(habilitar);
        vista.txtDireccion.setEditable(habilitar);

        vista.btnGuardar.setEnabled(habilitar);
    }

    // Llena el combo con los docentes guardados y lo deja en "Seleccione un docente"
    private void cargarBuscador() {
        ComboUtil.cargar(vista.cboBuscarDocente, Catalogos.docentes(), "Seleccione un docente");
        vista.cboBuscarDocente.setSelectedIndex(0);
    }

    private void sincronizarArreglo() {
        arreglo = new ArregloDocentes();

        Nodo aux = lista.ini;

        while (aux != null) {
            arreglo.agregar(aux.doc);
            aux = aux.sig;
        }
    }
}
