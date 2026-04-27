import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;

public class LibraryFrame extends JFrame {
    private final Library library;
    private final Path filePath;
    private final DefaultListModel<Book> listModel = new DefaultListModel<>();
    private final JList<Book> bookList = new JList<>(listModel);
    private final JTextArea detailsArea = new JTextArea();

    public LibraryFrame(Library library, Path filePath) {
        this.library = library;
        this.filePath = filePath;

        setTitle("Library Application");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        createUi();
        registerEvents();
        refreshBookList();
    }

    private void createUi() {
        setLayout(new BorderLayout(10, 10));

        bookList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {
                Book book = (Book) value;
                String label = book.getId() + " - " + book.getTitle()
                        + (book.isBorrowed() ? " (Borrowed)" : " (Available)");
                return super.getListCellRendererComponent(
                        list,
                        label,
                        index,
                        isSelected,
                        cellHasFocus
                );
            }
        });
        add(new JScrollPane(bookList), BorderLayout.CENTER);

        detailsArea.setEditable(false);
        detailsArea.setColumns(24);
        detailsArea.setBorder(BorderFactory.createTitledBorder("Book Details"));
        add(new JScrollPane(detailsArea), BorderLayout.EAST);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 5, 5));
        JButton addButton = new JButton("Add Book");
        JButton deleteButton = new JButton("Delete Book");
        JButton borrowButton = new JButton("Borrow / Return");
        JButton loadButton = new JButton("Load from File");
        JButton saveButton = new JButton("Save to File");

        addButton.addActionListener(event -> addBook());
        deleteButton.addActionListener(event -> deleteSelectedBook());
        borrowButton.addActionListener(event -> toggleBorrowStatus());
        loadButton.addActionListener(event -> loadBooks());
        saveButton.addActionListener(event -> saveBooks());

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(borrowButton);
        buttonPanel.add(loadButton);
        buttonPanel.add(saveButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void registerEvents() {
        bookList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                showSelectedBookDetails();
            }
        });

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent event) {
                saveBooks();
                dispose();
            }
        });
    }

    private void refreshBookList() {
        listModel.clear();
        for (Book book : library.getAllBooks()) {
            listModel.addElement(book);
        }
        detailsArea.setText("");
    }

    private void showSelectedBookDetails() {
        Book selectedBook = bookList.getSelectedValue();
        if (selectedBook == null) {
            detailsArea.setText("");
            return;
        }
        detailsArea.setText(selectedBook.getDescription());
    }

    private void addBook() {
        try {
            String idText = JOptionPane.showInputDialog(this, "Book ID:");
            String title = JOptionPane.showInputDialog(this, "Title:");
            String author = JOptionPane.showInputDialog(this, "Author:");
            String priceText = JOptionPane.showInputDialog(this, "Price:");

            if (idText == null || title == null || author == null || priceText == null) {
                return;
            }

            int id = Integer.parseInt(idText.trim());
            int price = Integer.parseInt(priceText.trim());

            if (library.getBookById(id) != null) {
                JOptionPane.showMessageDialog(this, "A book with this ID already exists.");
                return;
            }

            library.addBook(new Book(id, title.trim(), author.trim(), price, false));
            refreshBookList();
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "ID and price must be numbers.");
        }
    }

    private void deleteSelectedBook() {
        Book selectedBook = bookList.getSelectedValue();
        if (selectedBook == null) {
            JOptionPane.showMessageDialog(this, "Select a book first.");
            return;
        }

        library.removeBookById(selectedBook.getId());
        refreshBookList();
    }

    private void toggleBorrowStatus() {
        Book selectedBook = bookList.getSelectedValue();
        if (selectedBook == null) {
            JOptionPane.showMessageDialog(this, "Select a book first.");
            return;
        }

        if (selectedBook.isBorrowed()) {
            selectedBook.returnItem();
        } else {
            selectedBook.borrow();
        }

        refreshBookList();
        bookList.setSelectedValue(selectedBook, true);
    }

    private void loadBooks() {
        try {
            library.loadFromFile(filePath);
            refreshBookList();
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(this, "Failed to load books: " + exception.getMessage());
        }
    }

    private void saveBooks() {
        try {
            library.saveToFile(filePath);
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(this, "Failed to save books: " + exception.getMessage());
        }
    }
}
