package Vistas.Utilidades;

import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;

public class ComboUtil {

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void cargar(JComboBox combo, List<Opcion> opciones, String placeholder) {
        String valorPrevio = valor(combo);

        combo.removeAllItems();
        combo.addItem(new Opcion("", placeholder));
        for (Opcion o : opciones) {
            combo.addItem(o);
        }

        seleccionar(combo, valorPrevio);
    }

    @SuppressWarnings("rawtypes")
    public static void seleccionar(JComboBox combo, String valor) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Object item = combo.getItemAt(i);
            if (item instanceof Opcion && ((Opcion) item).getValor().equals(valor)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        if (combo.getItemCount() > 0) {
            combo.setSelectedIndex(0);
        }
    }

    @SuppressWarnings("rawtypes")
    public static String valor(JComboBox combo) {
        Object item = combo.getSelectedItem();
        return (item instanceof Opcion) ? ((Opcion) item).getValor() : "";
    }

    // Ejecuta la acción ahora y cada vez que el panel se vuelve a mostrar
    public static void alMostrar(JPanel panel, Runnable accion) {
        accion.run();
        panel.addAncestorListener(new AncestorListener() {
            @Override public void ancestorAdded(AncestorEvent e) { accion.run(); }
            @Override public void ancestorRemoved(AncestorEvent e) {}
            @Override public void ancestorMoved(AncestorEvent e) {}
        });
    }
}