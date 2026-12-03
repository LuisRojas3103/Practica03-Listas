package excepciones.ed.ito;

/** Se lanza al intentar agregar un elemento a una lista que ya esta llena. */
public class ExcepcionDeListaLlena extends Exception {

    private static final long serialVersionUID = 1L;

    public ExcepcionDeListaLlena(String mensaje) {
        super(mensaje);
    }
}
