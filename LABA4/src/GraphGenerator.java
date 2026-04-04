import java.util.*;

/**
 * Генератор случайных графов с заданными ограничениями
 */
public class GraphGenerator {
    private Random rand;               // генератор случайных чисел
    private int minV, maxV;            // минимальное и максимальное количество вершин
    private int minE, maxE;            // минимальное и максимальное количество рёбер
    private int maxPerVertex;          // максимальное количество рёбер на вершину (не используется)
    private boolean directed;          // ориентированный или нет
    private int maxIn, maxOut;         // максимальная степень входа и выхода для вершины

    /**
     * Конструктор генератора графов
     * @param minV минимальное число вершин
     * @param maxV максимальное число вершин
     * @param minE минимальное число рёбер
     * @param maxE максимальное число рёбер
     * @param maxPerVertex максимальное рёбер на вершину (зарезервировано)
     * @param directed ориентированность графа
     * @param maxIn максимальная входящая степень
     * @param maxOut максимальная исходящая степень
     * @param seed начальное значение для генератора случайных чисел
     */
    public GraphGenerator(int minV, int maxV, int minE, int maxE,
                          int maxPerVertex, boolean directed,
                          int maxIn, int maxOut, long seed) {
        this.minV = minV;
        this.maxV = maxV;
        this.minE = minE;
        this.maxE = maxE;
        this.maxPerVertex = maxPerVertex;
        this.directed = directed;
        this.maxIn = maxIn;
        this.maxOut = maxOut;
        this.rand = new Random(seed);
    }

    /**
     * Генерация графа с заданным количеством вершин
     * @param vertices количество вершин
     * @return сгенерированный граф
     */
    public Graph generateWithVertices(int vertices) {
        // Вычисляем максимально возможное количество рёбер для данного графа
        int maxPossible = directed ?
                vertices * (vertices - 1) :           // ориентированный: все пары (n*(n-1))
                vertices * (vertices - 1) / 2;         // неориентированный: без повторений и без петель

        // Выбираем случайное количество рёбер в допустимом диапазоне
        int edges = Math.min(maxE, Math.max(minE, rand.nextInt(maxPossible + 1)));

        // Создаём пустой граф
        Graph g = new Graph(vertices, directed);

        // Массивы для отслеживания текущих степеней вершин
        int[] outDeg = new int[vertices];    // исходящая степень
        int[] inDeg = new int[vertices];     // входящая степень

        // Множество для проверки уникальности рёбер (чтобы не добавлять одно и то же дважды)
        Set<String> added = new HashSet<>();

        int count = 0;      // сколько рёбер уже добавлено
        int attempts = 0;   // сколько попыток сделано

        // Добавляем рёбра, пока не наберём нужное количество
        // Ограничиваем попытки, чтобы не зависнуть в бесконечном цикле
        while (count < edges && attempts < edges * 100) {
            attempts++;

            // Случайно выбираем начальную и конечную вершины
            int from = rand.nextInt(vertices);
            int to = rand.nextInt(vertices);

            // Не добавляем петли (ребро из вершины в саму себя)
            if (from == to) continue;

            // Создаём уникальный ключ для проверки дубликатов
            String key = directed ?
                    from + "->" + to :                           // для ориентированного: "0->1"
                    Math.min(from, to) + "-" + Math.max(from, to); // для неориентированного: "0-1"

            // Проверяем, не добавляли ли уже такое ребро
            if (added.contains(key)) continue;

            // Проверяем ограничения по степеням вершин
            if (outDeg[from] >= maxOut || inDeg[to] >= maxIn) continue;

            // Добавляем ребро со случайным весом от 0 до 10
            g.addEdge(from, to, rand.nextDouble() * 10.0);

            // Запоминаем, что ребро добавлено
            added.add(key);
            outDeg[from]++;    // увеличиваем исходящую степень начальной вершины
            inDeg[to]++;       // увеличиваем входящую степень конечной вершины

            // Для неориентированного графа степени увеличиваются для обеих вершин
            if (!directed) {
                outDeg[to]++;     // в неориентированном графе "исходящая" степень - это просто степень
                inDeg[from]++;    // и входящая тоже равна степени
            }

            count++;
        }

        return g;
    }
}