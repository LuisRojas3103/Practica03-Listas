# Práctica 3: Implementación de listas

Estructura de Datos. Implementamos el TDA **Lista** de dos formas, en **memoria estática** (arreglo de tamaño fijo) y en **memoria dinámica** (nodos enlazados). Sobre las dos hicimos las 10 operaciones del punto 2 (`reverse`, `take`, `drop`, `init`, `union`, `diferencia`, `interseccion`, `rotaDerecha`, `rotaIzquierda`, `tieneRepetidos`), cada una en versión **iterativa** y **recursiva**.

> Este README explica qué se hizo y cómo funciona, para que todo el equipo pueda correrlo y explicarlo. Sigue la misma lógica que el código del profesor (árbol en arreglo y árbol enlazado): un método público que llama a uno **privado recursivo** con un parámetro extra (índice o nodo), y paquetes con la convención `*.ed.ito` que ya usamos en la Práctica 2.

---

## 1. Qué pedía la práctica (resumen)

1. Tomar la **interfaz `Lista<E>` vista en clase** e implementarla en **memoria estática** y en **memoria dinámica**.
2. Implementar estas operaciones. **Reciben una lista y regresan otra lista nueva, sin modificar la original.** Cada una va en forma **iterativa y recursiva**:

| | Operación | Ejemplo del PDF |
|---|---|---|
| A | `reverse` | reverse [4,5,3,2,3] ⇒ [3,2,3,5,4] |
| B | `take` | take 3 [4,5,3,2,3,4,1,6] ⇒ [4,5,3] |
| C | `drop` | drop 2 [5,6,3,1,2] ⇒ [3,1,2] |
| D | `init` | init [3,4,5,6,3,2] ⇒ [3,4,5,6,3] |
| E | `union` | union [4,5,6] [7,3,2,3] ⇒ [4,5,6,7,3,2,3] |
| F | `diferencia` | diferencia [4,5,2,3] [3,4,1,2] ⇒ [5] |
| G | `interseccion` | interseccion [3,4,2,2] [4,1,3] ⇒ [3,4] |
| H | `rotaDerecha` | rotaDerecha 2 [3,4,2,2,5] ⇒ [2,5,3,4,2] |
| I | `rotaIzquierda` | rotaIzquierda 3 [3,4,2,2,5] ⇒ [2,5,3,4,2] |
| J | `tieneRepetidos` | tieneRepetidos [4,5,3,2,6,7] ⇒ false |

3. En el reporte: **Observaciones** (en orden cronológico, con diagramas, código, paquetes, clases y métodos) y **Referencias**. Las dos están listas al final de este README (secciones 3 y 9).

✅ **Las 10 operaciones dan exactamente los resultados del PDF** en las dos implementaciones, iterativa y recursiva. `Pruebas.java` lo comprueba automáticamente (133 pruebas, 0 fallas).

---

## 2. Estructura del repositorio (organizador de paquetes)

```
Practica03/
├── src/
│   ├── interfaces/ed/ito/
│   │   ├── Lista.java                  ← interfaz vista en clase (punto 1)
│   │   └── ListaOperaciones.java       ← operaciones A–J (punto 2), extiende Lista
│   ├── excepciones/ed/ito/
│   │   ├── ExcepcionDeListaLlena.java
│   │   └── ExcepcionDeListaVacia.java
│   ├── listas/ed/ito/
│   │   ├── ListaEstatica.java          ← MEMORIA ESTÁTICA (arreglo)
│   │   ├── Nodo.java                   ← nodo de la lista enlazada
│   │   └── ListaEnlazada.java          ← MEMORIA DINÁMICA (nodos)
│   └── ito/ed/clases/
│       ├── MyApp.java                  ← MAIN: demo con los ejemplos del PDF
│       └── Pruebas.java                ← MAIN: pruebas automáticas
├── run.sh                              ← compila y ejecuta desde terminal
├── Practica03.iml, .idea/              ← proyecto de IntelliJ (con configuraciones MyApp y Pruebas)
└── .project, .classpath                ← proyecto de Eclipse
```

| Paquete | Contenido |
|---|---|
| `interfaces.ed.ito` | Interfaces del TDA: `Lista`, `ListaOperaciones` |
| `excepciones.ed.ito` | Excepciones propias: `ExcepcionDeListaLlena`, `ExcepcionDeListaVacia` |
| `listas.ed.ito` | Implementaciones: `ListaEstatica`, `ListaEnlazada`, `Nodo` |
| `ito.ed.clases` | Aplicación: `MyApp` (demo), `Pruebas` |

### Diagrama de clases

```mermaid
classDiagram
    direction TB
    class Lista~E~ {
        <<interface>>
        +addLast(E item)
        +addFirst(E item)
        +addEnesima(E item, int i)
        +addOrd(E item)
        +removeLast() E
        +removeFirst() E
        +removeEnesima(int i) E
        +removeItem(E item) E
        +first() E
        +last() E
        +size() int
        +isEmpty() boolean
        +isFull() boolean
        +getItem(int i) E
        +search(E item) int
        +clear()
    }
    class ListaOperaciones~E~ {
        <<interface>>
        +reverse() / reverseRec()
        +take(n) / takeRec(n)
        +drop(n) / dropRec(n)
        +init() / initRec()
        +union(otra) / unionRec(otra)
        +diferencia(otra) / diferenciaRec(otra)
        +interseccion(otra) / interseccionRec(otra)
        +rotaDerecha(n) / rotaDerechaRec(n)
        +rotaIzquierda(n) / rotaIzquierdaRec(n)
        +tieneRepetidos() / tieneRepetidosRec()
    }
    class ListaEstatica~E~ {
        -E[] items
        -int size
        +ListaEstatica(int capacidad)
    }
    class ListaEnlazada~E~ {
        -Nodo~E~ inicio
        -Nodo~E~ fin
        -int size
        +ListaEnlazada()
    }
    class Nodo~E~ {
        -E item
        -Nodo~E~ sig
    }
    Lista <|-- ListaOperaciones
    ListaOperaciones <|.. ListaEstatica
    ListaOperaciones <|.. ListaEnlazada
    ListaEnlazada --> Nodo
    Nodo --> Nodo : sig
```

---

## 3. Qué se hizo, paso a paso (en orden cronológico)

> Esta sección sirve directamente como el apartado de **Observaciones** del reporte.

### Paso 1: Excepciones propias

`ExcepcionDeListaLlena` y `ExcepcionDeListaVacia` heredan de `Exception` (son *checked*), igual que las de la cola de la Práctica 2. Por eso los métodos que las pueden lanzar llevan `throws` y quien los usa debe ponerlos en `try/catch`.

| Excepción | Cuándo se lanza |
|---|---|
| `ExcepcionDeListaLlena` | `addLast`, `addFirst`, `addEnesima`, `addOrd` cuando el arreglo ya no tiene espacio (solo pasa en la estática) |
| `ExcepcionDeListaVacia` | `remove…`, `first`, `last`, `getItem`, `search`, `init` cuando la lista está vacía |

Para una **posición inválida** (por ejemplo `getItem(50)` en una lista de 5) se lanza `IndexOutOfBoundsException`, la excepción estándar de Java, porque la lista no está vacía, solo se pidió una posición que no existe.

### Paso 2: La interfaz `Lista<E>`

Es **exactamente la interfaz del PDF** (mismos nombres, parámetros y excepciones). Se le agregó documentación a cada método. Decisiones:

- Las posiciones se cuentan **desde 0**, como en los arreglos de Java. `getItem(0)` es el primero.
- `search(item)` regresa la posición de la **primera** aparición o `-1` si no está.
- `removeItem(item)` elimina la primera aparición y la regresa. Si no está, regresa `null`.
- `addOrd(item)` inserta en orden **ascendente**. Supone que la lista ya está ordenada (por ejemplo, si siempre se usa `addOrd`). Por eso las clases piden `E extends Comparable<E>`, igual que los árboles del profesor (`ArbolBinario<T extends Comparable<T>>`).

### Paso 3: `ListaEstatica<E>`, memoria estática

Usa un **arreglo de tamaño fijo** `items` y un contador `size`. Los elementos siempre ocupan las casillas `0 .. size-1` **sin huecos**, así el siguiente lugar libre siempre es `items[size]`.

```
capacidad 8, size 5
indice:  0   1   2   3   4   5   6   7
items: [ 4 | 5 | 3 | 2 | 3 | _ | _ | _ ]
```

Como `E extends Comparable<E>`, el arreglo se crea como `Comparable[]` y se convierte (cast). Con `new Object[]` habría un `ClassCastException`:

```java
items = (E[]) new Comparable[capacidad];
```

**Insertar o eliminar en medio obliga a recorrer elementos.** Para no repetir ese código en cada método se hicieron dos ayudantes privados:

```java
/** Recorre a la derecha desde i para abrir un hueco y guarda ahí el elemento. */
private void insertaEn(int i, E item) {
    for (int j = size; j > i; j--)
        items[j] = items[j - 1];
    items[i] = item;
    size++;
}

/** Quita el elemento de la posición i y recorre a la izquierda para tapar el hueco. */
private E quitaEn(int i) {
    E item = items[i];
    for (int j = i; j < size - 1; j++)
        items[j] = items[j + 1];
    items[--size] = null;
    return item;
}
```

```
addFirst(9):  [ 4 | 5 | 3 | _ ]  →  recorrer →  [ _ | 4 | 5 | 3 ]  →  [ 9 | 4 | 5 | 3 ]
removeFirst:  [ 9 | 4 | 5 | 3 ]  →  recorrer →  [ 4 | 5 | 3 | _ ]
```

Así, los métodos públicos solo revisan las condiciones (lleno, vacío, índice válido) y llaman al ayudante:

| Método | Cómo funciona |
|---|---|
| `addLast` | `items[size++] = item` (no recorre nada) |
| `addFirst` | `insertaEn(0, item)` |
| `addEnesima(item, i)` | `insertaEn(i, item)`, con `0 ≤ i ≤ size` |
| `addOrd` | avanza mientras `items[i] <= item` y hace `insertaEn(i, item)` |
| `removeLast` | `quitaEn(size-1)` (no recorre nada) |
| `removeFirst` | `quitaEn(0)` |
| `removeEnesima(i)` | `quitaEn(i)` |
| `removeItem(item)` | `search(item)` y luego `quitaEn(posición)` |
| `isFull` | `size == items.length` |

### Paso 4: `Nodo<E>` y `ListaEnlazada<E>`, memoria dinámica

Cada `Nodo` guarda un elemento y la referencia al **siguiente** nodo (`sig`). La lista guarda referencias al **primer** nodo (`inicio`) y al **último** (`fin`), además de `size`:

```
inicio                                  fin
  |                                      |
  v                                      v
[4| ]──>[5| ]──>[3| ]──>[2| ]──>[3|null]
```

- Los nodos se crean con `new` cuando se necesitan, así que **la lista nunca se llena**: `isFull()` siempre regresa `false`.
- Por eso, en `ListaEnlazada` los métodos `add…` **no declaran** `throws ExcepcionDeListaLlena`. Java permite que una clase *quite* excepciones al implementar un método de la interfaz, y así no hay que usar `try/catch` cuando se trabaja directamente con una `ListaEnlazada`.
- Tener `fin` hace que `addLast` sea directo (no hay que recorrer toda la lista).

| Método | Cómo funciona |
|---|---|
| `addLast` | `fin.setSig(nuevo); fin = nuevo;` |
| `addFirst` | `inicio = new Nodo(item, inicio);` |
| `addEnesima(item, i)` | camina hasta el nodo `i-1` y "engancha" el nuevo después de él |
| `addOrd` | camina mientras el siguiente sea `<= item` y engancha ahí |
| `removeFirst` | `inicio = inicio.getSig();` |
| `removeLast` | camina hasta el **penúltimo**, le pone `sig = null` y lo vuelve `fin` |
| `removeEnesima(i)` | camina hasta el nodo `i-1` y se "brinca" el nodo `i`: `anterior.setSig(anterior.getSig().getSig())` |
| `getItem(i)` | camina `i` nodos desde `inicio` |
| `clear` | `inicio = fin = null` (el recolector de basura libera los nodos) |

```
removeEnesima(2):   [4]──>[5]──>[3]──>[2]      →      [4]──>[5]──┐  [3]  ┌──>[2]
                                                                 └───────┘
```

#### Comparación estática vs dinámica

| Operación | `ListaEstatica` (arreglo) | `ListaEnlazada` (nodos) |
|---|---|---|
| `addLast` | O(1) | O(1) (gracias a `fin`) |
| `addFirst` | O(n): recorre todo a la derecha | O(1) |
| `removeFirst` | O(n): recorre todo a la izquierda | O(1) |
| `removeLast` | O(1) | O(n): hay que encontrar el penúltimo |
| `getItem(i)` | O(1): acceso directo | O(n): hay que caminar |
| ¿Se llena? | Sí (`ExcepcionDeListaLlena`) | No |

### Paso 5: La interfaz `ListaOperaciones<E>`

Para el punto 2 se hizo una segunda interfaz que **extiende** a `Lista<E>`, así no se tocó la interfaz del profesor. Cada operación aparece dos veces: `reverse()` (iterativa) y `reverseRec()` (recursiva).

Todas regresan `ListaOperaciones<E>`. Así el resultado también tiene las operaciones y se pueden **encadenar**:

```java
a.dropRec(1).reverse().take(2)
```

Las operaciones con dos listas (`union`, `diferencia`, `interseccion`) reciben `Lista<E> otra`, o sea **cualquier** implementación. Se puede hacer la unión de una estática con una enlazada.

### Paso 6: Las operaciones A–J (punto 2)

#### Regla 1: nunca se modifica la lista original

Todas las operaciones crean una lista **nueva** y le van agregando elementos. La original solo se **lee**. En `rotaDerechaRec`/`rotaIzquierdaRec`, que sí mueven elementos, primero se hace una **copia** y se trabaja sobre ella.

#### Regla 2: el patrón recursivo es el mismo del profesor

En el árbol del profesor, `preorden()` (público) llama a `preorden(NodoEnlazado r, List l)` (privado). El parámetro extra dice "dónde voy" y la lista `l` acumula el resultado. Aquí es igual:

- **Estática**: el parámetro extra es un **índice** `i`. El caso base es `i >= size` (ya no quedan elementos).
- **Enlazada**: el parámetro extra es un **nodo** `r`. El caso base es `r == null` (se acabó la lista), igual que en los árboles.

Ejemplo con `reverse` en las dos implementaciones:

```java
// ESTÁTICA: avanza por índices, del último al primero
public ListaOperaciones<E> reverseRec() {
    return reverse(size - 1, nueva(size));
}
private ListaEstatica<E> reverse(int i, ListaEstatica<E> r) {
    if (i < 0)                  // caso base: ya no quedan
        return r;
    r.agrega(items[i]);
    return reverse(i - 1, r);   // llamada recursiva con el anterior
}

// ENLAZADA: avanza por nodos; cada elemento se inserta AL INICIO de la nueva
public ListaOperaciones<E> reverseRec() {
    return reverse(inicio, new ListaEnlazada<E>());
}
private ListaEnlazada<E> reverse(Nodo<E> r, ListaEnlazada<E> l) {
    if (r == null)              // caso base: se acabó la lista
        return l;
    l.addFirst(r.getItem());
    return reverse(r.getSig(), l);
}
```

#### Cómo se resolvió cada operación

Las versiones recursivas siguen la definición de Haskell, que es como el PDF presenta las funciones (`x:xs` = primer elemento `x` y el resto `xs`).

| | Operación | Iterativa (idea) | Recursiva (definición) |
|---|---|---|---|
| A | `reverse` | recorrer del último al primero (estática) o insertar cada uno **al inicio** de la nueva (enlazada) | `reverse (x:xs) = reverse xs ++ [x]` |
| B | `take n` | copiar mientras `i < n` y queden elementos | `take n (x:xs) = x : take (n-1) xs`; base: `n <= 0` o lista vacía |
| C | `drop n` | brincarse los `n` primeros y copiar el resto | `drop n (x:xs) = drop (n-1) xs`; base: `n <= 0` o vacía → copiar lo que queda |
| D | `init` | copiar todos menos el último | `init [x] = []`, `init (x:xs) = x : init xs`; vacía → `ExcepcionDeListaVacia` |
| E | `union a b` | copiar todos los de `a` y luego todos los de `b` | copia recursiva de `a` + agregar recursivamente los de `b` |
| F | `diferencia a b` | quedarse con los de `a` que **NO** están en `b` | filtro recursivo + búsqueda recursiva en `b` |
| G | `interseccion a b` | quedarse con los de `a` que **SÍ** están en `b` | mismo filtro recursivo (`filtra(otra, true, …)`) |
| H | `rotaDerecha n` | el que queda en `i` viene de `(i - k) mod size` | `rotaDerecha k xs = rotaDerecha (k-1) (ultimo : init xs)`; base: `k == 0` |
| I | `rotaIzquierda n` | el que queda en `i` viene de `(i + k) mod size` | `rotaIzquierda k (x:xs) = rotaIzquierda (k-1) (xs ++ [x])`; base: `k == 0` |
| J | `tieneRepetidos` | doble ciclo: cada elemento contra los que siguen | `tieneRepetidos (x:xs) = (x está en xs) \|\| tieneRepetidos xs` |

**Rotaciones**, ejemplo `rotaDerecha 2 [3,4,2,2,5]`:

```
posición destino i :   0    1    2    3    4
viene de (i-2) mod 5:  3    4    0    1    2
resultado          : [ 2 ,  5 ,  3 ,  4 ,  2 ]
```

En la enlazada, la versión iterativa (`copiaCircular`) se para en el nodo donde empieza la rotación, copia hasta el final y "da la vuelta" a `inicio`:

```java
r = r.getSig() == null ? inicio : r.getSig();
```

Primero `n` se normaliza con `k = ((n % size) + size) % size`. Así rotar 7 en una lista de 5 es igual que rotar 2, y un `n` negativo rota hacia el otro lado. Esto también evita que la recursión dé vueltas de más.

**Diferencia e intersección** usan un solo método recursivo, `filtra(otra, debeEstar, …)`:

```java
// debeEstar = false -> diferencia     debeEstar = true -> interseccion
if (contieneRec(otra, items[i], 0) == debeEstar)
    r.agrega(items[i]);
return filtra(otra, debeEstar, i + 1, r);
```

#### Decisiones de interpretación (por si el profe pregunta)

- **`union` = concatenar**: el ejemplo del PDF conserva el 3 repetido (`[4,5,6,7,3,2,3]`), así que es "una lista seguida de la otra", no unión de conjuntos.
- **`diferencia` / `interseccion` = filtrar la primera lista** (como `filter` en Haskell): se respeta el orden de la primera lista. Si la primera trae repetidos que cumplen la condición, se quedan.
- **`take`/`drop` con `n` mayor al tamaño o negativo** no truenan: `take 20` da toda la lista, `drop 20` da `[]`, `take 0` da `[]` (igual que en Haskell).
- **`init` de una lista vacía** lanza `ExcepcionDeListaVacia` (en Haskell también es error).
- **Capacidad en la estática**: la lista resultado tiene la misma capacidad que la original. En `union` es al menos `size + otra.size()`, para que siempre quepan los dos.

### Paso 7: `MyApp` y `Pruebas`

- **`MyApp`** corre todo con los **ejemplos del PDF**, primero con `ListaEstatica` y después con `ListaEnlazada`. Para cada operación imprime el resultado **iterativo**, el **recursivo** y la lista **original**, para que se vea que no cambió. También muestra el punto 1 y las dos excepciones.
- **`Pruebas`** compara cada resultado contra el esperado y al final imprime `Pasaron: X Fallaron: Y`. Revisa: el punto 1, los 10 ejemplos del PDF (iterativo y recursivo, en las dos implementaciones), que la original no cambie, casos límite (lista vacía, `n` mayor al tamaño, `n` negativo, rotar 0 o `size` veces, unión con vacía…), que el resultado sea independiente de la original, operaciones entre una estática y una enlazada, y el encadenamiento.

Las dos clases usan un `Supplier` (una "fábrica" de listas) para correr **el mismo código** con las dos implementaciones:

```java
demo("Lista ESTATICA", () -> new ListaEstatica<Integer>(10));
demo("Lista DINAMICA", () -> new ListaEnlazada<Integer>());
```

---

## 4. Cómo ejecutarlo

### IntelliJ
1. *File → Open* → seleccionar la carpeta `Practica03`.
2. Si pide SDK, elegir cualquier JDK 11 o superior.
3. Arriba a la derecha elegir la configuración **MyApp** (demo) o **Pruebas** y dar ▶. También se puede dar clic al ▶ verde junto al `main`.

### Eclipse (como el profesor)
1. *File → Import → General → Existing Projects into Workspace* → seleccionar `Practica03` (ya trae `.project` y `.classpath`).
   - O bien: crear un proyecto Java nuevo y copiar la carpeta `src`.
2. Clic derecho en `MyApp.java` o `Pruebas.java` → *Run As → Java Application*.

### Terminal (macOS / Linux)
```bash
./run.sh            # demo con los ejemplos del PDF
./run.sh pruebas    # pruebas automáticas
```

---

## 5. Ejemplo de salida (`./run.sh`)

Extracto real (la parte de la lista dinámica es igual, salvo que nunca se llena):

```
==============================================================
 Lista ESTATICA (arreglo de tamano fijo)
==============================================================
--- Punto 1: operaciones de la interfaz Lista ---
isEmpty()                 -> true
addLast 4, 5, 3           -> [4,5,3]
addFirst 9                -> [9,4,5,3]
addEnesima(7, 2)          -> [9,4,7,5,3]
first() / last()          -> 9 / 3
getItem(3)                -> 5
search(3) / search(100)   -> 4 / -1
size() / isFull()         -> 5 / false
removeFirst()             -> 9   [4,7,5,3]
removeLast()              -> 3   [4,7,5]
removeEnesima(1)          -> 7   [4,5]
removeItem(5)             -> 5   [4]
clear()                   -> []  isEmpty: true
addOrd 5, 1, 8, 3, 5      -> [1,3,5,5,8]
removeFirst() en vacia    -> ExcepcionDeListaVacia: La lista no tiene un primer elemento!!
11 addLast (capacidad 10) -> ExcepcionDeListaLlena: La lista esta llena!!

--- Punto 2: operaciones (iterativa | recursiva | original) ---
A) reverse [4,5,3,2,3]
     => iterativo: [3,2,3,5,4]   recursivo: [3,2,3,5,4]   original: [4,5,3,2,3]
B) take 3 [4,5,3,2,3,4,1,6]
     => iterativo: [4,5,3]   recursivo: [4,5,3]   original: [4,5,3,2,3,4,1,6]
C) drop 2 [5,6,3,1,2]
     => iterativo: [3,1,2]   recursivo: [3,1,2]   original: [5,6,3,1,2]
D) init [3,4,5,6,3,2]
     => iterativo: [3,4,5,6,3]   recursivo: [3,4,5,6,3]   original: [3,4,5,6,3,2]
E) union [4,5,6] [7,3,2,3]
     => iterativo: [4,5,6,7,3,2,3]   recursivo: [4,5,6,7,3,2,3]   original: [4,5,6]
F) diferencia [4,5,2,3] [3,4,1,2]
     => iterativo: [5]   recursivo: [5]   original: [4,5,2,3]
G) interseccion [3,4,2,2] [4,1,3]
     => iterativo: [3,4]   recursivo: [3,4]   original: [3,4,2,2]
H) rotaDerecha 2 [3,4,2,2,5]
     => iterativo: [2,5,3,4,2]   recursivo: [2,5,3,4,2]   original: [3,4,2,2,5]
I) rotaIzquierda 3 [3,4,2,2,5]
     => iterativo: [2,5,3,4,2]   recursivo: [2,5,3,4,2]   original: [3,4,2,2,5]
J) tieneRepetidos [4,5,3,2,6,7]
     => iterativo: false   recursivo: false   original: [4,5,3,2,6,7]
J) tieneRepetidos [4,5,3,2,5]
     => iterativo: true   recursivo: true   original: [4,5,3,2,5]

==============================================================
 Lista DINAMICA (nodos enlazados)
==============================================================
...
11 addLast                -> [0,1,2,3,4,5,6,7,8,9,10] (la dinamica nunca se llena)
...
```

Y `./run.sh pruebas`:

```
Pasaron: 133   Fallaron: 0
```

---

## 6. Requisitos → dónde están en el código

| Requisito | Dónde |
|---|---|
| Interfaz `Lista` vista en clase | `interfaces/ed/ito/Lista.java` |
| Lista en memoria estática | `listas/ed/ito/ListaEstatica.java` |
| Lista en memoria dinámica | `listas/ed/ito/ListaEnlazada.java` + `Nodo.java` |
| Excepciones de lista llena / vacía | `excepciones/ed/ito/` |
| Operaciones A–J | `interfaces/ed/ito/ListaOperaciones.java` (firmas) e implementadas en las dos clases |
| Versión iterativa | `reverse()`, `take(n)`, … |
| Versión recursiva | `reverseRec()`, `takeRec(n)`, …, cada una con su ayudante `private` recursivo |
| No modificar la original | todas crean una lista nueva; `MyApp` imprime la original y `Pruebas` lo verifica |

## 7. Glosario rápido de métodos privados (ayudantes)

| Clase | Método | Para qué |
|---|---|---|
| `ListaEstatica` | `insertaEn(i, x)` / `quitaEn(i)` | abrir / cerrar hueco recorriendo elementos |
| `ListaEstatica` | `agrega(x)` | agregar al final de una lista nueva (ya se sabe que hay espacio) |
| `ListaEstatica` | `nueva(cap)` | crear la lista resultado con suficiente capacidad |
| `ListaEstatica` | `copia(i, r)` | copiar recursivamente desde la posición `i` |
| `ListaEnlazada` | `nodo(i)` | caminar hasta el nodo de la posición `i` |
| `ListaEnlazada` | `quitaPrimero()` / `quitaUltimo()` | quitar sin revisar si está vacía (lo revisa quien la llama) |
| `ListaEnlazada` | `copia(r, l)` | copiar recursivamente los nodos desde `r` |
| `ListaEnlazada` | `copiaCircular(desde)` | rotaciones iterativas |
| ambas | `elemento(l, j)` | leer la posición `j` de **otra** lista (cualquier implementación) |
| ambas | `contiene` / `contieneRec` | buscar si un elemento está en otra lista (iterativa / recursiva) |
| ambas | `filtra(otra, debeEstar, …)` | diferencia e intersección recursivas |
| ambas | `pasos(n)` | normalizar `n` de rotación a `0..size-1` |

---

## 8. Posibles preguntas del profesor

- **¿Por qué la enlazada no lanza `ExcepcionDeListaLlena`?** Porque la memoria es dinámica: se crea un nodo nuevo cada vez. `isFull()` siempre es `false`.
- **¿Cómo garantizan que la original no cambia?** Las operaciones solo **leen** `items`/los nodos de `this` y escriben en una lista nueva. `Pruebas` lo verifica después de cada operación.
- **¿Cuál es el caso base de las recursivas?** En la estática, `i >= size` (o `i < 0` en `reverse`). En la enlazada, `r == null`. En `take`/`drop` también `n <= 0`, y en las rotaciones `k == 0`.
- **¿Por qué `(E[]) new Comparable[n]` y no `new E[n]`?** Java no permite crear arreglos de un tipo genérico. Como `E extends Comparable`, después del *type erasure* el arreglo real es `Comparable[]` (mismo truco que `ArbolBinario` del profesor con `NodoArreglo[]`).

---

## 9. Referencias

- Goodrich, M. T., Tamassia, R. y Goldwasser, M. H. (2014). *Data Structures and Algorithms in Java* (6.ª ed.). Wiley. Cap. 3 (listas enlazadas) y cap. 7 (listas basadas en arreglo).
- Cairó, O. y Guardati, S. (2006). *Estructuras de datos* (3.ª ed.). McGraw-Hill. Capítulo de listas (estáticas y enlazadas).
- Joyanes Aguilar, L. y Zahonero Martínez, I. (2008). *Estructuras de datos en Java*. McGraw-Hill. Listas enlazadas y recursividad.
- Lipovača, M. (2011). *Learn You a Haskell for Great Good!* No Starch Press. Cap. 2 y 5 (funciones `reverse`, `take`, `drop`, `init` y su definición recursiva). <http://learnyouahaskell.com/>
- Haskell `Data.List`, documentación oficial: <https://hackage.haskell.org/package/base/docs/Data-List.html>
- Oracle. *The Java Tutorials: Generics* (restricciones de arreglos genéricos y *type erasure*): <https://docs.oracle.com/javase/tutorial/java/generics/restrictions.html>
- Código visto en clase: `ArbolBinario` / `ArbolEnlazado` (patrón de métodos recursivos privados) y la interfaz `Lista` del PDF de la práctica.
