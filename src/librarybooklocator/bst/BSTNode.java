package librarybooklocator.bst;

import librarybooklocator.model.Book;

class BSTNode {

    Book book;
    String key;
    BSTNode left;
    BSTNode right;

    BSTNode(Book book) {
        this.book = book;
        this.key = BookTree.makeKey(book.getTitle());
    }
}
