package listas.ed.ito;

/**
 * Nodo de la lista enlazada: guarda un elemento y la referencia al siguiente nodo.
 * El ultimo nodo de la lista tiene {@code sig == null}.
 *
 * <pre>
 *   [ item | sig ] --> [ item | sig ] --> [ item | null ]
 * </pre>
 *
 * @param <E> tipo del elemento guardado
 */
public class Nodo<E> {

    private E item;
    private Nodo<E> sig;

    public Nodo(E item) {
        this(item, null);
    }

    public Nodo(E item, Nodo<E> sig) {
        this.item = item;
        this.sig = sig;
    }

    public E getItem() {
        return item;
    }

    public Nodo<E> getSig() {
        return sig;
    }

    public void setSig(Nodo<E> sig) {
        this.sig = sig;
    }
}
