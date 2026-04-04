/**
 * Алгоритм Флойда-Уоршелла для поиска кратчайших путей
 * между всеми парами вершин
 */
public class FloydWarshall {
    private double[][] dist;        // матрица кратчайших расстояний
    private int[][] next;           // матрица следующих вершин для восстановления пути
    private int vertices;
    private static final double INF = Double.POSITIVE_INFINITY;

    /**
     * Конструктор
     */
    public FloydWarshall(int vertices) {
        this.vertices = vertices;
        this.dist = new double[vertices][vertices];
        this.next = new int[vertices][vertices];
    }

    /**
     * Выполнить алгоритм Флойда-Уоршелла (поиск кратчайших путей между всеми парами вершин)
     * @param graph исходный граф
     * @return время выполнения в миллисекундах
     */
    public double compute(Graph graph) {
        long startTime = System.nanoTime();

        // Получаем матрицу весов графа (где INF означает отсутствие ребра)
        double[][] adjMatrix = graph.getAdjacencyMatrix();

        // Инициализация матриц расстояний и следующей вершины
        // dist[i][j] - кратчайшее расстояние от i до j
        // next[i][j] - следующая вершина на пути от i до j (для восстановления пути)
        for (int i = 0; i < vertices; i++) {
            for (int j = 0; j < vertices; j++) {
                dist[i][j] = adjMatrix[i][j];  // копируем начальные расстояния

                // Если ребро существует и это не петля, запоминаем следующую вершину
                if (adjMatrix[i][j] != INF && i != j) {
                    next[i][j] = j;   // прямой путь: сразу к цели
                } else {
                    next[i][j] = -1;  // нет пути
                }
            }
        }

        // Основной алгоритм: три вложенных цикла
        // k - промежуточная вершина (через которую пытаемся пройти)
        // i - начальная вершина
        // j - конечная вершина
        for (int k = 0; k < vertices; k++) {           // перебираем все возможные промежуточные вершины
            for (int i = 0; i < vertices; i++) {       // перебираем начальные вершины
                for (int j = 0; j < vertices; j++) {   // перебираем конечные вершины
                    // Проверяем, существует ли путь через вершину k
                    if (dist[i][k] != INF && dist[k][j] != INF) {
                        double newDist = dist[i][k] + dist[k][j];  // длина пути i -> k -> j

                        // Если путь через k короче текущего, запоминаем его
                        if (newDist < dist[i][j]) {
                            dist[i][j] = newDist;           // обновляем расстояние
                            next[i][j] = next[i][k];        // обновляем первую вершину на пути
                        }
                    }
                }
            }
        }

        long endTime = System.nanoTime();
        return (endTime - startTime) / 1_000_000.0;  // переводим наносекунды в миллисекунды
    }

    /**
     * Получить кратчайшее расстояние между двумя вершинами
     */
    public double getShortestPath(int from, int to) {
        return dist[from][to];
    }

    /**
     * Восстановить путь между двумя вершинами
     */
    public java.util.List<Integer> getPath(int from, int to) {
        java.util.List<Integer> path = new java.util.ArrayList<>();

        if (next[from][to] == -1) {
            return path; // пути нет
        }

        path.add(from);
        while (from != to) {
            from = next[from][to];
            path.add(from);
        }

        return path;
    }

    /**
     * Получить матрицу расстояний
     */
    public double[][] getDistanceMatrix() {
        return dist;
    }

    /**
     * Вывести матрицу кратчайших расстояний
     */
    public void printDistanceMatrix() {
        System.out.println("\nМатрица кратчайших расстояний:");
        System.out.print("     ");
        for (int i = 0; i < vertices; i++) {
            System.out.printf("%6d ", i);
        }
        System.out.println();

        for (int i = 0; i < vertices; i++) {
            System.out.printf("%3d  ", i);
            for (int j = 0; j < vertices; j++) {
                if (dist[i][j] == INF) {
                    System.out.print("     ∞ ");
                } else {
                    System.out.printf("%6.0f ", dist[i][j]);
                }
            }
            System.out.println();
        }
    }
}