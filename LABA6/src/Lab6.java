import java.util.*;
import java.io.*;


public class Lab6 {

    /** Результаты теста */
    static class TestResult {
        int series;
        int elements;
        boolean sorted;

        // BST
        double bstInsertTime;
        double bstSearchTime;
        double bstDeleteTime;

        // AVL
        double avlInsertTime;
        double avlSearchTime;
        double avlDeleteTime;

        // Array search
        double arraySearchTime;

        TestResult(int series, int elements, boolean sorted) {
            this.series = series;
            this.elements = elements;
            this.sorted = sorted;
        }
    }

    public static void main(String[] args) {

        List<TestResult> allResults = new ArrayList<>();
        Random random = new Random(42);

        int numSeries = 10;
        int searchOperations = 1000;
        int deleteOperations = 1000;

        for (int i = 0; i < numSeries; i++) {
            int elements = (int) Math.pow(2, 10 + i);
            System.out.println("СЕРИЯ " + (i + 1) + ": " + elements + " элементов");

            // Тест 1: Случайные данные
            System.out.println("\n[1] СЛУЧАЙНЫЕ ДАННЫЕ");
            TestResult randomResult = testWithRandomData(
                    i, elements, random, searchOperations, deleteOperations);
            allResults.add(randomResult);

            // Тест 2: Отсортированные данные
            System.out.println("\n[2] ОТСОРТИРОВАННЫЕ ДАННЫЕ");
            TestResult sortedResult = testWithSortedData(
                    i, elements, searchOperations, deleteOperations);
            allResults.add(sortedResult);

            System.out.println();
        }

        // Вывод сводной таблицы
        printSummaryTable(allResults);

        // Сохранение результатов
        saveToCSV(allResults);

    }

    /**
     * Тест со случайными данными
     */
    static TestResult testWithRandomData(int series, int elements, Random random,
                                         int searchOps, int deleteOps) {

        // Генерируем случайный массив
        Integer[] dataArray = new Integer[elements];
        for (int i = 0; i < elements; i++) {
            dataArray[i] = random.nextInt(Integer.MAX_VALUE);
        }

        // Создаём деревья
        BinarySearchTree<Integer> bst = new BinarySearchTree<>();
        AVLTree<Integer> avl = new AVLTree<>();

        // Тест вставки BST
        System.out.println("Вставка в BST...");
        long startTime = System.nanoTime();
        for (Integer val : dataArray) {
            bst.insert(val);
        }
        long bstInsertTime = System.nanoTime() - startTime;

        // Тест вставки AVL
        startTime = System.nanoTime();
        for (Integer val : dataArray) {
            avl.insert(val);
        }
        long avlInsertTime = System.nanoTime() - startTime;

        // Тест поиска BST
        long bstSearchTotal = 0;
        for (int i = 0; i < searchOps; i++) {
            Integer searchVal = dataArray[random.nextInt(elements)];
            startTime = System.nanoTime();
            bst.search(searchVal);
            bstSearchTotal += System.nanoTime() - startTime;
        }

        // Тест поиска AVL
        long avlSearchTotal = 0;
        for (int i = 0; i < searchOps; i++) {
            Integer searchVal = dataArray[random.nextInt(elements)];
            startTime = System.nanoTime();
            avl.search(searchVal);
            avlSearchTotal += System.nanoTime() - startTime;
        }

        // Тест поиска в массиве
        long arraySearchTotal = 0;
        for (int i = 0; i < searchOps; i++) {
            Integer searchVal = dataArray[random.nextInt(elements)];
            startTime = System.nanoTime();
            Arrays.binarySearch(dataArray, searchVal);
            arraySearchTotal += System.nanoTime() - startTime;
        }

        // Тест удаления BST
        Integer[] deleteData = new Integer[deleteOps];
        for (int i = 0; i < deleteOps; i++) {
            deleteData[i] = dataArray[random.nextInt(elements)];
        }

        long bstDeleteTotal = 0;
        for (Integer val : deleteData) {
            startTime = System.nanoTime();
            bst.delete(val);
            bstDeleteTotal += System.nanoTime() - startTime;
        }

        // Тест удаления AVL
        long avlDeleteTotal = 0;
        for (Integer val : deleteData) {
            startTime = System.nanoTime();
            avl.delete(val);
            avlDeleteTotal += System.nanoTime() - startTime;
        }

        // Создаём результат
        TestResult result = new TestResult(series, elements, false);
        result.bstInsertTime = bstInsertTime / 1_000_000.0; // мс
        result.bstSearchTime = (bstSearchTotal / searchOps) / 1_000.0; // мкс
        result.bstDeleteTime = (bstDeleteTotal / deleteOps) / 1_000.0; // мкс

        result.avlInsertTime = avlInsertTime / 1_000_000.0; // мс
        result.avlSearchTime = (avlSearchTotal / searchOps) / 1_000.0; // мкс
        result.avlDeleteTime = (avlDeleteTotal / deleteOps) / 1_000.0; // мкс

        result.arraySearchTime = (arraySearchTotal / searchOps) / 1_000.0; // мкс

        System.out.printf("BST: вставка=%.2f мс, поиск=%.3f мкс, удаление=%.3f мкс%n",
                result.bstInsertTime, result.bstSearchTime, result.bstDeleteTime);
        System.out.printf("AVL: вставка=%.2f мс, поиск=%.3f мкс, удаление=%.3f мкс%n",
                result.avlInsertTime, result.avlSearchTime, result.avlDeleteTime);
        System.out.printf("Массив: поиск=%.3f мкс%n", result.arraySearchTime);

        return result;
    }

    /**
     * Тест с отсортированными данными
     */
    static TestResult testWithSortedData(int series, int elements,
                                         int searchOps, int deleteOps) {

        // Генерируем отсортированный массив
        Integer[] dataArray = new Integer[elements];
        for (int i = 0; i < elements; i++) {
            dataArray[i] = i;
        }

        // Создаём деревья
        BinarySearchTree<Integer> bst = new BinarySearchTree<>();
        AVLTree<Integer> avl = new AVLTree<>();

        Random random = new Random(42 + series);

        // Тест вставки BST
        long startTime = System.nanoTime();
        for (Integer val : dataArray) {
            bst.insert(val);
        }
        long bstInsertTime = System.nanoTime() - startTime;

        // Тест вставки AVL
        startTime = System.nanoTime();
        for (Integer val : dataArray) {
            avl.insert(val);
        }
        long avlInsertTime = System.nanoTime() - startTime;

        // Тест поиска BST
        long bstSearchTotal = 0;
        for (int i = 0; i < searchOps; i++) {
            Integer searchVal = dataArray[random.nextInt(elements)];
            startTime = System.nanoTime();
            bst.search(searchVal);
            bstSearchTotal += System.nanoTime() - startTime;
        }

        // Тест поиска AVL
        long avlSearchTotal = 0;
        for (int i = 0; i < searchOps; i++) {
            Integer searchVal = dataArray[random.nextInt(elements)];
            startTime = System.nanoTime();
            avl.search(searchVal);
            avlSearchTotal += System.nanoTime() - startTime;
        }

        // Тест поиска в массиве
        long arraySearchTotal = 0;
        for (int i = 0; i < searchOps; i++) {
            Integer searchVal = dataArray[random.nextInt(elements)];
            startTime = System.nanoTime();
            Arrays.binarySearch(dataArray, searchVal);
            arraySearchTotal += System.nanoTime() - startTime;
        }

        // Тест удаления BST
        Integer[] deleteData = new Integer[deleteOps];
        for (int i = 0; i < deleteOps; i++) {
            deleteData[i] = dataArray[random.nextInt(elements)];
        }

        long bstDeleteTotal = 0;
        for (Integer val : deleteData) {
            startTime = System.nanoTime();
            bst.delete(val);
            bstDeleteTotal += System.nanoTime() - startTime;
        }

        // Тест удаления AVL
        long avlDeleteTotal = 0;
        for (Integer val : deleteData) {
            startTime = System.nanoTime();
            avl.delete(val);
            avlDeleteTotal += System.nanoTime() - startTime;
        }

        // Создаём результат
        TestResult result = new TestResult(series, elements, true);
        result.bstInsertTime = bstInsertTime / 1_000_000.0; // мс
        result.bstSearchTime = (bstSearchTotal / searchOps) / 1_000.0; // мкс
        result.bstDeleteTime = (bstDeleteTotal / deleteOps) / 1_000.0; // мкс

        result.avlInsertTime = avlInsertTime / 1_000_000.0; // мс
        result.avlSearchTime = (avlSearchTotal / searchOps) / 1_000.0; // мкс
        result.avlDeleteTime = (avlDeleteTotal / deleteOps) / 1_000.0; // мкс

        result.arraySearchTime = (arraySearchTotal / searchOps) / 1_000.0; // мкс

        System.out.printf("BST: вставка=%.2f мс, поиск=%.3f мкс, удаление=%.3f мкс%n",
                result.bstInsertTime, result.bstSearchTime, result.bstDeleteTime);
        System.out.printf("AVL: вставка=%.2f мс, поиск=%.3f мкс, удаление=%.3f мкс%n",
                result.avlInsertTime, result.avlSearchTime, result.avlDeleteTime);
        System.out.printf("Массив: поиск=%.3f мкс%n", result.arraySearchTime);

        return result;
    }

    /**
     * Вывод сводной таблицы
     */
    /**
     * Вывод сводной таблицы (исправленный формат)
     */
    static void printSummaryTable(List<TestResult> results) {
        System.out.println("СВОДНАЯ ТАБЛИЦА РЕЗУЛЬТАТОВ");

        System.out.printf("%-6s | %8s | %-10s | %9s | %9s | %9s | %9s%n",
                "Серия", "Элем.", "Тип", "BST вст", "AVL вст", "BST поиск", "AVL поиск");
        System.out.println("-------|----------|------------|-----------|-----------|-----------|-----------");

        for (TestResult r : results) {
            String dataType = r.sorted ? "Отсортир." : "Случайные";

            System.out.printf("%6d | %8d | %-10s | %9.2f | %9.2f | %9.3f | %9.3f%n",
                    r.series + 1,
                    r.elements,
                    dataType,
                    r.bstInsertTime,
                    r.avlInsertTime,
                    r.bstSearchTime,
                    r.avlSearchTime);
        }
    }

    /**
     * Сохранение результатов в CSV
     */
    static void saveToCSV(List<TestResult> results) {
        try (PrintWriter w = new PrintWriter(new FileWriter("laba6_results.csv"))) {
            w.println("Series,Elements,Sorted,BST_Insert_ms,AVL_Insert_ms,BST_Search_us,AVL_Search_us,Array_Search_us,BST_Delete_us,AVL_Delete_us");
            for (TestResult r : results) {
                w.printf(Locale.US, "%d,%d,%b,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f%n",
                        r.series, r.elements, r.sorted,
                        r.bstInsertTime, r.avlInsertTime,
                        r.bstSearchTime, r.avlSearchTime, r.arraySearchTime,
                        r.bstDeleteTime, r.avlDeleteTime);
            }
        } catch (IOException e) {
            System.out.println("Ошибка CSV: " + e.getMessage());
        }
    }
}