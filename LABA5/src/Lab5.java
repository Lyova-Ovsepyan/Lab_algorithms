import java.util.*;
import java.io.*;
import java.util.Locale;


public class Lab5 {

    /** Результат теста */
    static class TestResult {
        int vertices;
        int edges;
        double timeMs;
        double totalDistance;

        TestResult(int v, int e, double time, double totalDist) {
            vertices = v;
            edges = e;
            timeMs = time;
            totalDistance = totalDist;
        }
    }

    public static void main(String[] args) {

        // Параметры для генерации графов
        int[] verticesList = {10, 20, 50, 100};
        int[] minConnections = {3, 4, 10, 20};
        int testsPerGraph = 10;  // количество тестов для каждого графа

        List<TestResult> allResults = new ArrayList<>();
        GraphGenerator generator = new GraphGenerator(42);

        // Тестирование для каждого размера графа
        for (int idx = 0; idx < verticesList.length; idx++) {
            int vertices = verticesList[idx];
            int minConn = minConnections[idx];

            System.out.println("ГРАФ С " + vertices + " ВЕРШИНАМИ");
            System.out.println("Минимальное соединений: " + minConn);

            // Генерируем граф
            Graph graph = generator.generateConnectedGraph(vertices, minConn);

            // Проверяем связность
            if (!generator.isConnected(graph)) {
                System.out.println("ОШИБКА: Граф не связный!");
                continue;
            }

            // Считаем количество рёбер
            int edges = countEdges(graph);
            System.out.println("Количество рёбер: " + edges);

            // Выводим матрицу смежности для маленького графа
            if (vertices <= 20) {
                graph.printAdjacencyMatrix();
            }

            // Серия тестов
            System.out.println("\nСерия из " + testsPerGraph + " тестов:");
            System.out.println("№ | Время (мс) | Сумма расстояний");
            System.out.println("--|------------|-----------------");

            double totalTime = 0;
            double totalDistance = 0;

            for (int test = 1; test <= testsPerGraph; test++) {
                FloydWarshall fw = new FloydWarshall(vertices);
                double time = fw.compute(graph);

                // Считаем сумму всех кратчайших путей
                double sumDist = 0;
                for (int i = 0; i < vertices; i++) {
                    for (int j = 0; j < vertices; j++) {
                        if (fw.getShortestPath(i, j) != Graph.getINF()) {
                            sumDist += fw.getShortestPath(i, j);
                        }
                    }
                }

                totalTime += time;
                totalDistance += sumDist;

                System.out.printf("%2d | %10.3f | %15.0f%n", test, time, sumDist);
            }

            double avgTime = totalTime / testsPerGraph;
            double avgDistance = totalDistance / testsPerGraph;

            System.out.println();
            System.out.println("Среднее время: " + String.format("%.3f", avgTime) + " мс");
            System.out.println("Средняя сумма расстояний: " + String.format("%.0f", avgDistance));

            allResults.add(new TestResult(vertices, edges, avgTime, avgDistance));

            // Выводим пример пути для маленького графа
            if (vertices <= 20) {
                FloydWarshall fw = new FloydWarshall(vertices);
                fw.compute(graph);

                System.out.println("\nПримеры кратчайших путей:");
                printPathExample(fw, 0, vertices - 1);
                if (vertices > 5) {
                    printPathExample(fw, 0, vertices / 2);
                }
            }

            System.out.println();
        }

        // Вывод сводной таблицы
        System.out.println("СВОДНАЯ ТАБЛИЦА РЕЗУЛЬТАТОВ");
        System.out.println("Вершины | Рёбра  | Время (мс) | Сумма путей");
        System.out.println("--------|--------|------------|-------------");
        for (TestResult result : allResults) {
            System.out.printf("%7d | %6d | %10.3f | %11.0f%n",
                    result.vertices, result.edges, result.timeMs, result.totalDistance);
        }

        // Сохраняем результаты в CSV
        saveToCSV(allResults);

    }

    /**
     * Посчитать количество рёбер в графе
     */
    static int countEdges(Graph graph) {
        int count = 0;
        int vertices = graph.getVertices();
        for (int i = 0; i < vertices; i++) {
            for (int j = i + 1; j < vertices; j++) {
                if (graph.hasEdge(i, j)) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Вывести пример пути
     */
    static void printPathExample(FloydWarshall fw, int from, int to) {
        double dist = fw.getShortestPath(from, to);
        List<Integer> path = fw.getPath(from, to);

        System.out.print("Путь " + from + " → " + to + ": ");
        System.out.print(path);
        System.out.println(" (длина: " + (int)dist + ")");
    }

    /**
     * Сохранить результаты в CSV файл
     */
    static void saveToCSV(List<TestResult> results) {
        try (PrintWriter w = new PrintWriter(new FileWriter("laba5_results.csv"))) {
            w.println("Vertices,Edges,TimeMs,TotalDistance");
            for (TestResult r : results) {
                w.printf(Locale.US, "%d,%d,%.3f,%.0f%n",
                        r.vertices, r.edges, r.timeMs, r.totalDistance);
            }
        } catch (IOException e) {
            System.out.println("Ошибка CSV: " + e.getMessage());
        }
    }
}