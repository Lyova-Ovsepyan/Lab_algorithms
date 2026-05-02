import java.util.*;

/**
 * AVL дерево (самобалансирующееся бинарное дерево поиска)
 * @param <T> тип данных (должен быть сравнимым)
 */
public class AVLTree<T extends Comparable<T>> {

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
     * Вставка элемента с балансировкой (АВЛ-дерево)
     */
    public void insert(T data) {
        root = insertRec(root, data);
        size++;
    }

    /**
     * Рекурсивная вставка с балансировкой
     */
    private Node<T> insertRec(Node<T> node, T data) {
        if (node == null) {
            return new Node<>(data);
        }

        if (data.compareTo(node.data) < 0) {
            node.left = insertRec(node.left, data);
        } else if (data.compareTo(node.data) > 0) {
            node.right = insertRec(node.right, data);
        } else {
            return node;
        }

        node.height = 1 + Math.max(height(node.left), height(node.right));

        int balance = getBalance(node);

        if (balance > 1 && data.compareTo(node.left.data) < 0) {
            return rotateRight(node);
        }

        if (balance < -1 && data.compareTo(node.right.data) > 0) {
            return rotateLeft(node);
        }

        if (balance > 1 && data.compareTo(node.left.data) > 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        if (balance < -1 && data.compareTo(node.right.data) < 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    /**
     * Поиск элемента
     */
    public boolean search(T data) {
        return searchRec(root, data);
    }

    private boolean searchRec(Node<T> node, T data) {
        if (node == null) {
            return false;
        }

        if (data.compareTo(node.data) == 0) {
            return true;
        }

        return data.compareTo(node.data) < 0
                ? searchRec(node.left, data)
                : searchRec(node.right, data);
    }

    /**
     * Удаление элемента с балансировкой
     */
    public void delete(T data) {
        root = deleteRec(root, data);
        size--;
    }

    private Node<T> deleteRec(Node<T> node, T data) {
        if (node == null) {
            size++;
            return null;
        }

        if (data.compareTo(node.data) < 0) {
            node.left = deleteRec(node.left, data);
        } else if (data.compareTo(node.data) > 0) {
            node.right = deleteRec(node.right, data);
        } else {
            if (node.left == null || node.right == null) {
                Node<T> temp = (node.left != null) ? node.left : node.right;
                if (temp == null) {
                    node = null;
                } else {
                    node.data = temp.data;
                    node.left = temp.left;
                    node.right = temp.right;
                }
            } else {
                Node<T> temp = minValueNode(node.right);
                node.data = temp.data;
                node.right = deleteRec(node.right, temp.data);
            }
        }

        if (node == null) {
            return null;
        }

        node.height = 1 + Math.max(height(node.left), height(node.right));

        int balance = getBalance(node);

        if (balance > 1 && getBalance(node.left) >= 0) {
            return rotateRight(node);
        }

        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        if (balance < -1 && getBalance(node.right) <= 0) {
            return rotateLeft(node);
        }

        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    private Node<T> minValueNode(Node<T> node) {
        Node<T> current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    private int height(Node<T> node) {
        return node == null ? 0 : node.height;
    }

    private int getBalance(Node<T> node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private Node<T> rotateRight(Node<T> y) {
        Node<T> x = y.left;
        Node<T> T2 = x.right;

        x.right = y;
        y.left = T2;

        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;

        return x;
    }

    private Node<T> rotateLeft(Node<T> x) {
        Node<T> y = x.right;
        Node<T> T2 = y.left;

        y.left = x;
        x.right = T2;

        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;

        return y;
    }


    /**
     * Получить максимальную глубину дерева
     */
    public int getMaxDepth() {
        return getHeight(root);
    }

    /**
     * Рекурсивное получение высоты
     */
    private int getHeight(Node<T> node) {
        if (node == null) return 0;
        return 1 + Math.max(getHeight(node.left), getHeight(node.right));
    }

    /**
     * Получить распределение глубин всех узлов
     */
    public Map<Integer, Integer> getDepthDistribution() {
        Map<Integer, Integer> distribution = new HashMap<>();
        collectDepths(root, 1, distribution);
        return distribution;
    }

    /**
     * Рекурсивно собрать распределение глубин
     */
    private void collectDepths(Node<T> node, int depth, Map<Integer, Integer> distribution) {
        if (node == null) return;

        distribution.put(depth, distribution.getOrDefault(depth, 0) + 1);

        collectDepths(node.left, depth + 1, distribution);
        collectDepths(node.right, depth + 1, distribution);
    }


    public int size() {
        return size;
    }

    public void clear() {
        root = null;
        size = 0;
    }
}