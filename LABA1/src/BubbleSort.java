import java.util.*;
import java.io.*;

public class BubbleSort {

    // Класс для хранения результатов одного запуска
    static class RunResult {
        double time; // время в миллисекундах
        long swaps; // количество обменов
        int passes; // количество проходов

        public RunResult(double time, long swaps, int passes) {
            this.time = time;
            this.swaps = swaps;
            this.passes = passes;
        }
    }

    // Класс для хранения статистики серии
    static class SeriesStatistics {
        int arraySize;
        double minTime;
        double maxTime;
        double avgTime;
        double avgSwaps;
        double avgPasses;

        public SeriesStatistics(int arraySize, List<RunResult> results) {
            this.arraySize = arraySize;

            double sumTime = 0, sumSwaps = 0, sumPasses = 0;
            double minTime = Double.MAX_VALUE;
            double maxTime = Double.MIN_VALUE;

            for (RunResult r : results) {
                sumTime += r.time;
                sumSwaps += r.swaps;
                sumPasses += r.passes;

                if (r.time < minTime) minTime = r.time;
                if (r.time > maxTime) maxTime = r.time;
            }

            this.minTime = minTime;
            this.maxTime = maxTime;
            this.avgTime = sumTime / results.size();
            this.avgSwaps = sumSwaps / results.size();
            this.avgPasses = sumPasses / results.size();
        }

    }

    /**
     * Сортировка пузырьком с подсчётом операций
     * Идея простая: идём по массиву, сравниваем соседей, меняем если не по порядку
     * Повторяем пока не отсортируется
     */
    static RunResult bubbleSort(double[] arr) {
        long startTime = System.nanoTime();  // Засекаем время

        int n = arr.length;
        long swaps = 0;      // Сколько раз поменяли элементы местами
        int passes = 0;      // Сколько раз прошлись по массиву

        // Внешний цикл — делаем проходы по массиву
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;  // Флаг: был ли хоть один обмен
            passes++;

            // Внутренний цикл - сравниваем соседние элементы
            // (n - i - 1) потому что последние i элементов уже на своих местах
            for (int j = 0; j < n - i - 1; j++) {
                // Если левый больше правого - меняем местами
                if (arr[j] > arr[j + 1]) {
                    double temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;

                    swaps++;
                    swapped = true;
                }
            }

            // Если не было обменов - массив уже отсортирован, можно выйти
            if (!swapped) break;
        }

        long endTime = System.nanoTime();
        double timeMs = (endTime - startTime) / 1_000_000.0;

        return new RunResult(timeMs, swaps, passes);
    }


    // Генерация массива случайных чисел
    public static double[] generateRandomArray(int size, Random random) {
        double[] arr = new double[size];
        for (int i = 0; i < size; i++) {
            arr[i] = random.nextDouble() * 2.0 - 1.0; // от -1 до 1
        }
        return arr;
    }

    // Проведение серии экспериментов
    public static SeriesStatistics runSeries(int arraySize, int runsPerSeries, Random random) {
        List<RunResult> results = new ArrayList<>();

        for (int run = 0; run < runsPerSeries; run++) {
            double[] arr = generateRandomArray(arraySize, random);
            RunResult result = bubbleSort(arr);
            results.add(result);
        }

        return new SeriesStatistics(arraySize, results);
    }

    // Главный метод
    public static void main(String[] args) throws IOException {
        Random random = new Random(42); // Фиксированный seed для воспроизводимости

        int[] arraySizes = {1000, 2000, 4000, 8000, 16000, 32000, 64000, 128000};
        int runsPerSeries = 20;

        List<SeriesStatistics> allStatistics = new ArrayList<>();

        System.out.println("Размер | Мин. время (мс) | Сред. время (мс) | Макс. время (мс) | Сред. обмены | Сред. проходы");
        System.out.println("-------|-----------------|------------------|------------------|--------------|---------------");

        // Проведение экспериментов для каждого размера массива
        for (int size : arraySizes) {
            SeriesStatistics stats = runSeries(size, runsPerSeries, random);
            allStatistics.add(stats);

            System.out.printf("%6d | %15.4f | %16.4f | %16.4f | %12.0f | %13.0f%n",
                stats.arraySize, stats.minTime, stats.avgTime, stats.maxTime, 
                stats.avgSwaps, stats.avgPasses);
        }

        // Сохранение результатов в CSV для построения графиков
        saveResultsToCSV(allStatistics);

        System.out.println("\nРезультаты сохранены в файл results.csv");
    }

    // Сохранение результатов в CSV файл
    public static void saveResultsToCSV(List<SeriesStatistics> statistics) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter("results.csv"))) {
            writer.println("ArraySize,MinTime,AvgTime,MaxTime,AvgSwaps,AvgPasses,TheoreticalComplexity");

            // Константа для O(n^2) - подбирается для масштабирования
            double c = 0.000001; // Подбирается так, чтобы график был выше наихудшего случая

            for (SeriesStatistics stat : statistics) {
                long n = stat.arraySize;
                double theoretical = c * n * n; // O(n^2)

                writer.printf("%d,%.6f,%.6f,%.6f,%.0f,%.0f,%.6f%n",
                    stat.arraySize, stat.minTime, stat.avgTime, stat.maxTime,
                    stat.avgSwaps, stat.avgPasses, theoretical);
            }
        }
    }
}
