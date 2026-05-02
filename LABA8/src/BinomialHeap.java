import java.util.ArrayList;
import java.util.List;

/**
 * Биномиальная мин-куча
 */
public class BinomialHeap<T extends Comparable<T>> {
    private List<BinomialTree<T>> trees;

    public BinomialHeap() {
        trees = new ArrayList<>();
    }

    /**
     * Вставка элемента
     * Сложность: O(log n) в среднем, O(1) амортизированная
     */
    public void insert(T value) {
        BinomialHeap<T> newHeap = new BinomialHeap<>();
        newHeap.trees.add(new BinomialTree<>(value));
        merge(newHeap);
    }

    /**
     * Получение минимума
     * Сложность: O(log n)
     */
    public T findMin() {
        if (trees.isEmpty()) {
            return null;
        }

        T min = trees.get(0).root.data;
        for (BinomialTree<T> tree : trees) {
            if (tree.root.data.compareTo(min) < 0) {
                min = tree.root.data;
            }
        }
        return min;
    }

    /**
     * Удаление минимума
     * Сложность: O(log n)
     */
    public T deleteMin() {
        if (trees.isEmpty()) {
            return null;
        }

        // Находим дерево с минимальным корнем
        int minIndex = 0;
        for (int i = 1; i < trees.size(); i++) {
            if (trees.get(i).root.data.compareTo(trees.get(minIndex).root.data) < 0) {
                minIndex = i;
            }
        }

        BinomialTree<T> minTree = trees.get(minIndex);
        T minValue = minTree.root.data;

        // Удаляем дерево из списка
        trees.remove(minIndex);

        // Создаем кучу из потомков удаленного дерева
        BinomialHeap<T> childHeap = new BinomialHeap<>();
        // Потомки хранятся как BinomialTree<T>, а не Node<T>
        for (int i = minTree.root.children.size() - 1; i >= 0; i--) {
            BinomialTree<T> child = minTree.root.children.get(i);
            child.parent = null;
            childHeap.trees.add(child);
        }

        // Объединяем с оставшейся кучей
        merge(childHeap);

        return minValue;
    }

    /**
     * Слияние двух куч
     */
    public void merge(BinomialHeap<T> other) {
        // Временный список для слияния по степеням
        List<BinomialTree<T>> result = new ArrayList<>();
        int i = 0, j = 0;

        // Слияние как в двоичном сложении
        while (i < trees.size() || j < other.trees.size()) {
            int deg1 = (i < trees.size()) ? trees.get(i).degree : Integer.MAX_VALUE;
            int deg2 = (j < other.trees.size()) ? other.trees.get(j).degree : Integer.MAX_VALUE;

            if (deg1 < deg2) {
                result.add(trees.get(i));
                i++;
            } else if (deg2 < deg1) {
                result.add(other.trees.get(j));
                j++;
            } else {
                // Одинаковые степени - объединяем
                BinomialTree<T> t1 = trees.get(i);
                BinomialTree<T> t2 = other.trees.get(j);

                if (t1.root.data.compareTo(t2.root.data) <= 0) {
                    t1.root.children.add(t2);
                    t2.parent = t1.root;
                    t1.degree++;
                    result.add(t1);
                } else {
                    t2.root.children.add(t1);
                    t1.parent = t2.root;
                    t2.degree++;
                    result.add(t2);
                }
                i++;
                j++;
            }
        }

        // Устраняем конфликты (несколько деревьев одной степени)
        trees = new ArrayList<>();
        for (BinomialTree<T> tree : result) {
            addTree(tree);
        }
    }

    /**
     * Добавление дерева с устранением конфликтов степеней
     */
    private void addTree(BinomialTree<T> tree) {
        while (trees.size() <= tree.degree) {
            trees.add(null);
        }

        while (trees.get(tree.degree) != null) {
            BinomialTree<T> other = trees.get(tree.degree);
            if (tree.root.data.compareTo(other.root.data) <= 0) {
                tree.root.children.add(other);
                other.parent = tree.root;
                tree.degree++;
            } else {
                other.root.children.add(tree);
                tree.parent = other.root;
                tree = other;
            }
            trees.set(tree.degree - 1, null);
            while (trees.size() <= tree.degree) {
                trees.add(null);
            }
        }
        trees.set(tree.degree, tree);
    }

    public int size() {
        int size = 0;
        for (BinomialTree<T> tree : trees) {
            if (tree != null) {
                size += (1 << tree.degree); // 2^degree
            }
        }
        return size;
    }

    public void clear() {
        trees.clear();
    }

    /**
     * Биномиальное дерево
     */
    private static class BinomialTree<T> {
        Node<T> root;
        int degree;
        Node<T> parent;

        BinomialTree(T data) {
            this.root = new Node<>(data);
            this.degree = 0;
            this.parent = null;
        }
    }

    /**
     * Узел биномиального дерева
     */
    private static class Node<T> {
        T data;
        Node<T> parent;
        List<BinomialTree<T>> children;  // ← ИСПРАВЛЕНО: теперь хранит BinomialTree, а не Node

        Node(T data) {
            this.data = data;
            this.parent = null;
            this.children = new ArrayList<>();  // ← List<BinomialTree<T>>
        }
    }
}