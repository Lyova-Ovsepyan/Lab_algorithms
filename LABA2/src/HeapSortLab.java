import java.util.*;
import java.io.*;

public class HeapSortLab {

    // Класс для хранения результатов одного запуска
    static class RunResult {
        double time;
        long heapifyCalls;  // вызовы внутренней функции
        long buildHeapCalls; // вызовы функции построения кучи
        int recursionDepth;

        RunResult(double time, long heapifyCalls, long buildHeapCalls, int recursionDepth) {
            this.time = time;
            this.heapifyCalls = heapifyCalls;
            this.buildHeapCalls = buildHeapCalls;
            this.recursionDepth = recursionDepth;
        }
    }

    // Класс статистики серии
    static class SeriesStatistics {
        int arraySize;
        double minTime, maxTime, avgTime;
        double avgHeapify, avgBuildHeap, avgDepth;

        SeriesStatistics(int arraySize, List<RunResult> results) {
            this.arraySize = arraySize;
            double sumTime = 0, sumHeapify = 0, sumBuild = 0, sumDepth = 0;
            double minT = Double.MAX_VALUE, maxT = Double.MIN_VALUE;

            for (RunResult r : results) {
                sumTime += r.time; sumHeapify += r.heapifyCalls;
                sumBuild += r.buildHeapCalls; sumDepth += r.recursionDepth;
                if (r.time < minT) minT = r.time;
                if (r.time > maxT) maxT = r.time;
            }

            int n = results.size();
            minTime = minT; maxTime = maxT; avgTime = sumTime / n;
            avgHeapify = sumHeapify / n; avgBuildHeap = sumBuild / n; avgDepth = sumDepth / n;
        }
    }

    static class Metrics {
        long heapifyCalls = 0, buildHeapCalls = 0;
        int currentDepth = 0, maxDepth = 0;

        void reset() { heapifyCalls = buildHeapCalls = currentDepth = maxDepth = 0; }
    }

    // heapify (внутренняя функция построения кучи)
    private static void heapify(double[] arr, int n, int i, Metrics m) {
        m.heapifyCalls++; m.currentDepth++;
        if (m.currentDepth > m.maxDepth) m.maxDepth = m.currentDepth;

        int largest = i, l = 2*i+1, r = 2*i+2;
        if (l < n && arr[l] > arr[largest]) largest = l;
        if (r < n && arr[r] > arr[largest]) largest = r;

        if (largest != i) {
            double t = arr[i]; arr[i] = arr[largest]; arr[largest] = t;
            heapify(arr, n, largest, m);
        }
        m.currentDepth--;
    }

    // buildMaxHeap (функция построения кучи)
    private static void buildMaxHeap(double[] arr, Metrics m) {
        m.buildHeapCalls++;
        int n = arr.length, start = n/2 - 1;
        for (int i = start; i >= 0; i--) heapify(arr, n, i, m);
    }

    /**
     * Пирамидальная сортировка
     * Сначала строим кучу из массива, потом поочередно
     * меняем корень (самый большой) с концом и
     * восстанавливаем кучу через heapify
     */
    static RunResult heapSort(double[] arr) {
        Metrics m = new Metrics();  // считаем метрики
        int n = arr.length;

        buildMaxHeap(arr, m);  // строим max-кучу из массива

        // по одному достаём максимумы в конец
        for (int i = n-1; i > 0; i--) {
            // корень в конец (отсортировано)
            double tmp = arr[0];
            arr[0] = arr[i];
            arr[i] = tmp;

            // восстанавливаем кучу меньшего размера
            heapify(arr, i, 0, m);
        }

        return new RunResult(0, m.heapifyCalls, m.buildHeapCalls, m.maxDepth);
    }

    // Генерация массива
    static double[] generateRandomArray(int size, Random r) {
        double[] arr = new double[size];
        for (int i = 0; i < size; i++) arr[i] = r.nextDouble()*2-1;
        return arr;
    }

    // Серия тестов
    static SeriesStatistics runSeries(int size, int runs, Random r) {
        List<RunResult> results = new ArrayList<>();
        for (int i = 0; i < runs; i++) {
            double[] arr = generateRandomArray(size, r);
            long st = System.nanoTime();
            RunResult res = heapSort(arr);
            long et = System.nanoTime();
            res.time = (et-st)/1e9;
            results.add(res);
        }
        return new SeriesStatistics(size, results);
    }

    // Сохранение CSV
    static void saveResultsToCSV(List<SeriesStatistics> stats) throws IOException {
        try (PrintWriter w = new PrintWriter("heap_sort_results.csv")) {
            w.println("Размер,Среднее время(с),Мин время(с),Макс время(с),"+
                    "Heapify,BuildHeap,Глубина рекурсии");
            for (SeriesStatistics s : stats)
                w.printf("%d,%.6f,%.6f,%.6f,%.0f,%.0f,%.2f%n",
                        s.arraySize,s.avgTime,s.minTime,s.maxTime,
                        s.avgHeapify,s.avgBuildHeap,s.avgDepth);
        }
    }

    public static void main(String[] args) throws IOException {
        Random r = new Random(42);
        int[] sizes = {1000,2000,4000,8000,16000,32000,64000,128000};
        int runs = 20;
        List<SeriesStatistics> stats = new ArrayList<>();

        System.out.println("Размер | Мин. время (с) | Сред. время (с) | Макс. время (с) | Сред. обмены | Сред. проходы");
        System.out.println("-------|-----------------|------------------|------------------|--------------|---------------");

        for (int s : sizes) {
            SeriesStatistics st = runSeries(s, runs, r);
            stats.add(st);
            System.out.printf("%6d | %15.6f | %16.6f | %16.6f | %12.0f | %13.0f%n",
                    st.arraySize, st.minTime, st.avgTime, st.maxTime,
                    st.avgHeapify, st.avgBuildHeap);  // avgDepth убираем из таблицы
        }

        saveResultsToCSV(stats);
    }
}