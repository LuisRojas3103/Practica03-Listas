package interfaces.ed.ito;

import excepciones.ed.ito.ExcepcionDeListaLlena;
import excepciones.ed.ito.ExcepcionDeListaVacia;

/**
 * Operaciones del TDA Lista (interfaz vista en clase, punto 1 de la practica).
 *
 * <p>Una lista es una coleccion ORDENADA de elementos del mismo tipo: cada elemento
 * ocupa una posicion. Las posiciones se cuentan desde 0 (como en los arreglos de Java).</p>
 *
 * <p>Se implementa de dos formas:</p>
 * <ul>
 *   <li>{@code ListaEstatica}: memoria estatica (arreglo de tamano fijo).</li>
 *   <li>{@code ListaEnlazada}: memoria dinamica (nodos enlazados).</li>
 * </ul>
 *
 * @param <E> tipo de los elementos almacenados
 */
public interface Lista<E> {

    /** Agrega un elemento al final. */
    public void addLast(E item) throws ExcepcionDeListaLlena;

    /** Agrega un elemento al inicio (posicion 0). */
    public void addFirst(E item) throws ExcepcionDeListaLlena;

    /** Agrega un elemento en la posicion {@code i} (0 .. size). */
    public void addEnesima(E item, int i) throws ExcepcionDeListaLlena;

    /** Agrega un elemento en orden ascendente (supone que la lista ya esta ordenada). */
    public void addOrd(E item) throws ExcepcionDeListaLlena;

    /** Elimina y regresa el ultimo elemento. */
    public E removeLast() throws ExcepcionDeListaVacia;

    /** Elimina y regresa el primer elemento. */
    public E removeFirst() throws ExcepcionDeListaVacia;

    /** Elimina y regresa el elemento de la posicion {@code i} (0 .. size-1). */
    public E removeEnesima(int i) throws ExcepcionDeListaVacia;

    /** Elimina la primera aparicion de {@code item}; regresa el elemento o null si no esta. */
    public E removeItem(E item) throws ExcepcionDeListaVacia;

    /** Regresa, sin eliminarlo, el primer elemento. */
    public E first() throws ExcepcionDeListaVacia;

    /** Regresa, sin eliminarlo, el ultimo elemento. */
    public E last() throws ExcepcionDeListaVacia;

    /** Numero de elementos almacenados. */
    public int size();

    public boolean isEmpty();

    public boolean isFull();

    /** Regresa, sin eliminarlo, el elemento de la posicion {@code i} (el "ienesimo"). */
    public E getItem(int i) throws ExcepcionDeListaVacia;

    /** Regresa la posicion de la primera aparicion de {@code item}, o -1 si no esta. */
    public int search(E item) throws ExcepcionDeListaVacia;

    /** Deja la lista vacia. */
    public void clear();
}
