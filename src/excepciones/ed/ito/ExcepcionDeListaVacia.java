package excepciones.ed.ito;

/** Se lanza al intentar consultar o eliminar un elemento de una lista vacia. */
public class ExcepcionDeListaVacia extends Exception {

    private static final long serialVersionUID = 1L;

    public ExcepcionDeListaVacia(String mensaje) {
        super(mensaje);
    }
}
