package listas.ed.ito;

import excepciones.ed.ito.ExcepcionDeListaLlena;
import excepciones.ed.ito.ExcepcionDeListaVacia;
import interfaces.ed.ito.Lista;
import interfaces.ed.ito.ListaOperaciones;

/**
 * Lista en MEMORIA ESTATICA: los elementos se guardan en un arreglo de tamano fijo.
 *
 * <p>Los elementos siempre ocupan las casillas 0 .. size-1, sin huecos:</p>
 * <pre>
 *   capacidad 8, size 5
 *   indice:  0   1   2   3   4   5   6   7
 *   items: [ 4 | 5 | 3 | 2 | 3 | _ | _ | _ ]
 *                            ^ ultimo (size-1)
 * </pre>
 *
 * <ul>
 *   <li>Insertar/eliminar al FINAL es directo.</li>
 *   <li>Insertar/eliminar al INICIO o en medio obliga a RECORRER los elementos
 *       una casilla a la derecha (para abrir espacio) o a la izquierda (para tapar el hueco).</li>
 *   <li>Si el arreglo se llena, {@code add...} lanza {@link ExcepcionDeListaLlena}.</li>
 * </ul>
 *
 * <p>En las operaciones del punto 2, las versiones recursivas avanzan por INDICES
 * ({@code i}, {@code i+1}, ...) hasta llegar a {@code size} (caso base).</p>
 *
 * @param <E> tipo de dato; debe poder compararse (Comparable) por {@code addOrd}
 */
public class ListaEstatica<E extends Comparable<E>> implements ListaOperaciones<E> {

    /** Arreglo donde viven los elementos. Su longitud es la capacidad maxima. */
    private E[] items;
    /** Cuantos elementos hay (tambien es la siguiente casilla libre). */
    private int size;

    /**
     * Crea una lista vacia con espacio para {@code capacidad} elementos.
     * Como E extiende Comparable, el arreglo se crea como Comparable[] y se convierte (cast).
     */
    @SuppressWarnings("unchecked")
    public ListaEstatica(int capacidad) {
        if (capacidad < 1)
            throw new IllegalArgumentException("La capacidad debe ser mayor a 0");
        items = (E[]) new Comparable[capacidad];
        size = 0;
    }

    /** Capacidad maxima del arreglo. */
    public int capacidad() {
        return items.length;
    }

    // =====================================================================
    //  Ayudantes privados (no revisan si esta llena/vacia: eso lo hacen
    //  los metodos publicos antes de llamarlos)
    // =====================================================================

    /** Recorre a la derecha desde {@code i} para abrir un hueco y guarda ahi el elemento. */
    private void insertaEn(int i, E item) {
        for (int j = size; j > i; j--)
            items[j] = items[j - 1];
        items[i] = item;
        size++;
    }

    /** Quita el elemento de la posicion {@code i} y recorre a la izquierda para tapar el hueco. */
    private E quitaEn(int i) {
        E item = items[i];
        for (int j = i; j < size - 1; j++)
            items[j] = items[j + 1];
        items[--size] = null;
        return item;
    }

    /** Agrega al final sin revisar capacidad (solo se usa en listas nuevas que ya tienen espacio). */
    private void agrega(E item) {
        items[size++] = item;
    }

    private void validaIndice(int i, int limite) {
        if (i < 0 || i > limite)
            throw new IndexOutOfBoundsException("Posicion " + i + " fuera de rango (0.." + limite + ")");
    }

    // =====================================================================
    //  PUNTO 1: metodos de la interfaz Lista
    // =====================================================================

    @Override
    public void addLast(E item) throws ExcepcionDeListaLlena {
        if (isFull())
            throw new ExcepcionDeListaLlena("La lista esta llena!!");
        agrega(item);
    }

    @Override
    public void addFirst(E item) throws ExcepcionDeListaLlena {
        if (isFull())
            throw new ExcepcionDeListaLlena("La lista esta llena!!");
        insertaEn(0, item);
    }

    @Override
    public void addEnesima(E item, int i) throws ExcepcionDeListaLlena {
        if (isFull())
            throw new ExcepcionDeListaLlena("La lista esta llena!!");
        validaIndice(i, size);          // se permite i == size (equivale a addLast)
        insertaEn(i, item);
    }

    /** Busca la primera posicion con un elemento MAYOR y lo inserta ahi (orden ascendente). */
    @Override
    public void addOrd(E item) throws ExcepcionDeListaLlena {
        if (isFull())
            throw new ExcepcionDeListaLlena("La lista esta llena!!");
        int i = 0;
        while (i < size && items[i].compareTo(item) <= 0)
            i++;
        insertaEn(i, item);
    }

    @Override
    public E removeLast() throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("La lista no tiene un ultimo elemento!!");
        return quitaEn(size - 1);
    }

    @Override
    public E removeFirst() throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("La lista no tiene un primer elemento!!");
        return quitaEn(0);
    }

    @Override
    public E removeEnesima(int i) throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("La lista esta vacia!!");
        validaIndice(i, size - 1);
        return quitaEn(i);
    }

    @Override
    public E removeItem(E item) throws ExcepcionDeListaVacia {
        int i = search(item);           // search ya lanza la excepcion si esta vacia
        return i == -1 ? null : quitaEn(i);
    }

    @Override
    public E first() throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("La lista no tiene un primer elemento!!");
        return items[0];
    }

    @Override
    public E last() throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("La lista no tiene un ultimo elemento!!");
        return items[size - 1];
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean isFull() {
        return size == items.length;
    }

    @Override
    public E getItem(int i) throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("La lista esta vacia!!");
        validaIndice(i, size - 1);
        return items[i];
    }

    @Override
    public int search(E item) throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("La lista esta vacia!!");
        for (int i = 0; i < size; i++)
            if (items[i].equals(item))
                return i;
        return -1;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++)
            items[i] = null;
        size = 0;
    }

    /** Muestra los elementos como en el PDF, p. ej. [4,5,3,2,3]. */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0)
                sb.append(",");
            sb.append(items[i]);
        }
        return sb.append("]").toString();
    }

    // =====================================================================
    //  PUNTO 2: operaciones que regresan una lista NUEVA
    // =====================================================================

    /** Lista nueva y vacia (con al menos la misma capacidad que esta). */
    private ListaEstatica<E> nueva(int capacidadMinima) {
        return new ListaEstatica<E>(Math.max(items.length, Math.max(capacidadMinima, 1)));
    }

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

    // ---------- A) reverse ----------

    @Override
    public ListaOperaciones<E> reverse() {
        ListaEstatica<E> r = nueva(size);
        for (int i = size - 1; i >= 0; i--)        // del ultimo al primero
            r.agrega(items[i]);
        return r;
    }

    @Override
    public ListaOperaciones<E> reverseRec() {
        return reverse(size - 1, nueva(size));
    }

    /** Caso base: i < 0 (ya no quedan). Si no: agrega items[i] y sigue con i-1. */
    private ListaEstatica<E> reverse(int i, ListaEstatica<E> r) {
        if (i < 0)
            return r;
        r.agrega(items[i]);
        return reverse(i - 1, r);
    }

    // ---------- B) take ----------

    @Override
    public ListaOperaciones<E> take(int n) {
        ListaEstatica<E> r = nueva(size);
        for (int i = 0; i < n && i < size; i++)
            r.agrega(items[i]);
        return r;
    }

    @Override
    public ListaOperaciones<E> takeRec(int n) {
        return take(0, n, nueva(size));
    }

    /** take n (x:xs) = x : take (n-1) xs.   Caso base: n <= 0 o se acabo la lista. */
    private ListaEstatica<E> take(int i, int n, ListaEstatica<E> r) {
        if (n <= 0 || i >= size)
            return r;
        r.agrega(items[i]);
        return take(i + 1, n - 1, r);
    }

    // ---------- C) drop ----------

    @Override
    public ListaOperaciones<E> drop(int n) {
        ListaEstatica<E> r = nueva(size);
        for (int i = Math.max(n, 0); i < size; i++)   // empieza despues de los n primeros
            r.agrega(items[i]);
        return r;
    }

    @Override
    public ListaOperaciones<E> dropRec(int n) {
        return drop(0, n);
    }

    /** drop n (x:xs) = drop (n-1) xs.   Caso base: n <= 0 o se acabo la lista -> copiar el resto. */
    private ListaEstatica<E> drop(int i, int n) {
        if (n <= 0 || i >= size)
            return copia(i, nueva(size));
        return drop(i + 1, n - 1);
    }

    /** Copia recursivamente items[i..size-1] al final de r. */
    private ListaEstatica<E> copia(int i, ListaEstatica<E> r) {
        if (i >= size)
            return r;
        r.agrega(items[i]);
        return copia(i + 1, r);
    }

    // ---------- D) init ----------

    @Override
    public ListaOperaciones<E> init() throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("init de una lista vacia!!");
        ListaEstatica<E> r = nueva(size);
        for (int i = 0; i < size - 1; i++)          // todos menos el ultimo
            r.agrega(items[i]);
        return r;
    }

    @Override
    public ListaOperaciones<E> initRec() throws ExcepcionDeListaVacia {
        if (isEmpty())
            throw new ExcepcionDeListaVacia("init de una lista vacia!!");
        return init(0, nueva(size));
    }

    /** Caso base: i es el ultimo (size-1), ese ya no se copia. */
    private ListaEstatica<E> init(int i, ListaEstatica<E> r) {
        if (i == size - 1)
            return r;
        r.agrega(items[i]);
        return init(i + 1, r);
    }

    // ---------- E) union ----------

    @Override
    public ListaOperaciones<E> union(Lista<E> otra) {
        ListaEstatica<E> r = nueva(size + otra.size());
        for (int i = 0; i < size; i++)              // primero todos los de esta lista
            r.agrega(items[i]);
        for (int j = 0; j < otra.size(); j++)       // despues todos los de la otra
            r.agrega(elemento(otra, j));
        return r;
    }

    @Override
    public ListaOperaciones<E> unionRec(Lista<E> otra) {
        ListaEstatica<E> r = copia(0, nueva(size + otra.size()));
        return agregaDe(otra, 0, r);
    }

    /** Agrega recursivamente los elementos j.. de otra al final de r. */
    private ListaEstatica<E> agregaDe(Lista<E> otra, int j, ListaEstatica<E> r) {
        if (j >= otra.size())
            return r;
        r.agrega(elemento(otra, j));
        return agregaDe(otra, j + 1, r);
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
        ListaEstatica<E> r = nueva(size);
        for (int i = 0; i < size; i++)
            if (!contiene(otra, items[i]))          // se queda si NO esta en la otra
                r.agrega(items[i]);
        return r;
    }

    @Override
    public ListaOperaciones<E> diferenciaRec(Lista<E> otra) {
        return filtra(otra, false, 0, nueva(size));
    }

    @Override
    public ListaOperaciones<E> interseccion(Lista<E> otra) {
        ListaEstatica<E> r = nueva(size);
        for (int i = 0; i < size; i++)
            if (contiene(otra, items[i]))           // se queda si SI esta en la otra
                r.agrega(items[i]);
        return r;
    }

    @Override
    public ListaOperaciones<E> interseccionRec(Lista<E> otra) {
        return filtra(otra, true, 0, nueva(size));
    }

    /**
     * Recorre recursivamente esta lista y se queda con items[i] solo si
     * "esta en otra" coincide con {@code debeEstar}.
     * debeEstar = false -> diferencia;  debeEstar = true -> interseccion.
     */
    private ListaEstatica<E> filtra(Lista<E> otra, boolean debeEstar, int i, ListaEstatica<E> r) {
        if (i >= size)
            return r;
        if (contieneRec(otra, items[i], 0) == debeEstar)
            r.agrega(items[i]);
        return filtra(otra, debeEstar, i + 1, r);
    }

    // ---------- H) rotaDerecha e I) rotaIzquierda ----------

    /**
     * Rotar k a la derecha = los ultimos k pasan al inicio.
     * El elemento que queda en la posicion i viene de la posicion (i - k) "dando la vuelta".
     */
    @Override
    public ListaOperaciones<E> rotaDerecha(int n) {
        ListaEstatica<E> r = nueva(size);
        if (size == 0)
            return r;
        int k = pasos(n);
        for (int i = 0; i < size; i++)
            r.agrega(items[(i - k + size) % size]);
        return r;
    }

    /** Recursiva: rotaDerecha k xs = rotaDerecha (k-1) (ultimo : init xs) */
    @Override
    public ListaOperaciones<E> rotaDerechaRec(int n) {
        ListaEstatica<E> r = copia(0, nueva(size));     // se trabaja sobre una COPIA
        if (size == 0)
            return r;
        return rotaDerecha(r, pasos(n));
    }

    private ListaEstatica<E> rotaDerecha(ListaEstatica<E> r, int k) {
        if (k == 0)
            return r;
        r.insertaEn(0, r.quitaEn(r.size - 1));          // el ultimo pasa al inicio
        return rotaDerecha(r, k - 1);
    }

    /**
     * Rotar k a la izquierda = los primeros k pasan al final.
     * El elemento que queda en la posicion i viene de la posicion (i + k) "dando la vuelta".
     */
    @Override
    public ListaOperaciones<E> rotaIzquierda(int n) {
        ListaEstatica<E> r = nueva(size);
        if (size == 0)
            return r;
        int k = pasos(n);
        for (int i = 0; i < size; i++)
            r.agrega(items[(i + k) % size]);
        return r;
    }

    /** Recursiva: rotaIzquierda k (x:xs) = rotaIzquierda (k-1) (xs ++ [x]) */
    @Override
    public ListaOperaciones<E> rotaIzquierdaRec(int n) {
        ListaEstatica<E> r = copia(0, nueva(size));
        if (size == 0)
            return r;
        return rotaIzquierda(r, pasos(n));
    }

    private ListaEstatica<E> rotaIzquierda(ListaEstatica<E> r, int k) {
        if (k == 0)
            return r;
        r.agrega(r.quitaEn(0));                         // el primero pasa al final
        return rotaIzquierda(r, k - 1);
    }

    // ---------- J) tieneRepetidos ----------

    /** Compara cada elemento con todos los que estan despues de el. */
    @Override
    public boolean tieneRepetidos() {
        for (int i = 0; i < size; i++)
            for (int j = i + 1; j < size; j++)
                if (items[i].equals(items[j]))
                    return true;
        return false;
    }

    @Override
    public boolean tieneRepetidosRec() {
        return tieneRepetidos(0);
    }

    /** tieneRepetidos (x:xs) = (x esta en xs) || tieneRepetidos xs */
    private boolean tieneRepetidos(int i) {
        if (i >= size)
            return false;
        if (estaDesde(items[i], i + 1))
            return true;
        return tieneRepetidos(i + 1);
    }

    /** Busca recursivamente x en items[j..size-1]. */
    private boolean estaDesde(E x, int j) {
        if (j >= size)
            return false;
        if (x.equals(items[j]))
            return true;
        return estaDesde(x, j + 1);
    }
}
