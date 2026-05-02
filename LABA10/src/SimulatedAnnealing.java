import java.util.*;

/**
 * Метод имитации отжига для поиска глобального минимума
 *
 * Функция: F(x) = x² + 10 - 10·cos(2π·x)
 * Глобальный минимум: x = 0, F(0) = 0
 *
 * Алгоритм быстрого отжига:
 * - T(k) = T₀ / k
 * - Генерация нового кандидата: x_new = x + T·C(0,1) (распределение Коши)
 * - Вероятность принятия: P = exp(-ΔF/T) при ΔF > 0, иначе 1
 */
public class SimulatedAnnealing {

    private final double initialTemp;
    private final double minTemp;
    private final Random random;

    /**
     * Конструктор
     * @param initialTemp начальная температура
     * @param minTemp минимальная температура (критерий остановки)
     * @param seed зерно для генерации случайных чисел
     */
    public SimulatedAnnealing(double initialTemp, double minTemp, long seed) {
        this.initialTemp = initialTemp;
        this.minTemp = minTemp;
        this.random = new Random(seed);
    }

    /**
     * Целевая функция: F(x) = x² + 10 - 10·cos(2π·x)
     */
    public static double f(double x) {
        return x * x + 10 - 10 * Math.cos(2 * Math.PI * x);
    }

    /**
     * Быстрое охлаждение: T(k) = T₀ / k
     */
    private double temperature(int iteration) {
        if (iteration <= 0) return initialTemp;
        return initialTemp / iteration;
    }

    /**
     * Генерация нового кандидата через распределение Коши
     * x_new = x + T * C(0,1)
     * C(0,1) генерируется через tan(π·(U - 0.5)), где U ~ Uniform(0,1)
     */
    private double generateCandidate(double current, double temp) {
        double u = random.nextDouble();
        double cauchy = Math.tan(Math.PI * (u - 0.5));
        return current + temp * cauchy;
    }

    /**
     * Вероятность принятия худшего решения
     * P = 1, если ΔF < 0 (решение лучше)
     * P = exp(-ΔF/T), если ΔF ≥ 0 (решение хуже)
     */
    private double acceptanceProbability(double deltaF, double temp) {
        if (deltaF < 0) return 1.0;
        return Math.exp(-deltaF / temp);
    }

    /**
     * Результат оптимизации
     */
    public static class Result {
        public final double bestX;
        public final double bestF;
        public final int iterations;
        public final double finalTemp;
        public final long timeNano;

        public Result(double bestX, double bestF, int iterations, double finalTemp, long timeNano) {
            this.bestX = bestX;
            this.bestF = bestF;
            this.iterations = iterations;
            this.finalTemp = finalTemp;
            this.timeNano = timeNano;
        }

        public double getTimeMs() {
            return timeNano / 1_000_000.0;
        }

        public double getError() {
            return Math.abs(bestF - 0.0);
        }

        @Override
        public String toString() {
            return String.format(Locale.US,
                    "x=%.8f, F=%.8f, итераций=%d, время=%.3f мс, ошибка=%.2e",
                    bestX, bestF, iterations, getTimeMs(), getError());
        }
    }

    /**
     * Запуск алгоритма отжига
     * @param startX начальная точка
     * @return результат оптимизации
     */
    public Result optimize(double startX) {
        long startTime = System.nanoTime();

        double currentX = startX;
        double currentF = f(currentX);

        double bestX = currentX;
        double bestF = currentF;

        int iteration = 1;
        double temp = initialTemp;

        while (temp > minTemp) {
            // 1. Генерируем нового кандидата
            double candidateX = generateCandidate(currentX, temp);
            double candidateF = f(candidateX);

            // 2. Вычисляем разницу
            double deltaF = candidateF - currentF;

            // 3. Решаем, принимать или нет
            if (random.nextDouble() < acceptanceProbability(deltaF, temp)) {
                currentX = candidateX;
                currentF = candidateF;

                // 4. Обновляем лучший результат
                if (currentF < bestF) {
                    bestX = currentX;
                    bestF = currentF;
                }
            }

            // 5. Охлаждаем
            iteration++;
            temp = temperature(iteration);
        }

        long endTime = System.nanoTime();
        return new Result(bestX, bestF, iteration, temp, endTime - startTime);
    }

    /**
     * Запуск с несколькими попытками (для статистики)
     */
    public static Result optimizeMultiple(double startX, double initialTemp, double minTemp,
                                          int attempts, long baseSeed) {
        double bestX = 0;
        double bestF = Double.MAX_VALUE;
        long totalTime = 0;
        int totalIterations = 0;

        for (int i = 0; i < attempts; i++) {
            SimulatedAnnealing sa = new SimulatedAnnealing(initialTemp, minTemp, baseSeed + i);
            Result r = sa.optimize(startX + i * 0.1);

            totalTime += r.timeNano;
            totalIterations += r.iterations;

            if (r.bestF < bestF) {
                bestF = r.bestF;
                bestX = r.bestX;
            }
        }

        return new Result(bestX, bestF / attempts, totalIterations / attempts, minTemp, totalTime / attempts);
    }
}