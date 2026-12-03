package listas.ed.ito;

import excepciones.ed.ito.ExcepcionDeListaVacia;
import interfaces.ed.ito.Lista;
import interfaces.ed.ito.ListaOperaciones;

/**
 * Lista en MEMORIA DINAMICA: lista simplemente enlazada con referencias al
 * primer nodo ({@code inicio}) y al ultimo ({@code fin}).
 *
 * <pre>
 *   inicio                               fin
 *     |                                   |
 *     v                                   v
 *   [4| ]--&gt;[5| ]--&gt;[3| ]--&gt;[2| ]--&gt;[3|null]
 * </pre>
 *
 * <ul>
 *   <li>Los nodos se crean con {@code new} conforme se necesitan, por eso la lista
 *       NUNCA se llena: {@code isFull()} siempre es false y los metodos
 *       {@code add...} no declaran {@code ExcepcionDeListaLlena}
 *       (Java permite quitar excepciones al implementar un metodo).</li>
 *   <li>Insertar al inicio o al final es directo (gracias a {@code inicio} y {@code fin}).</li>
 *   <li>Para llegar a la posicion i hay que caminar nodo por nodo desde {@code inicio}.</li>
 * </ul>
 *
 * <p>En las operaciones del punto 2, las versiones recursivas avanzan por NODOS
 * ({@code r}, {@code r.getSig()}, ...) hasta llegar a {@code null} (caso base),
 * igual que los recorridos del arbol enlazado vistos en clase.</p>
 *
 * @param <E> tipo de dato; debe poder compararse (Comparable) por {@code addOrd}
 */
public class ListaEnlazada<E extends Comparable<E>> implements ListaOperaciones<E> {

    private Nodo<E> inicio;
    private Nodo<E> fin;
    private int size;

    public ListaEnlazada() {
        inicio = fin = null;
        size = 0;
    }

    // =====================================================================
    //  Ayudantes privados
    // =====================================================================

    /** Camina desde inicio hasta el nodo de la posicion i (0 <= i < size). */
    private Nodo<E> nodo(int i) {
        Nodo<E> r = inicio;
        for (int c = 0; c < i; c++)
            r = r.getSig();
        return r;
    }

    private void validaIndice(int i, int limite) {
        if (i < 0 || i > limite)
            throw new IndexOutOfBoundsException("Posicion " + i + " fuera de rango (0.." + limite + ")");
    }

    /** Quita el primer nodo (supone que la lista NO esta vacia). */
    private E quitaPrimero() {
        E item = inicio.getItem();
        inicio = inicio.getSig();
        if (inicio == null)          // era el unico
            fin = null;
        size--;
        return item;
    }

    /** Quita el ultimo nodo (supone que la lista NO esta vacia). */
    private E quitaUltimo() {
        E item = fin.getItem();
        if (inicio == fin) {         // era el unico
            inicio = fin = null;
        } else {
            Nodo<E> penultimo = nodo(size - 2);
            penultimo.setSig(null);
            fin = penultimo;
        }
        size--;
        return item;
    }

    // =====================================================================
    //  PUNTO 1: metodos de la interfaz Lista
    // =====================================================================

    @Override
    public void addLast(E item) {
        Nodo<E> nuevo = new Nodo<E>(item);
        if (inicio == null)
            inicio = fin = nuevo;
        else {
            fin.setSig(nuevo);       // el ultimo apunta al nuevo
            fin = nuevo;             // y el nuevo pasa a ser el ultimo
        }
        size++;
    }

    @Override
    public void addFirst(E item) {
        inicio = new Nodo<E>(item, inicio);   // el nuevo apunta al que era el primero
        if (fin == null)
            fin = inicio;
        size++;
    }

    @Override
    public void addEnesima(E item, int i) {
        validaIndice(i, size);
        if (i == 0)
            addFirst(item);
        else if (i == size)
            addLast(item);
        else {
            Nodo<E> anterior = nodo(i - 1);
            anterior.setSig(new Nodo<E>(item, anterior.getSig()));
            size++;
        }
    }

    /** Inserta antes del primer nodo con un elemento MAYOR (orden ascendente). */
    @Override
    public void addOrd(E item) {
        if (inicio == null || inicio.getItem().compareTo(item) > 0) {
            addFirst(item);
            return;
        }
        Nodo<E> anterior = inicio;
        while (anterior.getSig() != null && anterior.getSig().getItem().compareTo(item) <= 0)
            anterior = anterior.getSig();
        if (anterior == fin)
            addLast(item);
        else {
            anterior.setSig(new Nodo<E>(item, anterior.getSig()));
            size++;
        }
    }

    @Override
    public E removeLast() throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("La lista no tiene un ultimo elemento!!");
        return quitaUltimo();
    }

    @Override
    public E removeFirst() throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("La lista no tiene un primer elemento!!");
        return quitaPrimero();
    }

    @Override
    public E removeEnesima(int i) throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("La lista esta vacia!!");
        validaIndice(i, size - 1);
        if (i == 0)
            return quitaPrimero();
        if (i == size - 1)
            return quitaUltimo();
        Nodo<E> anterior = nodo(i - 1);
        E item = anterior.getSig().getItem();
        anterior.setSig(anterior.getSig().getSig());   // se "brinca" el nodo eliminado
        size--;
        return item;
    }

    @Override
    public E removeItem(E item) throws ExcepcionDeListaVacia {
        int i = search(item);        // search ya lanza la excepcion si esta vacia
        return i == -1 ? null : removeEnesima(i);
    }

    @Override
    public E first() throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("La lista no tiene un primer elemento!!");
        return inicio.getItem();
    }

    @Override
    public E last() throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("La lista no tiene un ultimo elemento!!");
        return fin.getItem();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return inicio == null;
    }

    /** En memoria dinamica la lista nunca se llena. */
    @Override
    public boolean isFull() {
        return false;
    }

    @Override
    public E getItem(int i) throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("La lista esta vacia!!");
        validaIndice(i, size - 1);
        return nodo(i).getItem();
    }

    @Override
    public int search(E item) throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("La lista esta vacia!!");
        int i = 0;
        for (Nodo<E> r = inicio; r != null; r = r.getSig(), i++)
            if (r.getItem().equals(item))
                return i;
        return -1;
    }

    /** Al soltar la referencia al primer nodo, el recolector de basura libera los demas. */
    @Override
    public void clear() {
        inicio = fin = null;
        size = 0;
    }

    /** Muestra los elementos como en el PDF, p. ej. [4,5,3,2,3]. */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Nodo<E> r = inicio; r != null; r = r.getSig()) {
            sb.append(r.getItem());
            if (r.getSig() != null)
                sb.append(",");
        }
        return sb.append("]").toString();
    }

    // =====================================================================
    //  PUNTO 2: operaciones que regresan una lista NUEVA
    // =====================================================================

    /** Lee el elemento j de otra lista (de cualquier implementacion). */
    private static <T> T elemento(Lista<T> l, int j) {
        try {
            return l.getItem(j);
        } catch (ExcepcionDeListaVacia e) {   // no pasa: solo se llama con 0 <= j < l.size()
            throw new IllegalStateException(e);
        }
    }

    /** Normaliza n de rotacion al rango 0..size-1 (tambien acepta n negativo o mayor a size). */
    private int pasos(int n) {
        return ((n % size) + size) % size;
    }

    /** Copia recursivamente los nodos desde r hasta el final al final de la lista l. */
    private ListaEnlazada<E> copia(Nodo<E> r, ListaEnlazada<E> l) {
        if (r == null)
            return l;
        l.addLast(r.getItem());
        return copia(r.getSig(), l);
    }

    // ---------- A) reverse ----------

    /** Cada elemento se inserta AL INICIO de la nueva lista, asi quedan al reves. */
    @Override
    public ListaOperaciones<E> reverse() {
        ListaEnlazada<E> l = new ListaEnlazada<E>();
        for (Nodo<E> r = inicio; r != null; r = r.getSig())
            l.addFirst(r.getItem());
        return l;
    }

    @Override
    public ListaOperaciones<E> reverseRec() {
        return reverse(inicio, new ListaEnlazada<E>());
    }

    private ListaEnlazada<E> reverse(Nodo<E> r, ListaEnlazada<E> l) {
        if (r == null)
            return l;
        l.addFirst(r.getItem());
        return reverse(r.getSig(), l);
    }

    // ---------- B) take ----------

    @Override
    public ListaOperaciones<E> take(int n) {
        ListaEnlazada<E> l = new ListaEnlazada<E>();
        Nodo<E> r = inicio;
        for (int i = 0; i < n && r != null; i++, r = r.getSig())
            l.addLast(r.getItem());
        return l;
    }

    @Override
    public ListaOperaciones<E> takeRec(int n) {
        return take(inicio, n, new ListaEnlazada<E>());
    }

    /** take n (x:xs) = x : take (n-1) xs.   Caso base: n <= 0 o r == null. */
    private ListaEnlazada<E> take(Nodo<E> r, int n, ListaEnlazada<E> l) {
        if (n <= 0 || r == null)
            return l;
        l.addLast(r.getItem());
        return take(r.getSig(), n - 1, l);
    }

    // ---------- C) drop ----------

    @Override
    public ListaOperaciones<E> drop(int n) {
        Nodo<E> r = inicio;
        for (int i = 0; i < n && r != null; i++)   // se brinca los n primeros
            r = r.getSig();
        ListaEnlazada<E> l = new ListaEnlazada<E>();
        for (; r != null; r = r.getSig())          // copia el resto
            l.addLast(r.getItem());
        return l;
    }

    @Override
    public ListaOperaciones<E> dropRec(int n) {
        return drop(inicio, n);
    }

    /** drop n (x:xs) = drop (n-1) xs.   Caso base: n <= 0 o r == null -> copiar el resto. */
    private ListaEnlazada<E> drop(Nodo<E> r, int n) {
        if (n <= 0 || r == null)
            return copia(r, new ListaEnlazada<E>());
        return drop(r.getSig(), n - 1);
    }

    // ---------- D) init ----------

    @Override
    public ListaOperaciones<E> init() throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("init de una lista vacia!!");
        ListaEnlazada<E> l = new ListaEnlazada<E>();
        for (Nodo<E> r = inicio; r.getSig() != null; r = r.getSig())   // se detiene en el ultimo
            l.addLast(r.getItem());
        return l;
    }

    @Override
    public ListaOperaciones<E> initRec() throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("init de una lista vacia!!");
        return init(inicio, new ListaEnlazada<E>());
    }

    /** Caso base: r es el ultimo nodo (r.sig == null), ese ya no se copia. */
    private ListaEnlazada<E> init(Nodo<E> r, ListaEnlazada<E> l) {
        if (r.getSig() == null)
            return l;
        l.addLast(r.getItem());
        return init(r.getSig(), l);
    }

    // ---------- E) union ----------

    @Override
    public ListaOperaciones<E> union(Lista<E> otra) {
        ListaEnlazada<E> l = new ListaEnlazada<E>();
        for (Nodo<E> r = inicio; r != null; r = r.getSig())   // primero los de esta lista
            l.addLast(r.getItem());
        for (int j = 0; j < otra.size(); j++)                 // despues los de la otra
            l.addLast(elemento(otra, j));
        return l;
    }

    @Override
    public ListaOperaciones<E> unionRec(Lista<E> otra) {
        return agregaDe(otra, 0, copia(inicio, new ListaEnlazada<E>()));
    }

    /** Agrega recursivamente los elementos j.. de otra al final de l. */
    private ListaEnlazada<E> agregaDe(Lista<E> otra, int j, ListaEnlazada<E> l) {
        if (j >= otra.size())
            return l;
        l.addLast(elemento(otra, j));
        return agregaDe(otra, j + 1, l);
    }

    // ---------- F) diferencia y G) interseccion ----------

    /** Busqueda iterativa de x en una lista cualquiera. */
    private static <T> boolean contiene(Lista<T> l, T x) {
        for (int j = 0; j < l.size(); j++)
            if (x.equals(elemento(l, j)))
                return true;
        return false;
    }

    /** Busqueda recursiva de x en una lista cualquiera, desde la posicion j. */
    private static <T> boolean contieneRec(Lista<T> l, T x, int j) {
        if (j >= l.size())
            return false;
        if (x.equals(elemento(l, j)))
            return true;
        return contieneRec(l, x, j + 1);
    }

    @Override
    public ListaOperaciones<E> diferencia(Lista<E> otra) {
        ListaEnlazada<E> l = new ListaEnlazada<E>();
        for (Nodo<E> r = inicio; r != null; r = r.getSig())
            if (!contiene(otra, r.getItem()))       // se queda si NO esta en la otra
                l.addLast(r.getItem());
        return l;
    }

    @Override
    public ListaOperaciones<E> diferenciaRec(Lista<E> otra) {
        return filtra(otra, false, inicio, new ListaEnlazada<E>());
    }

    @Override
    public ListaOperaciones<E> interseccion(Lista<E> otra) {
        ListaEnlazada<E> l = new ListaEnlazada<E>();
        for (Nodo<E> r = inicio; r != null; r = r.getSig())
            if (contiene(otra, r.getItem()))        // se queda si SI esta en la otra
                l.addLast(r.getItem());
        return l;
    }

    @Override
    public ListaOperaciones<E> interseccionRec(Lista<E> otra) {
        return filtra(otra, true, inicio, new ListaEnlazada<E>());
    }

    /**
     * Recorre recursivamente los nodos y se queda con r.item solo si
     * "esta en otra" coincide con {@code debeEstar}.
     * debeEstar = false -> diferencia;  debeEstar = true -> interseccion.
     */
    private ListaEnlazada<E> filtra(Lista<E> otra, boolean debeEstar, Nodo<E> r, ListaEnlazada<E> l) {
        if (r == null)
            return l;
        if (contieneRec(otra, r.getItem(), 0) == debeEstar)
            l.addLast(r.getItem());
        return filtra(otra, debeEstar, r.getSig(), l);
    }

    // ---------- H) rotaDerecha e I) rotaIzquierda ----------

    /**
     * Copia size elementos empezando en la posicion {@code desde} y,
     * al llegar al final, "da la vuelta" a inicio.
     */
    private ListaEnlazada<E> copiaCircular(int desde) {
        ListaEnlazada<E> l = new ListaEnlazada<E>();
        Nodo<E> r = nodo(desde);
        for (int c = 0; c < size; c++) {
            l.addLast(r.getItem());
            r = r.getSig() == null ? inicio : r.getSig();
        }
        return l;
    }

    /** Rotar k a la derecha = empezar a copiar en la posicion size-k. */
    @Override
    public ListaOperaciones<E> rotaDerecha(int n) {
        if (size == 0)
            return new ListaEnlazada<E>();
        return copiaCircular((size - pasos(n)) % size);
    }

    /** Recursiva: rotaDerecha k xs = rotaDerecha (k-1) (ultimo : init xs) */
    @Override
    public ListaOperaciones<E> rotaDerechaRec(int n) {
        ListaEnlazada<E> l = copia(inicio, new ListaEnlazada<E>());   // se trabaja sobre una COPIA
        if (size == 0)
            return l;
        return rotaDerecha(l, pasos(n));
    }

    private ListaEnlazada<E> rotaDerecha(ListaEnlazada<E> l, int k) {
        if (k == 0)
            return l;
        l.addFirst(l.quitaUltimo());               // el ultimo pasa al inicio
        return rotaDerecha(l, k - 1);
    }

    /** Rotar k a la izquierda = empezar a copiar en la posicion k. */
    @Override
    public ListaOperaciones<E> rotaIzquierda(int n) {
        if (size == 0)
            return new ListaEnlazada<E>();
        return copiaCircular(pasos(n));
    }

    /** Recursiva: rotaIzquierda k (x:xs) = rotaIzquierda (k-1) (xs ++ [x]) */
    @Override
    public ListaOperaciones<E> rotaIzquierdaRec(int n) {
        ListaEnlazada<E> l = copia(inicio, new ListaEnlazada<E>());
        if (size == 0)
            return l;
        return rotaIzquierda(l, pasos(n));
    }

    private ListaEnlazada<E> rotaIzquierda(ListaEnlazada<E> l, int k) {
        if (k == 0)
            return l;
        l.addLast(l.quitaPrimero());               // el primero pasa al final
        return rotaIzquierda(l, k - 1);
    }

    // ---------- J) tieneRepetidos ----------

    /** Compara cada nodo con todos los que estan despues de el. */
    @Override
    public boolean tieneRepetidos() {
        for (Nodo<E> r = inicio; r != null; r = r.getSig())
            for (Nodo<E> s = r.getSig(); s != null; s = s.getSig())
                if (r.getItem().equals(s.getItem()))
                    return true;
        return false;
    }

    @Override
    public boolean tieneRepetidosRec() {
        return tieneRepetidos(inicio);
    }

    /** tieneRepetidos (x:xs) = (x esta en xs) || tieneRepetidos xs */
    private boolean tieneRepetidos(Nodo<E> r) {
        if (r == null)
            return false;
        if (esta(r.getItem(), r.getSig()))
            return true;
        return tieneRepetidos(r.getSig());
    }

    /** Busca recursivamente x desde el nodo r hasta el final. */
    private boolean esta(E x, Nodo<E> r) {
        if (r == null)
            return false;
        if (x.equals(r.getItem()))
            return true;
        return esta(x, r.getSig());
    }
}
