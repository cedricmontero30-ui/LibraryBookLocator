package librarybooklocator.bst;

import java.util.ArrayList;
import java.util.List;

import librarybooklocator.model.Book;

public class BookTree {

    private BSTNode root;
    private int size;

    public static String makeKey(String title) {
        return title == null ? "" : title.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    public SearchResult search(String title) {
        String target = makeKey(title);
        List<SearchResult.Step> steps = new ArrayList<>();
        BSTNode current = root;
        while (current != null) {
            int compare = target.compareTo(current.key);
            if (compare == 0) {
                steps.add(new SearchResult.Step(current.book, "found"));
                return new SearchResult(current.book, steps);
            } else if (compare < 0) {
                steps.add(new SearchResult.Step(current.book, "left"));
                current = current.left;
            } else {
                steps.add(new SearchResult.Step(current.book, "right"));
                current = current.right;
            }
        }
        return new SearchResult(null, steps);
    }

    public Book find(String title) {
        return search(title).getBook();
    }

    public void insert(Book book) {
        root = insert(root, new BSTNode(book));
        size++;
    }

    private BSTNode insert(BSTNode node, BSTNode newNode) {
        if (node == null) {
            return newNode;
        }
        if (newNode.key.compareTo(node.key) < 0) {
            node.left = insert(node.left, newNode);
        } else {
            node.right = insert(node.right, newNode);
        }
        return node;
    }

    public boolean delete(String title) {
        int before = size;
        root = delete(root, makeKey(title));
        return size < before;
    }

    private BSTNode delete(BSTNode node, String key) {
        if (node == null) {
            return null;
        }
        int compare = key.compareTo(node.key);
        if (compare < 0) {
            node.left = delete(node.left, key);
        } else if (compare > 0) {
            node.right = delete(node.right, key);
        } else {
            if (node.left == null) {
                size--;
                return node.right;
            }
            if (node.right == null) {
                size--;
                return node.left;
            }
            BSTNode successor = node.right;
            while (successor.left != null) {
                successor = successor.left;
            }
            node.book = successor.book;
            node.key = successor.key;
            node.right = delete(node.right, successor.key);
        }
        return node;
    }

    public List<Book> inOrder() {
        List<Book> books = new ArrayList<>();
        inOrder(root, books);
        return books;
    }

    private void inOrder(BSTNode node, List<Book> books) {
        if (node != null) {
            inOrder(node.left, books);
            books.add(node.book);
            inOrder(node.right, books);
        }
    }

    public List<Book> preOrder() {
        List<Book> books = new ArrayList<>();
        preOrder(root, books);
        return books;
    }

    private void preOrder(BSTNode node, List<Book> books) {
        if (node != null) {
            books.add(node.book);
            preOrder(node.left, books);
            preOrder(node.right, books);
        }
    }

    public List<Book> prefixSearch(String prefix, int limit) {
        List<Book> found = new ArrayList<>();
        String low = makeKey(prefix);
        if (low.isEmpty() || limit <= 0) {
            return found;
        }
        String high = low + Character.MAX_VALUE;
        range(root, low, high, found, limit);
        return found;
    }

    private void range(BSTNode node, String low, String high, List<Book> found, int limit) {
        if (node == null || found.size() >= limit) {
            return;
        }
        if (low.compareTo(node.key) < 0) {
            range(node.left, low, high, found, limit);
        }
        if (low.compareTo(node.key) <= 0 && node.key.compareTo(high) <= 0 && found.size() < limit) {
            found.add(node.book);
        }
        if (node.key.compareTo(high) < 0) {
            range(node.right, low, high, found, limit);
        }
    }

    public int height() {
        return height(root);
    }

    private int height(BSTNode node) {
        return node == null ? 0 : 1 + Math.max(height(node.left), height(node.right));
    }

    public int bestHeight() {
        int levels = 0;
        while ((1 << levels) - 1 < size) {
            levels++;
        }
        return levels;
    }

    public void rebalance() {
        List<Book> books = inOrder();
        root = build(books, 0, books.size() - 1);
    }

    private BSTNode build(List<Book> books, int first, int last) {
        if (first > last) {
            return null;
        }
        int middle = (first + last) / 2;
        BSTNode node = new BSTNode(books.get(middle));
        node.left = build(books, first, middle - 1);
        node.right = build(books, middle + 1, last);
        return node;
    }

    public String placement(Book book) {
        List<SearchResult.Step> steps = search(book.getTitle()).getSteps();
        if (steps.size() <= 1) {
            return "the root of the tree";
        }
        SearchResult.Step parent = steps.get(steps.size() - 2);
        return parent.getMove() + " child of \u201c" + parent.getBook().getTitle() + "\u201d";
    }

    public static class Placed {
        public final Book book;
        public final int depth;
        public final int order;
        public final Book parent;

        Placed(Book book, int depth, int order, Book parent) {
            this.book = book;
            this.depth = depth;
            this.order = order;
            this.parent = parent;
        }
    }

    public List<Placed> layout() {
        List<Placed> placed = new ArrayList<>();
        layout(root, 0, null, placed);
        return placed;
    }

    private void layout(BSTNode node, int depth, Book parent, List<Placed> placed) {
        if (node != null) {
            layout(node.left, depth + 1, node.book, placed);
            placed.add(new Placed(node.book, depth, placed.size(), parent));
            layout(node.right, depth + 1, node.book, placed);
        }
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}
