import java.util.*;

/**
 * Реализация графа с представлением в виде матриц и списков
 * Поддерживает поиск путей (BFS и DFS)
 */
public class Graph {
    private int vertices;                    // количество вершин
    private List<Edge> edges;                // список рёбер
    private boolean directed;                // ориентированный или нет
    private List<List<Integer>> adjList;     // список смежности

    /**
     * Внутренний класс - ребро графа
     */
    public static class Edge {
        int from, to;           // начальная и конечная вершина
        double weight;          // вес ребра

        public Edge(int from, int to, double weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }

        @Override
        public String toString() {
            return String.format("(%d → %d, w=%.2f)", from, to, weight);
        }
    }

    /**
     * Конструктор графа
     * @param vertices количество вершин
     * @param directed true - ориентированный, false - неориентированный
     */
    public Graph(int vertices, boolean directed) {
        this.vertices = vertices;
        this.directed = directed;
        this.edges = new ArrayList<>();
        this.adjList = new ArrayList<>();
        // Создаём пустые списки для каждой вершины
        for (int i = 0; i < vertices; i++)
            adjList.add(new ArrayList<>());
    }

    /**
     * Добавление ребра
     */
    public void addEdge(int from, int to, double weight) {
        edges.add(new Edge(from, to, weight));
        adjList.get(from).add(to);           // добавляем в список смежности
        if (!directed)
            adjList.get(to).add(from);        // для неориентированного - обратное ребро
    }

    /**
     * Получение матрицы смежности
     * Матрица: 1 - есть ребро, 0 - нет ребра
     */
    public int[][] getAdjacencyMatrix() {
        int[][] matrix = new int[vertices][vertices];  // создаём таблицу V×V

        for (Edge e : edges) {                        // проходим по всем рёбрам
            matrix[e.from][e.to] = 1;                 // ставим 1 где есть ребро

            if (!directed)                            // если неориентированный
                matrix[e.to][e.from] = 1;             // ставим 1 и в обратную сторону
        }
        return matrix;
    }

    /**
     * Получение матрицы инцидентности
     * Строки = вершины, столбцы = рёбра
     * Для ориентированного: -1 (начало), 1 (конец)
     * Для неориентированного: 1 (инцидентна)
     */
    public int[][] getIncidenceMatrix() {
        int[][] matrix = new int[vertices][edges.size()];
        for (int i = 0; i < edges.size(); i++) {
            Edge e = edges.get(i);
            // Для ориентированного графа: начало = -1, конец = 1
            matrix[e.from][i] = directed ? -1 : 1;
            matrix[e.to][i] = 1;              // вершина инцидентна ребру
        }
        return matrix;
    }

    // Геттеры для представлений графа
    public List<List<Integer>> getAdjacencyList() { return adjList; }
    public List<Edge> getEdgeList() { return edges; }

    /**
     * Поиск в ширину (BFS) - находит кратчайший путь по количеству рёбер
     */
    public SearchResult bfs(int start, int end) {
        long startT = System.nanoTime();

        // Если начальная вершина равна конечной
        if (start == end)
            return new SearchResult(true, Arrays.asList(start), 0);

        boolean[] visited = new boolean[vertices];  // посещённые вершины
        int[] parent = new int[vertices];           // откуда пришли в каждую вершину
        Arrays.fill(parent, -1);
        Queue<Integer> q = new LinkedList<>();      // очередь для BFS

        q.offer(start);
        visited[start] = true;
        boolean found = false;

        // Обход в ширину
        while (!q.isEmpty()) {
            int cur = q.poll();
            if (cur == end) {
                found = true;
                break;
            }
            // Перебираем всех соседей текущей вершины
            for (int nb : adjList.get(cur)) {
                if (!visited[nb]) {
                    visited[nb] = true;
                    parent[nb] = cur;              // запоминаем, откуда пришли
                    q.offer(nb);
                }
            }
        }

        // Восстанавливаем путь от конечной вершины к начальной
        List<Integer> path = new ArrayList<>();
        if (found) {
            for (int cur = end; cur != -1; cur = parent[cur])
                path.add(cur);
            Collections.reverse(path);              // разворачиваем в правильном порядке
        }

        double timeMs = (System.nanoTime() - startT) / 1_000_000.0;
        return new SearchResult(found, path, timeMs);
    }

    /**
     * Поиск в глубину (DFS) - рекурсивный обход
     */
    public SearchResult dfs(int start, int end) {
        long startT = System.nanoTime();

        if (start == end)
            return new SearchResult(true, Arrays.asList(start), 0);

        boolean[] visited = new boolean[vertices];
        int[] parent = new int[vertices];
        Arrays.fill(parent, -1);

        // Запускаем рекурсивный поиск
        boolean found = dfsRec(start, end, visited, parent);

        // Восстанавливаем путь
        List<Integer> path = new ArrayList<>();
        if (found) {
            for (int cur = end; cur != -1; cur = parent[cur])
                path.add(cur);
            Collections.reverse(path);
        }

        double timeMs = (System.nanoTime() - startT) / 1_000_000.0;
        return new SearchResult(found, path, timeMs);
    }

    /**
     * Рекурсивная реализация поиска в глубину
     */
    private boolean dfsRec(int cur, int end, boolean[] vis, int[] par) {
        vis[cur] = true;
        if (cur == end) return true;               // нашли путь

        for (int nb : adjList.get(cur)) {          // перебираем соседей
            if (!vis[nb]) {
                par[nb] = cur;                      // запоминаем предка
                if (dfsRec(nb, end, vis, par))
                    return true;                    // нашли путь глубже
            }
        }
        return false;                               // путь не найден
    }

    /**
     * Класс для хранения результата поиска пути
     */
    public static class SearchResult {
        public boolean found;          // найден ли путь
        public List<Integer> path;     // найденный путь (список вершин)
        public double timeMs;          // время выполнения в миллисекундах

        public SearchResult(boolean f, List<Integer> p, double t) {
            found = f;
            path = p;
            timeMs = t;
        }
    }

    // Геттеры
    public int getVertices() { return vertices; }
    public int getEdges() { return edges.size(); }

}

