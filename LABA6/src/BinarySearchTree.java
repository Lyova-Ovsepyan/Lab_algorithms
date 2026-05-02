/**
 * Бинарное дерево поиска (BST)
 * @param <T> тип данных (должен быть сравнимым)
 */
public class BinarySearchTree<T extends Comparable<T>> {

    private static class Node<E> {
        E data;
        Node<E> left, right;
        int height;

        Node(E data) {
            this.data = data;
            this.height = 1;
        }
    }

    private Node<T> root;
    private int size;

    /**
     * Вставка элемента в дерево (итеративно, без рекурсии)
     * @param data вставляемые данные
     */
    public void insert(T data) {
        // Случай 1: дерево пустое - новый узел становится корнем
        if (root == null) {
            root = new Node<>(data);
            size++;
            return;
        }

        // Случай 2: дерево не пустое - ищем место для вставки
        Node<T> current = root;  // начинаем с корня

        while (true) {
            // Сравниваем вставляемый элемент с текущим узлом
            if (data.compareTo(current.data) < 0) {
                // Новый элемент МЕНЬШЕ - идём в ЛЕВОЕ поддерево

                if (current.left == null) {
                    // Нашли свободное место - вставляем как левого ребёнка
                    current.left = new Node<>(data);
                    size++;
                    return;  // завершаем вставку
                }
                current = current.left;  // спускаемся дальше налево

            } else if (data.compareTo(current.data) > 0) {
                // Новый элемент БОЛЬШЕ - идём в ПРАВОЕ поддерево

                if (current.right == null) {
                    // Нашли свободное место - вставляем как правого ребёнка
                    current.right = new Node<>(data);
                    size++;
                    return;  // завершаем вставку
                }
                current = current.right;  // спускаемся дальше направо

            } else {
                // Элемент РАВЕН текущему - дубликат не вставляем
                return;  // просто выходим, ничего не меняя
            }
        }
    }

    /**
     * Поиск элемента в дереве (итеративно)
     */
    public boolean search(T data) {
        Node<T> current = root;
        while (current != null) {
            int cmp = data.compareTo(current.data);
            if (cmp == 0) return true;
            current = cmp < 0 ? current.left : current.right;
        }
        return false;
    }

    /**
     * Удаление элемента из дерева (итеративно)
     */
    public void delete(T data) {
        if (root == null) return;

        Node<T> current = root;
        Node<T> parent = null;

        // Находим узел для удаления
        while (current != null) {
            int cmp = data.compareTo(current.data);
            if (cmp == 0) break;
            parent = current;
            current = cmp < 0 ? current.left : current.right;
        }

        if (current == null) return; // Не найдено
        size--;

        // Случай 1: Нет потомков
        if (current.left == null && current.right == null) {
            if (current == root) {
                root = null;
            } else if (parent.left == current) {
                parent.left = null;
            } else {
                parent.right = null;
            }
        }
        // Случай 2: Один потомок (справа)
        else if (current.left == null) {
            if (current == root) {
                root = current.right;
            } else if (parent.left == current) {
                parent.left = current.right;
            } else {
                parent.right = current.right;
            }
        }
        // Случай 2: Один потомок (слева)
        else if (current.right == null) {
            if (current == root) {
                root = current.left;
            } else if (parent.left == current) {
                parent.left = current.left;
            } else {
                parent.right = current.left;
            }
        }
        // Случай 3: Два потомка
        else {
            // Находим минимальный в правом поддереве
            Node<T> minParent = current;
            Node<T> min = current.right;
            while (min.left != null) {
                minParent = min;
                min = min.left;
            }

            // Копируем данные
            current.data = min.data;

            // Удаляем найденный минимум
            if (minParent == current) {
                minParent.right = min.right;
            } else {
                minParent.left = min.right;
            }
        }
    }

    public int size() {
        return size;
    }

    public void clear() {
        root = null;
        size = 0;
    }
}