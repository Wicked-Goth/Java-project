import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.SwingUtilities;

public class LibraryApp {
    public static void main(String[] args) {
        Library library = new Library();
        Path filePath = Paths.get("books.txt");

        try {
            library.loadFromFile(filePath);
        } catch (IOException exception) {
            System.out.println("Could not load books at startup: " + exception.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            LibraryFrame frame = new LibraryFrame(library, filePath);
            frame.setVisible(true);
        });
    }
}
