package ito.ed.clases;

import java.util.function.Supplier;

import excepciones.ed.ito.ExcepcionDeListaLlena;
import excepciones.ed.ito.ExcepcionDeListaVacia;
import interfaces.ed.ito.ListaOperaciones;
import listas.ed.ito.ListaEnlazada;
import listas.ed.ito.ListaEstatica;

/**
 * Pruebas automaticas (sin bibliotecas externas): revisa que cada operacion de las
 * dos implementaciones de el resultado esperado del PDF, en su version iterativa y
 * recursiva, y que la lista original no cambie. Al final imprime cuantas pasaron.
 */
public class Pruebas {

    private static int pasaron = 0;
    private static int fallaron = 0;

    public static void main(String[] args) throws Exception {
        probar("ListaEstatica", () -> new ListaEstatica<Integer>(10));
        probar("ListaEnlazada", () -> new ListaEnlazada<Integer>());
        // Union entre implementaciones distintas (la interfaz lo permite)
        ListaOperaciones<Integer> est = MyApp.lista(() -> new ListaEstatica<Integer>(3), 4, 5, 6);
        ListaOperaciones<Integer> din = MyApp.lista(() -> new ListaEnlazada<Integer>(), 7, 3, 2, 3);
        verifica("mixta: estatica.union(enlazada)", est.union(din), "[4,5,6,7,3,2,3]");
        verifica("mixta: estatica.unionRec(enlazada)", est.unionRec(din), "[4,5,6,7,3,2,3]");
        verifica("mixta: enlazada.interseccion(estatica)", din.interseccion(est), "[]");

        System.out.println();
        System.out.println("Pasaron: " + pasaron + "   Fallaron: " + fallaron);
        if (fallaron > 0)
            System.exit(1);
    }

    private static void verifica(String nombre, Object obtenido, String esperado) {
        String s = String.valueOf(obtenido);
        if (s.equals(esperado)) {
            pasaron++;
        } else {
            fallaron++;
            System.out.println("FALLO  " + nombre + ": se esperaba " + esperado + " y salio " + s);
        }
    }

    private static void probar(String nombre, Supplier<ListaOperaciones<Integer>> f) throws Exception {
        String p = nombre + ".";

        // ----------------- Punto 1 -----------------
        ListaOperaciones<Integer> l = f.get();
        verifica(p + "isEmpty", l.isEmpty(), "true");
        l.addLast(4); l.addLast(5); l.addFirst(1); l.addEnesima(9, 1); l.addEnesima(8, 4);
        verifica(p + "add*", l, "[1,9,4,5,8]");
        verifica(p + "size", l.size(), "5");
        verifica(p + "first/last", l.first() + "/" + l.last(), "1/8");
        verifica(p + "getItem", l.getItem(2), "4");
        verifica(p + "search", l.search(5) + "/" + l.search(77), "3/-1");
        verifica(p + "removeEnesima", l.removeEnesima(1), "9");
        verifica(p + "removeItem", l.removeItem(5), "5");
        verifica(p + "removeItem(no esta)", l.removeItem(42), "null");
        verifica(p + "removeFirst", l.removeFirst(), "1");
        verifica(p + "removeLast", l.removeLast(), "8");
        verifica(p + "despues de quitar", l, "[4]");
        verifica(p + "last tras quitar", l.last(), "4");
        l.addLast(6);
        verifica(p + "addLast tras quitar", l, "[4,6]");
        l.clear();
        verifica(p + "clear", l + " " + l.isEmpty(), "[] true");
        l.addOrd(5); l.addOrd(1); l.addOrd(8); l.addOrd(3); l.addOrd(5); l.addOrd(0); l.addOrd(9);
        verifica(p + "addOrd", l, "[0,1,3,5,5,8,9]");
        verifica(p + "removeFirst vacia", lanzaVacia(f.get()), "ExcepcionDeListaVacia");
        verifica(p + "addEnesima fuera de rango", fueraDeRango(f.get()), "IndexOutOfBoundsException");

        // ----------------- Punto 2: ejemplos del PDF -----------------
        ListaOperaciones<Integer> a = MyApp.lista(f, 4, 5, 3, 2, 3);
        verifica(p + "reverse", a.reverse(), "[3,2,3,5,4]");
        verifica(p + "reverseRec", a.reverseRec(), "[3,2,3,5,4]");
        verifica(p + "reverse original", a, "[4,5,3,2,3]");

        ListaOperaciones<Integer> b = MyApp.lista(f, 4, 5, 3, 2, 3, 4, 1, 6);
        verifica(p + "take", b.take(3), "[4,5,3]");
        verifica(p + "takeRec", b.takeRec(3), "[4,5,3]");
        verifica(p + "take original", b, "[4,5,3,2,3,4,1,6]");

        ListaOperaciones<Integer> c = MyApp.lista(f, 5, 6, 3, 1, 2);
        verifica(p + "drop", c.drop(2), "[3,1,2]");
        verifica(p + "dropRec", c.dropRec(2), "[3,1,2]");
        verifica(p + "drop original", c, "[5,6,3,1,2]");

        ListaOperaciones<Integer> d = MyApp.lista(f, 3, 4, 5, 6, 3, 2);
        verifica(p + "init", d.init(), "[3,4,5,6,3]");
        verifica(p + "initRec", d.initRec(), "[3,4,5,6,3]");
        verifica(p + "init original", d, "[3,4,5,6,3,2]");

        ListaOperaciones<Integer> e1 = MyApp.lista(f, 4, 5, 6);
        ListaOperaciones<Integer> e2 = MyApp.lista(f, 7, 3, 2, 3);
        verifica(p + "union", e1.union(e2), "[4,5,6,7,3,2,3]");
        verifica(p + "unionRec", e1.unionRec(e2), "[4,5,6,7,3,2,3]");
        verifica(p + "union originales", e1 + " " + e2, "[4,5,6] [7,3,2,3]");

        ListaOperaciones<Integer> f1 = MyApp.lista(f, 4, 5, 2, 3);
        ListaOperaciones<Integer> f2 = MyApp.lista(f, 3, 4, 1, 2);
        verifica(p + "diferencia", f1.diferencia(f2), "[5]");
        verifica(p + "diferenciaRec", f1.diferenciaRec(f2), "[5]");
        verifica(p + "diferencia originales", f1 + " " + f2, "[4,5,2,3] [3,4,1,2]");

        ListaOperaciones<Integer> g1 = MyApp.lista(f, 3, 4, 2, 2);
        ListaOperaciones<Integer> g2 = MyApp.lista(f, 4, 1, 3);
        verifica(p + "interseccion", g1.interseccion(g2), "[3,4]");
        verifica(p + "interseccionRec", g1.interseccionRec(g2), "[3,4]");
        verifica(p + "interseccion originales", g1 + " " + g2, "[3,4,2,2] [4,1,3]");

        ListaOperaciones<Integer> h = MyApp.lista(f, 3, 4, 2, 2, 5);
        verifica(p + "rotaDerecha", h.rotaDerecha(2), "[2,5,3,4,2]");
        verifica(p + "rotaDerechaRec", h.rotaDerechaRec(2), "[2,5,3,4,2]");
        verifica(p + "rotaIzquierda", h.rotaIzquierda(3), "[2,5,3,4,2]");
        verifica(p + "rotaIzquierdaRec", h.rotaIzquierdaRec(3), "[2,5,3,4,2]");
        verifica(p + "rota original", h, "[3,4,2,2,5]");

        ListaOperaciones<Integer> j = MyApp.lista(f, 4, 5, 3, 2, 6, 7);
        verifica(p + "tieneRepetidos", j.tieneRepetidos(), "false");
        verifica(p + "tieneRepetidosRec", j.tieneRepetidosRec(), "false");
        ListaOperaciones<Integer> j2 = MyApp.lista(f, 4, 5, 3, 2, 5);
        verifica(p + "tieneRepetidos (si)", j2.tieneRepetidos(), "true");
        verifica(p + "tieneRepetidosRec (si)", j2.tieneRepetidosRec(), "true");

        // ----------------- Punto 2: casos limite -----------------
        ListaOperaciones<Integer> v = f.get();
        verifica(p + "reverse vacia", v.reverse() + " " + v.reverseRec(), "[] []");
        verifica(p + "take n > size", b.take(20) + " " + b.takeRec(20), "[4,5,3,2,3,4,1,6] [4,5,3,2,3,4,1,6]");
        verifica(p + "take 0 / negativo", b.take(0) + " " + b.takeRec(-2), "[] []");
        verifica(p + "drop n > size", c.drop(9) + " " + c.dropRec(9), "[] []");
        verifica(p + "drop 0 / negativo", c.drop(0) + " " + c.dropRec(-1), "[5,6,3,1,2] [5,6,3,1,2]");
        verifica(p + "init de un elemento", MyApp.lista(f, 7).init() + " " + MyApp.lista(f, 7).initRec(), "[] []");
        verifica(p + "init vacia", initVacia(f.get()), "ExcepcionDeListaVacia");
        verifica(p + "union con vacia", e1.union(v) + " " + v.unionRec(e1), "[4,5,6] [4,5,6]");
        verifica(p + "diferencia con vacia", f1.diferencia(v) + " " + f1.diferenciaRec(v), "[4,5,2,3] [4,5,2,3]");
        verifica(p + "interseccion con vacia", f1.interseccion(v) + " " + f1.interseccionRec(v), "[] []");
        verifica(p + "rota 0 y size", h.rotaDerecha(0) + " " + h.rotaIzquierdaRec(5), "[3,4,2,2,5] [3,4,2,2,5]");
        verifica(p + "rota n > size", h.rotaDerecha(7) + " " + h.rotaDerechaRec(7), "[2,5,3,4,2] [2,5,3,4,2]");
        verifica(p + "rota negativo", h.rotaDerecha(-3) + " " + h.rotaIzquierdaRec(-2), "[2,5,3,4,2] [2,5,3,4,2]");
        verifica(p + "rota vacia", v.rotaDerecha(3) + " " + v.rotaIzquierdaRec(3), "[] []");
        verifica(p + "tieneRepetidos vacia", v.tieneRepetidos() + " " + v.tieneRepetidosRec(), "false false");

        // La lista resultado es independiente: modificarla no cambia la original
        ListaOperaciones<Integer> copia = a.take(5);
        copia.removeFirst();
        verifica(p + "resultado independiente", a, "[4,5,3,2,3]");
        // Se pueden encadenar
        verifica(p + "encadenar", a.dropRec(1).reverse().take(2), "[3,2]");
    }

    private static String lanzaVacia(ListaOperaciones<Integer> l) {
        try {
            l.removeFirst();
            return "no lanzo";
        } catch (ExcepcionDeListaVacia e) {
            return "ExcepcionDeListaVacia";
        }
    }

    private static String initVacia(ListaOperaciones<Integer> l) {
        try {
            l.initRec();
            return "no lanzo";
        } catch (ExcepcionDeListaVacia e) {
            return "ExcepcionDeListaVacia";
        }
    }

    private static String fueraDeRango(ListaOperaciones<Integer> l) {
        try {
            l.addEnesima(1, 3);
            return "no lanzo";
        } catch (IndexOutOfBoundsException e) {
            return "IndexOutOfBoundsException";
        } catch (ExcepcionDeListaLlena e) {
            return "ExcepcionDeListaLlena";
        }
    }
}
