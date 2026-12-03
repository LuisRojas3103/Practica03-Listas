package ito.ed.clases;

import java.util.function.Supplier;

import excepciones.ed.ito.ExcepcionDeListaLlena;
import excepciones.ed.ito.ExcepcionDeListaVacia;
import interfaces.ed.ito.ListaOperaciones;
import listas.ed.ito.ListaEnlazada;
import listas.ed.ito.ListaEstatica;

/**
 * Programa principal: muestra todas las operaciones de la practica con los
 * mismos ejemplos del PDF, primero con la lista ESTATICA y despues con la DINAMICA.
 *
 * <p>Para cada operacion del punto 2 imprime el resultado iterativo, el recursivo
 * y la lista original (para comprobar que NO se modifico).</p>
 */
public class MyApp {

    public static void main(String[] args) {
        demo("Lista ESTATICA (arreglo de tamano fijo)", () -> new ListaEstatica<Integer>(10));
        demo("Lista DINAMICA (nodos enlazados)", () -> new ListaEnlazada<Integer>());
    }

    /** Crea una lista con la fabrica dada y le agrega los valores al final. */
    static ListaOperaciones<Integer> lista(Supplier<ListaOperaciones<Integer>> fabrica, Integer... valores) {
        ListaOperaciones<Integer> l = fabrica.get();
        try {
            for (Integer v : valores)
                l.addLast(v);
        } catch (ExcepcionDeListaLlena e) {
            throw new IllegalStateException(e.getMessage());
        }
        return l;
    }

    private static void demo(String titulo, Supplier<ListaOperaciones<Integer>> fabrica) {
        System.out.println("==============================================================");
        System.out.println(" " + titulo);
        System.out.println("==============================================================");
        punto1(fabrica);
        punto2(fabrica);
        System.out.println();
    }

    // -----------------------------------------------------------------
    //  Punto 1: metodos de la interfaz Lista
    // -----------------------------------------------------------------
    private static void punto1(Supplier<ListaOperaciones<Integer>> fabrica) {
        System.out.println("--- Punto 1: operaciones de la interfaz Lista ---");
        ListaOperaciones<Integer> l = fabrica.get();
        try {
            System.out.println("isEmpty()                 -> " + l.isEmpty());
            l.addLast(4); l.addLast(5); l.addLast(3);
            System.out.println("addLast 4, 5, 3           -> " + l);
            l.addFirst(9);
            System.out.println("addFirst 9                -> " + l);
            l.addEnesima(7, 2);
            System.out.println("addEnesima(7, 2)          -> " + l);
            System.out.println("first() / last()          -> " + l.first() + " / " + l.last());
            System.out.println("getItem(3)                -> " + l.getItem(3));
            System.out.println("search(3) / search(100)   -> " + l.search(3) + " / " + l.search(100));
            System.out.println("size() / isFull()         -> " + l.size() + " / " + l.isFull());
            System.out.println("removeFirst()             -> " + l.removeFirst() + "   " + l);
            System.out.println("removeLast()              -> " + l.removeLast() + "   " + l);
            System.out.println("removeEnesima(1)          -> " + l.removeEnesima(1) + "   " + l);
            System.out.println("removeItem(5)             -> " + l.removeItem(5) + "   " + l);
            l.clear();
            System.out.println("clear()                   -> " + l + "  isEmpty: " + l.isEmpty());
            l.addOrd(5); l.addOrd(1); l.addOrd(8); l.addOrd(3); l.addOrd(5);
            System.out.println("addOrd 5, 1, 8, 3, 5      -> " + l);
        } catch (ExcepcionDeListaLlena | ExcepcionDeListaVacia e) {
            System.out.println("Error inesperado: " + e.getMessage());
        }

        // Las excepciones propias
        try {
            fabrica.get().removeFirst();
        } catch (ExcepcionDeListaVacia e) {
            System.out.println("removeFirst() en vacia    -> ExcepcionDeListaVacia: " + e.getMessage());
        }
        try {
            ListaOperaciones<Integer> chica = fabrica.get();
            for (int i = 0; i < 11; i++)      // la estatica tiene capacidad 10
                chica.addLast(i);
            System.out.println("11 addLast                -> " + chica + " (la dinamica nunca se llena)");
        } catch (ExcepcionDeListaLlena e) {
            System.out.println("11 addLast (capacidad 10) -> ExcepcionDeListaLlena: " + e.getMessage());
        }
    }

    // -----------------------------------------------------------------
    //  Punto 2: operaciones que regresan una lista nueva
    // -----------------------------------------------------------------
    private static void punto2(Supplier<ListaOperaciones<Integer>> fabrica) {
        System.out.println();
        System.out.println("--- Punto 2: operaciones (iterativa | recursiva | original) ---");
        try {
            ListaOperaciones<Integer> a = lista(fabrica, 4, 5, 3, 2, 3);
            imprime("A) reverse " + a, a.reverse(), a.reverseRec(), a);

            ListaOperaciones<Integer> b = lista(fabrica, 4, 5, 3, 2, 3, 4, 1, 6);
            imprime("B) take 3 " + b, b.take(3), b.takeRec(3), b);

            ListaOperaciones<Integer> c = lista(fabrica, 5, 6, 3, 1, 2);
            imprime("C) drop 2 " + c, c.drop(2), c.dropRec(2), c);

            ListaOperaciones<Integer> d = lista(fabrica, 3, 4, 5, 6, 3, 2);
            imprime("D) init " + d, d.init(), d.initRec(), d);

            ListaOperaciones<Integer> e1 = lista(fabrica, 4, 5, 6);
            ListaOperaciones<Integer> e2 = lista(fabrica, 7, 3, 2, 3);
            imprime("E) union " + e1 + " " + e2, e1.union(e2), e1.unionRec(e2), e1);

            ListaOperaciones<Integer> f1 = lista(fabrica, 4, 5, 2, 3);
            ListaOperaciones<Integer> f2 = lista(fabrica, 3, 4, 1, 2);
            imprime("F) diferencia " + f1 + " " + f2, f1.diferencia(f2), f1.diferenciaRec(f2), f1);

            ListaOperaciones<Integer> g1 = lista(fabrica, 3, 4, 2, 2);
            ListaOperaciones<Integer> g2 = lista(fabrica, 4, 1, 3);
            imprime("G) interseccion " + g1 + " " + g2, g1.interseccion(g2), g1.interseccionRec(g2), g1);

            ListaOperaciones<Integer> h = lista(fabrica, 3, 4, 2, 2, 5);
            imprime("H) rotaDerecha 2 " + h, h.rotaDerecha(2), h.rotaDerechaRec(2), h);
            imprime("I) rotaIzquierda 3 " + h, h.rotaIzquierda(3), h.rotaIzquierdaRec(3), h);

            ListaOperaciones<Integer> j1 = lista(fabrica, 4, 5, 3, 2, 6, 7);
            imprime("J) tieneRepetidos " + j1, j1.tieneRepetidos(), j1.tieneRepetidosRec(), j1);
            ListaOperaciones<Integer> j2 = lista(fabrica, 4, 5, 3, 2, 5);
            imprime("J) tieneRepetidos " + j2, j2.tieneRepetidos(), j2.tieneRepetidosRec(), j2);
        } catch (ExcepcionDeListaVacia e) {
            System.out.println("Error inesperado: " + e.getMessage());
        }
    }

    private static void imprime(String operacion, Object iterativo, Object recursivo, Object original) {
        System.out.println(operacion);
        System.out.println("     => iterativo: " + iterativo + "   recursivo: " + recursivo
                + "   original: " + original);
    }
}
