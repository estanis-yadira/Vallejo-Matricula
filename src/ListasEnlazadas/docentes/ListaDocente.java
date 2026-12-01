
package ListasEnlazadas.docentes;

import static Persistencia.AlmacenarDocentes.archivo;
import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.io.Serializable;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class ListaDocente implements Serializable{
    public Nodo ini;
    public Nodo fin;
    public ListaDocente(){
        ini=fin=null;
    }

 public void MostrarLista(JTable tabla, ListaDocente lista){
        String titulos[]={"N.º","DNI","Nombres","Apellido P.","Apellido M.", "Especialidad", "Correo", "Teléfono", "Dirección"};
        
DefaultTableModel mt = new DefaultTableModel(null, titulos) {
    @Override
    public boolean isCellEditable(int fila, int columna) {
        return false;
    }
};

        tabla.setModel(mt);
        int num=0;
        Nodo aux=lista.ini;
        while(aux!=null){
            num++;
            mt.addRow(aux.doc.Registro(num));
            aux=aux.sig;
        }
    } 
 
  public void InsertarAlFinal(Nodo nuevo){
        if(ini==null && fin==null){
            ini=fin=nuevo;
        }else{
            fin.sig=nuevo;
        }
        fin=nuevo;
        fin.sig=null;
    }
 
    public Nodo BuscarDocente(String dniBuscado){
        Nodo aux=ini;
        while(aux!=null && !dniBuscado.equals(aux.doc.getDni())){
            aux=aux.sig;
        }
        return aux;
    }//fin buscar
    
   
    public void EliminarDocente(Nodo actual) {
    if (actual == null || ini == null) return;
    if (ini == actual) {
        ini = actual.sig;
        if (ini == null) fin = null;
    } else {
        Nodo anterior = ini;
        while (anterior != null && anterior.sig != actual) {
            anterior = anterior.sig;
        }
        if (anterior != null) {
            anterior.sig = actual.sig;
            if (fin == actual) fin = anterior;
        }
    }
}//fin eliminar
    
    
}

