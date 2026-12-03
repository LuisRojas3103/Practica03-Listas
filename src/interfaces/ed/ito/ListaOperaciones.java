package interfaces.ed.ito;

import excepciones.ed.ito.ExcepcionDeListaVacia;

/**
 * Operaciones del punto 2 de la practica (inspiradas en las funciones de Haskell).
 *
 * <p>Reglas que cumplen TODAS las operaciones:</p>
 * <ul>
 *   <li>Reciben una lista ({@code this}, y en algunas tambien {@code otra}) y
 *       regresan una lista NUEVA. La lista original NUNCA se modifica.</li>
 *   <li>Cada operacion tiene dos versiones: la ITERATIVA (con ciclos) y la
 *       RECURSIVA (mismo nombre terminado en {@code Rec}). Ambas dan el mismo resultado.</li>
 * </ul>
 *
 * @param <E> tipo de los elementos almacenados
 */
public interface ListaOperaciones<E> extends Lista<E> {

    /** A) Inverso: reverse [4,5,3,2,3] => [3,2,3,5,4] */
    ListaOperaciones<E> reverse();
    ListaOperaciones<E> reverseRec();

    /** B) Los primeros n elementos: take 3 [4,5,3,2,3,4,1,6] => [4,5,3] */
    ListaOperaciones<E> take(int n);
    ListaOperaciones<E> takeRec(int n);

    /** C) La lista sin los n primeros: drop 2 [5,6,3,1,2] => [3,1,2] */
    ListaOperaciones<E> drop(int n);
    ListaOperaciones<E> dropRec(int n);

    /** D) La lista sin el ultimo elemento: init [3,4,5,6,3,2] => [3,4,5,6,3] */
    ListaOperaciones<E> init() throws ExcepcionDeListaVacia;
    ListaOperaciones<E> initRec() throws ExcepcionDeListaVacia;

    /** E) Union (una lista seguida de la otra): union [4,5,6] [7,3,2,3] => [4,5,6,7,3,2,3] */
    ListaOperaciones<E> union(Lista<E> otra);
    ListaOperaciones<E> unionRec(Lista<E> otra);

    /** F) Diferencia (los de esta que NO estan en otra): diferencia [4,5,2,3] [3,4,1,2] => [5] */
    ListaOperaciones<E> diferencia(Lista<E> otra);
    ListaOperaciones<E> diferenciaRec(Lista<E> otra);

    /** G) Interseccion (los de esta que SI estan en otra): interseccion [3,4,2,2] [4,1,3] => [3,4] */
    ListaOperaciones<E> interseccion(Lista<E> otra);
    ListaOperaciones<E> interseccionRec(Lista<E> otra);

    /** H) Rotacion a la derecha: rotaDerecha 2 [3,4,2,2,5] => [2,5,3,4,2] */
    ListaOperaciones<E> rotaDerecha(int n);
    ListaOperaciones<E> rotaDerechaRec(int n);

    /** I) Rotacion a la izquierda: rotaIzquierda 3 [3,4,2,2,5] => [2,5,3,4,2] */
    ListaOperaciones<E> rotaIzquierda(int n);
    ListaOperaciones<E> rotaIzquierdaRec(int n);

    /** J) Si tiene elementos repetidos: tieneRepetidos [4,5,3,2,6,7] => false */
    boolean tieneRepetidos();
    boolean tieneRepetidosRec();
}
