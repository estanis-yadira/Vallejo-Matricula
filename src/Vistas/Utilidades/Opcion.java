package Vistas.Utilidades;

public class Opcion {
    private final String valor;
    private final String texto;

    public Opcion(String valor, String texto) {
        this.valor = valor;
        this.texto = texto;
    }

    public String getValor() { return valor; }

    @Override
    public String toString() { return texto; }
}