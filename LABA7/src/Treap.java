import java.util.*;

/**
 * Декартово дерево (Treap = Tree + Heap)
 * Комбинирует свойства BST и кучи
 * @param <T> тип данных (должен быть сравнимым)
 */
public class Treap<T extends Comparable<T>> {

    private static class Node<E> {
        E key;
        int priority;
        Node<E> left, right;

        Node(E key, int priority) {
            this.key = key;
            this.priority = priority;
        }
    }

    private Node<T> root;
    private Random random;
    private int size;

    public Treap() {
        this.random = new Random();
    }

    public Treap(long seed) {
        this.random = new Random(seed);
    }

    /**
     * Вставка элемента
     */
    public void insert(T key) {
        root = insertRec(root, key);
        size++;
    }

    /**
     * Рекурсивная вставка элемента в Декартово дерево (Treap)
     * @param node текущий узел (корень поддерева)
     * @param key вставляемый ключ
     * @return новый корень поддерева (может измениться после поворотов)
     */
    private Node<T> insertRec(Node<T> node, T key) {
        // 1. Нашли место для вставки - создаём новый узел со случайным приоритетом
        if (node == null) {
            return new Node<>(key, random.nextInt(1000000));
        }

        // 2. Обычная вставка как в бинарном дереве поиска (по ключу)
        if (key.compareTo(node.key) < 0) {
            // Вставляем в ЛЕВОЕ поддерево
            node.left = insertRec(node.left, key);

            // Проверяем свойство кучи: приоритет ребёнка НЕ должен быть больше приоритета родителя
            // Если приоритет левого ребёнка больше - нарушено свойство кучи
            if (node.left.priority > node.priority) {
                node = rotateRight(node);  // поворачиваем направо, чтобы восстановить порядок
            }

        } else if (key.compareTo(node.key) > 0) {
            // Вставляем в ПРАВОЕ поддерево
            node.right = insertRec(node.right, key);

            // Если приоритет правого ребёнка больше - нарушено свойство кучи
            if (node.right.priority > node.priority) {
                node = rotateLeft(node);   // поворачиваем налево, чтобы восстановить порядок
            }
        }
        // Если ключ СОВПАДАЕТ - ничего не делаем (дубликаты не вставляются)

        return node;  // возвращаем (возможно новый) корень поддерева
    }

    /**
     * Поиск элемента в дереве
     * @param key искомый ключ
     * @return true - элемент найден, false - не найден
     */
    public boolean search(T key) {
        Node<T> current = root;  // начинаем поиск с корня

        // Идём вниз по дереву, пока не достигнем листа
        while (current != null) {
            int cmp = key.compareTo(current.key);  // сравниваем искомый ключ с текущим узлом

            if (cmp == 0) {
                return true;    // нашли! ключ совпадает
            }

            // Решаем, куда идти дальше:
            // cmp < 0 → искомый ключ МЕНЬШЕ → идём ВЛЕВО
            // cmp > 0 → искомый ключ БОЛЬШЕ → идём ВПРАВО
            current = cmp < 0 ? current.left : current.right;
        }

        return false;  // дошли до конца (null) — элемент не найден
    }

    /**
     * Удаление элемента
     */
    public void delete(T key) {
        root = deleteRec(root, key);
        if (root != null || size > 0) {
            size--;
        }
    }

    /**
     * Рекурсивное удаление элемента из Декартова дерева (Treap)
     * @param node текущий узел (корень поддерева)
     * @param key удаляемый ключ
     * @return новый корень поддерева (может измениться после поворотов)
     */
    private Node<T> deleteRec(Node<T> node, T key) {
        // Базовый случай: дерево пустое - нечего удалять
        if (node == null) return null;

        // 1. Ищем удаляемый узел (как в обычном бинарном дереве поиска)
        if (key.compareTo(node.key) < 0) {
            // Идём в ЛЕВОЕ поддерево
            node.left = deleteRec(node.left, key);
        } else if (key.compareTo(node.key) > 0) {
            // Идём в ПРАВОЕ поддерево
            node.right = deleteRec(node.right, key);
        } else {
            // 2. Нашли удаляемый узел!

            // Случай 1: нет левого ребёнка → правый ребёнок становится на место удаляемого
            if (node.left == null) return node.right;

            // Случай 2: нет правого ребёнка → левый ребёнок становится на место удаляемого
            if (node.right == null) return node.left;

            // Случай 3: есть ОБА ребёнка

            // Поворачиваем в сторону ребёнка с БОЛЬШИМ приоритетом
            // (чтобы "поднять" его наверх и сделать удаление проще)
            if (node.left.priority > node.right.priority) {
                // Левый ребёнок имеет больший приоритет → поворачиваем направо
                node = rotateRight(node);
                // После поворота удаляемый узел оказался в правом поддереве
                node.right = deleteRec(node.right, key);
            } else {
                // Правый ребёнок имеет больший приоритет → поворачиваем налево
                node = rotateLeft(node);
                // После поворота удаляемый узел оказался в левом поддереве
                node.left = deleteRec(node.left, key);
            }
        }

        return node;  // возвращаем (возможно новый) корень поддерева
    }

    /**
     * Левый поворот вокруг узла x
     *
     * Было:        Стало:
     *     x           y
     *      \         / \
     *       y   →   x   z
     *      / \       \
     *     T2  z       T2
     */
    private Node<T> rotateLeft(Node<T> x) {
        // Запоминаем правого ребёнка (он станет новым корнем)
        Node<T> y = x.right;

        // Запоминаем левого ребёнка y (он перейдёт к x)
        Node<T> T2 = y.left;

        // Выполняем поворот:
        y.left = x;      // y теперь указывает на x как на левого ребёнка
        x.right = T2;    // x теперь указывает на T2 как на правого ребёнка

        // y становится новым корнем поддерева
        return y;
    }

    /**
     * Правый поворот
     */
    private Node<T> rotateRight(Node<T> y) {
        Node<T> x = y.left;
        Node<T> T2 = x.right;

        x.right = y;
        y.left = T2;

        return x;
    }

    /**
     * Получить высоту дерева
     */
    public int getHeight() {
        return getHeightRec(root);
    }

    private int getHeightRec(Node<T> node) {
        if (node == null) return 0;
        return 1 + Math.max(getHeightRec(node.left), getHeightRec(node.right));
    }

    /**
     * Получить максимальную глубину
     */
    public int getMaxDepth() {
        return getHeight();
    }

    /**
     * Получить распределение узлов по глубинам
     * @return словарь: глубина → количество узлов на этой глубине
     */
    public Map<Integer, Integer> getDepthDistribution() {
        Map<Integer, Integer> dist = new HashMap<>();  // результат: глубина -> количество
        collectDepths(root, 1, dist);  // начинаем сбор с корня (глубина 1)
        return dist;
    }

    /**
     * Рекурсивный сбор информации о глубинах узлов
     * @param node текущий узел
     * @param depth текущая глубина (корень = 1)
     * @param dist словарь для накопления результатов
     */
    private void collectDepths(Node<T> node, int depth, Map<Integer, Integer> dist) {
        if (node == null) return;  // пустой узел - ничего не делаем

        // Увеличиваем счётчик для текущей глубины на 1
        // getOrDefault: если глубины ещё нет в словаре, начинаем с 0
        dist.put(depth, dist.getOrDefault(depth, 0) + 1);

        // Рекурсивно обходим детей, увеличивая глубину на 1
        collectDepths(node.left, depth + 1, dist);   // левый ребёнок
        collectDepths(node.right, depth + 1, dist);  // правый ребёнок
    }

    public int size() {
        return size;
    }

    public void clear() {
        root = null;
        size = 0;
    }
}