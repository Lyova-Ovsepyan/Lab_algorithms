/**
 * Класс для представления взвешенного графа
 * Использует матрицу смежности для хранения
 */
public class Graph {
    private int vertices;           // количество вершин
    private double[][] adjMatrix;   // матрица смежности
    private static final double INF = Double.POSITIVE_INFINITY;

    /**
     * Конструктор графа
     * @param vertices количество вершин
     */
    public Graph(int vertices) {
        this.vertices = vertices;
        this.adjMatrix = new double[vertices][vertices];

        // Инициализируем матрицу бесконечностями
        for (int i = 0; i < vertices; i++) {
            for (int j = 0; j < vertices; j++) {
                adjMatrix[i][j] = (i == j) ? 0 : INF;
            }
        }
    }

    /**
     * Добавить ребро с весом
     * @param from начальная вершина
     * @param to конечная вершина
     * @param weight вес ребра (1-20)
     */
    public void addEdge(int from, int to, double weight) {
        adjMatrix[from][to] = weight;
        adjMatrix[to][from] = weight; // неориентированный граф
    }

    /**
     * Получить количество вершин
     */
    public int getVertices() {
        return vertices;
    }

    /**
     * Получить матрицу смежности
     */
    public double[][] getAdjacencyMatrix() {
        return adjMatrix;
    }

    /**
     * Проверить существование ребра
     */
    public boolean hasEdge(int from, int to) {
        return adjMatrix[from][to] != INF && from != to;
    }

    /**
     * Получить вес ребра
     */
    public double getWeight(int from, int to) {
        return adjMatrix[from][to];
    }

    /**
     * Вывести матрицу смежности в консоль
     */
    public void printAdjacencyMatrix() {
        System.out.println("\nМатрица смежности:");

        // Шапка с номерами столбцов (каждый столбец шириной 4 символа)
        System.out.print("     ");
        for (int j = 0; j < vertices; j++) {
            System.out.printf("%4d ", j);
        }
        System.out.println();

        // Разделительная линия
        System.out.print("     ");
        for (int j = 0; j < vertices; j++) {
            System.out.print("-----");
        }
        System.out.println();

        // Строки матрицы
        for (int i = 0; i < vertices; i++) {
            // Номер строки слева
            System.out.printf("%2d | ", i);

            for (int j = 0; j < vertices; j++) {
                double weight = adjMatrix[i][j];
                if (weight == INF) {
                    System.out.printf("%4s ", "∞");  // ∞ как строка шириной 4
                } else {
                    System.out.printf("%4.0f ", weight);  // число шириной 4
                }
            }
            System.out.println();
        }
    }

    /**
     * Получить бесконечность (для алгоритмов)
     */
    public static double getINF() {
        return INF;
    }
}