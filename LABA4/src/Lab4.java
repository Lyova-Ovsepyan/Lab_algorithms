import java.util.*;
import java.io.*;

public class Lab4 {

    /**
     * Класс для хранения результатов бенчмарка
     */
    static class BenchmarkResult {
        int num;           // номер теста
        int vertices;      // количество вершин
        int edges;         // количество рёбер
        double bfsTime;    // время выполнения BFS (мс)
        double dfsTime;    // время выполнения DFS (мс)
        boolean found;     // найден ли путь

        BenchmarkResult(int n, int v, int e, double b, double d, boolean f) {
            num = n; vertices = v; edges = e;
            bfsTime = b; dfsTime = d; found = f;
        }
    }

    public static void main(String[] args) {

        // Запускаем все тесты
        testRepresentations();          // тест представлений графа
        testPathFinding();              // тест поиска путей
        List<BenchmarkResult> res = benchmark();   // бенчмарк производительности
        saveCSV(res);                   // сохраняем результаты в файл

    }

    /**
     * Тест 1: Проверка всех представлений графа
     * (матрица смежности, матрица инцидентности, список смежности, список рёбер)
     */
    static void testRepresentations() {
        System.out.println("Тест 1. 4 представления графа");

        // Создаём тестовый граф: 4 вершины, неориентированный
        Graph g = new Graph(4, false);
        g.addEdge(0, 1, 1.0);   // ребро между вершинами 0 и 1
        g.addEdge(0, 2, 2.0);   // ребро между вершинами 0 и 2
        g.addEdge(1, 3, 3.0);   // ребро между вершинами 1 и 3
        g.addEdge(2, 3, 4.0);   // ребро между вершинами 2 и 3

        System.out.println("Граф: " + g);
        System.out.println();

        // 1. Матрица смежности (показывает, есть ли ребро между вершинами)
        System.out.println("1. Матрица смежности (4x4):");
        int[][] adjMatrix = g.getAdjacencyMatrix();
        printMatrix(adjMatrix);
        System.out.println();

        // 2. Матрица инцидентности (показывает, какие рёбра инцидентны вершинам)
        System.out.println("2. Матрица инцидентности (4x4):");
        int[][] incMatrix = g.getIncidenceMatrix();
        printMatrix(incMatrix);
        System.out.println();

        // 3. Список смежности (для каждой вершины список соседей)
        System.out.println("3. Список смежности:");
        List<List<Integer>> adjList = g.getAdjacencyList();
        for (int i = 0; i < adjList.size(); i++) {
            System.out.println("  Вершина " + i + ": " + adjList.get(i));
        }
        System.out.println();

        // 4. Список рёбер (все рёбра с весами)
        System.out.println("4. Список рёбер:");
        for (Graph.Edge edge : g.getEdgeList()) {
            System.out.println("  " + edge);
        }

    }

    /**
     * Тест 2: Сравнение BFS и DFS на линейном графе
     */
    static void testPathFinding() {
        System.out.println("Тест 2. Поиск пути BFS vs DFS");

        // Создаём линейный граф из 6 вершин: 0-1-2-3-4-5
        Graph g = new Graph(6, false);
        g.addEdge(0, 1, 1.0);
        g.addEdge(1, 2, 2.0);
        g.addEdge(2, 3, 3.0);
        g.addEdge(3, 4, 4.0);
        g.addEdge(4, 5, 5.0);

        // Ищем путь от вершины 0 до вершины 5
        Graph.SearchResult bfs = g.bfs(0, 5);   // поиск в ширину
        Graph.SearchResult dfs = g.dfs(0, 5);   // поиск в глубину

        System.out.println("BFS: " + (bfs.found ? "Путь найден: " + bfs.path : "Не найден") +
                ", время: " + bfs.timeMs + " мс");
        System.out.println("DFS: " + (dfs.found ? "Путь найден: " + dfs.path : "Не найден") +
                ", время: " + dfs.timeMs + " мс");

    }

    /**
     * Тест 3: Бенчмарк производительности BFS и DFS
     * @return список результатов для сохранения
     */
    static List<BenchmarkResult> benchmark() {
        System.out.println("Тест 3. Бенчмарк: 10 графов");
        System.out.println(" №  | Вершины | Рёбра | BFS (мс) | DFS (мс) | Путь найден");
        System.out.println("----|---------|-------|----------|----------|-------------");

        // Создаём генератор графов с ограничениями
        GraphGenerator gen = new GraphGenerator(100, 1000, 200, 5000,
                10, false, 10, 10, 42);
        List<BenchmarkResult> results = new ArrayList<>();

        // Тестируем графы с возрастающим количеством вершин
        for (int i = 1; i <= 10; i++) {
            int v = 100 + (i - 1) * 100;  // 100, 200, 300, ..., 1000 вершин
            Graph g = gen.generateWithVertices(v);

            // Выбираем случайные начальную и конечную вершины
            Random r = new Random(42 + i);
            int start = r.nextInt(v);
            int end = r.nextInt(v);
            while (end == start) end = r.nextInt(v);  // чтобы не совпадали

            // Запускаем поиск пути
            Graph.SearchResult bfs = g.bfs(start, end);
            Graph.SearchResult dfs = g.dfs(start, end);

            // Выводим результаты в таблицу
            System.out.printf("%3d | %7d | %5d | %8.3f | %8.3f | %s%n",
                    i, v, g.getEdges(), bfs.timeMs, dfs.timeMs, bfs.found ? "Да" : "Нет");

            // Сохраняем результат
            results.add(new BenchmarkResult(i, v, g.getEdges(),
                    bfs.timeMs, dfs.timeMs, bfs.found));
        }


        return results;
    }

    /**
     * Сохранение результатов бенчмарка в CSV файл
     * @param results список результатов для сохранения
     */
    static void saveCSV(List<BenchmarkResult> results) {
        try (PrintWriter w = new PrintWriter(new FileWriter("lab4_results.csv"))) {
            // Заголовок CSV
            w.println("GraphNum,Vertices,Edges,BFS_Time,DFS_Time,PathFound");

            // Записываем каждую строку
            for (BenchmarkResult r : results) {
                w.printf("%d,%d,%d,%.3f,%.3f,%b%n",
                        r.num, r.vertices, r.edges, r.bfsTime, r.dfsTime, r.found);
            }

            System.out.println();
            System.out.println("Результаты: lab4_results.csv ");
        } catch (IOException e) {
            System.out.println("Ошибка CSV: " + e.getMessage());
        }
    }


    /**
     * Вывод матрицы в консоль в удобном для чтения формате
     * @param matrix матрица для вывода
     */
    static void printMatrix(int[][] matrix) {
        for (int[] row : matrix) {
            System.out.print("  [");
            for (int j = 0; j < row.length; j++) {
                System.out.printf("%2d", row[j]);
                if (j < row.length - 1) System.out.print(", ");
            }
            System.out.println("]");
        }
    }
}


