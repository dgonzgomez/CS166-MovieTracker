import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class MovieTracker {
    private static final String DB_URL = System.getenv().getOrDefault(
        "MOVIE_TRACKER_DB_URL", "jdbc:postgresql://localhost:5432/movie_tracker_dev?connectTimeout=5");
    private static final String DB_USER = System.getenv().getOrDefault(
        "MOVIE_TRACKER_DB_USER", System.getProperty("user.name"));
    private static final String DB_PASSWORD = System.getenv().getOrDefault(
        "MOVIE_TRACKER_DB_PASSWORD", "");

    private final JFrame frame = new JFrame("Movie Tracker");
    private final JTextField searchField = new JTextField();
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel movies = new DefaultTableModel(
        new String[] {"ID", "Title", "Release year"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MovieTracker().start());
    }

    static Connection openDatabase() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private void start() {
        JTable table = new JTable(movies);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);

        JButton search = new JButton("Search");
        search.addActionListener(event -> searchMovies());
        searchField.addActionListener(event -> searchMovies());

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.add(new JLabel("Movie title"), BorderLayout.WEST);
        searchBar.add(searchField, BorderLayout.CENTER);
        searchBar.add(search, BorderLayout.EAST);

        JPanel moviesPanel = new JPanel(new BorderLayout(0, 8));
        moviesPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        moviesPanel.add(searchBar, BorderLayout.NORTH);
        moviesPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        moviesPanel.add(status, BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Movies", moviesPanel);
        frame.add(tabs);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 400);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        searchMovies();
    }

    private void searchMovies() {
        String sql = "SELECT movie_id, title, release_year FROM Movie "
            + "WHERE strpos(lower(title), lower(?)) > 0 ORDER BY title, movie_id";
        movies.setRowCount(0);

        try (Connection db = openDatabase();
             PreparedStatement statement = db.prepareStatement(sql)) {
            statement.setString(1, searchField.getText().trim());
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    movies.addRow(new Object[] {
                        results.getInt("movie_id"),
                        results.getString("title"),
                        results.getInt("release_year")
                    });
                }
            }
            int count = movies.getRowCount();
            status.setText(count == 1 ? "1 movie found" : count + " movies found");
        } catch (SQLException error) {
            movies.setRowCount(0);
            status.setText("Movie search failed");
            JOptionPane.showMessageDialog(frame,
                error.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
