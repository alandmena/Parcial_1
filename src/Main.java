class PrintJob {
    private String user;
    private int pages;
    private char priority;
    private long tiempo_llegada;

    PrintJob(String user, int pages, char priority) {
        this.user = user;
        this.pages = pages;
        this.priority = validarPrioridad(priority);
        this.tiempo_llegada = System.nanoTime();
    }

    PrintJob(String user, int pages) {
        this(user, pages, 'M');
    }

    private char validarPrioridad(char priority) {
        char upper = Character.toUpperCase(priority);
        return (upper == 'H' || upper == 'M' || upper == 'L') ? upper : 'M';
    }

    String getUser() { return user; }
    int getPages() { return pages; }
    char getPriority() { return priority; }
    long getTiempo_llegada() { return tiempo_llegada; }

    @Override
    public String toString() {
        return user + " (" + pages + " páginas, prioridad " + priority + ")";
    }
}

class Nodo {
    PrintJob job;
    Nodo next;

    Nodo(PrintJob job) {
        this.job = job;
        this.next = null;
    }
}

class PrintQueue {
    private Nodo cabezaH, colaH;
    private Nodo cabezaM, colaM;
    private Nodo cabezaL, colaL;
    private int size;

    PrintQueue() {
        cabezaH = colaH = null;
        cabezaM = colaM = null;
        cabezaL = colaL = null;
        size = 0;
    }

    void enqueue(PrintJob job) {
        Nodo newNodo = new Nodo(job);

        switch(job.getPriority()) {
            case 'H':
                if (colaH == null) {
                    cabezaH = colaH = newNodo;
                } else {
                    colaH.next = newNodo;
                    colaH = newNodo;
                }
                break;
            case 'M':
                if (colaM == null) {
                    cabezaM = colaM = newNodo;
                } else {
                    colaM.next = newNodo;
                    colaM = newNodo;
                }
                break;
            case 'L':
                if (colaL == null) {
                    cabezaL = colaL = newNodo;
                } else {
                    colaL.next = newNodo;
                    colaL = newNodo;
                }
                break;
        }
        size++;
    }

    PrintJob dequeue() {
        if (size == 0) return null;

        PrintJob job = null;

        if (cabezaH != null) {
            job = cabezaH.job;
            cabezaH = cabezaH.next;
            if (cabezaH == null) colaH = null;
        } else if (cabezaM != null) {
            job = cabezaM.job;
            cabezaM = cabezaM.next;
            if (cabezaM == null) colaM = null;
        } else if (cabezaL != null) {
            job = cabezaL.job;
            cabezaL = cabezaL.next;
            if (cabezaL == null) colaL = null;
        }

        if (job != null) size--;
        return job;
    }

    boolean isEmpty() {
        return size == 0;
    }

    int size() {
        return size;
    }
}

class PrintService {
    private PrintQueue queue = new PrintQueue();

    void submitJob(PrintJob job) {
        queue.enqueue(job);
    }

    void processNext() {
        PrintJob job = queue.dequeue();
        if (job != null) {
            IO.println("Imprimiendo: " + job);
        } else {
            IO.println("No hay trabajos pendientes");
        }
    }

    void processAll() {
        int cont = 0;
        while (!queue.isEmpty()) {
            processNext();
            cont++;
        }
    }
}

void main() {
    PrintService service = new PrintService();

    service.submitJob(new PrintJob("Ana", 2, 'H'));
    service.submitJob(new PrintJob("Carlos", 3, 'H'));
    service.submitJob(new PrintJob("Juan", 5, 'M'));
    service.submitJob(new PrintJob("Maria", 4, 'M'));
    service.submitJob(new PrintJob("Luis", 10));

    service.processAll();

}

/*1. Complejidad de Operaciones para cada Opción

A
enqueue(PrintJob job): O(1) - La operación es constante porque:

        Determinar la prioridad del trabajo: O(1)
        Añadirlo al final de la cola correspondiente: O(1)
        Incrementar el contador size: O(1)

dequeue(): O(1) - La operación es constante porque:

        Verificar si hay trabajos en prioridad H: O(1)
        Si no, verificar en prioridad M: O(1)
        Si no, verificar en prioridad L: O(1)
        Extraer el primer elemento de la cola correspondiente: O(1)

B
enqueue(PrintJob job): O(n) en el peor caso - Porque para mantener la lista ordenada por prioridad, en el peor caso debe recorrer toda la lista (n elementos) para encontrar la posición correcta de inserción.

dequeue(): O(1) - Extraer el primer elemento de una lista enlazada es constante.

2.
Suponga que el sistema recibe N trabajos y luego los procesa todos.
Para cada opción:
a. Determine la complejidad total del proceso completo:
i. Insertar los N trabajos: O(N)
ii. Procesar los N trabajos: O(N)

b. Exprese el resultado usando notación asintótica.

3. Basándose en su análisis:
a. ¿Cuál implementación es más eficiente en el peor caso?
Opción A (tres colas). Procesa N trabajos en tiempo lineal (N pasos).
La Opción B puede necesitar cuadrático (N² pasos), que es mucho más lento cuando hay muchos trabajos.

b. ¿Cuál sería más simple de mantener?
Opción A (tres colas). El código es más corto, fácil de entender y de cambiar.
La Opción B tiene una lógica de ordenación más complicada y propensa a errores.

c. Justifique su respuesta con argumentos de complejidad y diseño.

Complejidad: La Opción A siempre es más rápida (O(N) vs posible O(N²)).

Diseño: La Opción A es más clara. Cada prioridad tiene su propia cola, lo que hace el código obvio y fácil de depurar o ampliar.
 */