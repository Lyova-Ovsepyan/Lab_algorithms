import java.util.*;

/**
 * Генератор связных взвешенных графов
 * Гарантирует что все вершины достижимы
 */
public class GraphGenerator {
    private Random random;
    private static final int MIN_WEIGHT = 1;
    private static final int MAX_WEIGHT = 20;

    /**
     * Конструктор генератора
     * @param seed seed для воспроизводимости
     */
    public GraphGenerator(long seed) {
        this.random = new Random(seed);
    }

    /**
     * Сгенерировать связный взвешенный граф
     * @param vertices количество вершин
     * @param minConnections минимальное количество связей на вершину
     * @return связный граф
     */
    public Graph generateConnectedGraph(int vertices, int minConnections) {
        Graph graph = new Graph(vertices);

        // Шаг 1: Создаём остовное дерево для гарантии связности
        // Соединяем вершины последовательно: 0-1, 1-2, 2-3, ...
        // Это гарантирует, что из любой вершины можно добраться до любой другой
        for (int i = 0; i < vertices - 1; i++) {
            int weight = MIN_WEIGHT + random.nextInt(MAX_WEIGHT - MIN_WEIGHT + 1);
            graph.addEdge(i, i + 1, weight);  // добавляем ребро между соседними вершинами
        }

        // Шаг 2: Добавляем случайные рёбра до достижения minConnections
        // Проходим по каждой вершине и проверяем, сколько у неё связей
        for (int v = 0; v < vertices; v++) {
            int connections = countConnections(graph, v);  // текущее количество связей вершины v

            // Добавляем рёбра, пока у вершины не станет достаточно связей
            while (connections < minConnections) {
                // Выбираем случайную вершину для соединения
                int to = random.nextInt(vertices);

                // Проверяем: не соединяем вершину с самой собой и не создаём повторяющиеся рёбра
                if (to != v && !graph.hasEdge(v, to)) {
                    // Случайный вес в заданном диапазоне
                    int weight = MIN_WEIGHT + random.nextInt(MAX_WEIGHT - MIN_WEIGHT + 1);
                    graph.addEdge(v, to, weight);
                    connections++;  // увеличиваем счётчик связей
                }
            }
        }

        return graph;
    }

    /**
     * Посчитать количество соединений у вершины
     */
    private int countConnections(Graph graph, int vertex) {
        int count = 0;
        for (int i = 0; i < graph.getVertices(); i++) {
            if (graph.hasEdge(vertex, i)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Проверить что граф связный (все вершины достижимы)
     */
    public boolean isConnected(Graph graph) {
        int vertices = graph.getVertices();
        boolean[] visited = new boolean[vertices];
        Queue<Integer> queue = new LinkedList<>();

        // BFS из вершины 0
        queue.offer(0);
        visited[0] = true;
        int visitedCount = 1;

        while (!queue.isEmpty()) {
            int current = queue.poll();

            for (int next = 0; next < vertices; next++) {
                if (graph.hasEdge(current, next) && !visited[next]) {
                    visited[next] = true;
                    visitedCount++;
                    queue.offer(next);
                }
            }
        }

        return visitedCount == vertices;
    }
}