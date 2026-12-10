import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class MovieTracker {
    private static final String DB_URL = System.getenv().getOrDefault(
        "MOVIE_TRACKER_DB_URL", "jdbc:postgresql://localhost:5432/movie_tracker_dev?connectTimeout=5");
    private static final String DB_USER = System.getenv().getOrDefault(
        "MOVIE_TRACKER_DB_USER", System.getProperty("user.name"));
    private static final String DB_PASSWORD = System.getenv().getOrDefault(
        "MOVIE_TRACKER_DB_PASSWORD", "");

    private static final int DEMO_USER_ID = 1;

    private final JFrame frame = new JFrame("Movie Tracker");
    private final JTextField searchField = new JTextField();
    private final JComboBox<String> genreFilter = new JComboBox<>();
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel movies = readOnlyModel("ID", "Title", "Release year");
    private final DefaultTableModel reviews = readOnlyModel("ID", "Movie", "Rating", "Review", "Date");
    private final JLabel reviewStatus = new JLabel("Click Load Reviews to view your reviews.");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MovieTracker().start());
    }

    static Connection openDatabase() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void start() {
        JTable table = new JTable(movies);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);

        JButton search = new JButton("Search");
        search.addActionListener(event -> searchMovies());
        searchField.addActionListener(event -> searchMovies());

        JButton details = new JButton("View Details");

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.add(new JLabel("Movie title"), BorderLayout.WEST);
        searchBar.add(searchField, BorderLayout.CENTER);
        JPanel filters = new JPanel();
        filters.add(genreFilter);
        filters.add(search);
        filters.add(details);


        details.addActionListener(event -> {
            int row = table.getSelectedRow();

            if (row >= 0) {
                int modelRow = table.convertRowIndexToModel(row);
                int movieId = (Integer) movies.getValueAt(modelRow, 0);
                showMovieDetails(movieId);
            } else {
                JOptionPane.showMessageDialog(frame, "No movie selected.");
            }
        });

        searchBar.add(filters, BorderLayout.EAST);

        JPanel moviesPanel = new JPanel(new BorderLayout(0, 8));
        moviesPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        moviesPanel.add(searchBar, BorderLayout.NORTH);
        moviesPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        moviesPanel.add(status, BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Movies", moviesPanel);
        tabs.addTab("Profile", createProfilePanel());
        tabs.addTab("Reviews", createReviewsPanel());

        frame.add(tabs);
        
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 400);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        loadGenres();
        genreFilter.addActionListener(event -> searchMovies());
        searchMovies();
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel details = new JLabel("Click Load Profile to view the demo account.");
        JButton loadProfile = new JButton("Load Profile");
        panel.add(details, BorderLayout.CENTER);
        panel.add(loadProfile, BorderLayout.SOUTH);

        loadProfile.addActionListener(event -> {
            String sql = "SELECT username, email, join_date FROM Users WHERE user_id = ?";

            try (Connection db = openDatabase();
                 PreparedStatement statement = db.prepareStatement(sql)) {
                statement.setInt(1, DEMO_USER_ID);

                try (ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        details.setText(result.getString("username")
                            + " | " + result.getString("email")
                            + " | Joined " + result.getDate("join_date"));
                    } else {
                        details.setText("Demo account was not found.");
                    }
                }
            } catch (SQLException error) {
                details.setText("Could not load profile: " + error.getMessage());
            }
        });

        return panel;
    }

    private JPanel createReviewsPanel() {
        JTable table = new JTable(reviews);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.removeColumn(table.getColumnModel().getColumn(0));
        table.getColumnModel().getColumn(2).setPreferredWidth(280);

        JButton load = new JButton("Load Reviews");
        JButton add = new JButton("Add Review");
        JButton edit = new JButton("Edit Selected");
        JButton delete = new JButton("Delete Selected");

        load.addActionListener(event -> loadReviews());
        add.addActionListener(event -> addReview());
        edit.addActionListener(event -> editReview(table.getSelectedRow()));
        delete.addActionListener(event -> deleteReview(table.getSelectedRow()));

        edit.setEnabled(false);
        delete.setEnabled(false);
        table.getSelectionModel().addListSelectionListener(event -> {
            boolean selected = table.getSelectedRow() >= 0;
            edit.setEnabled(selected);
            delete.setEnabled(selected);
        });

        JPanel buttons = new JPanel();
        buttons.add(load);
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(buttons, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(reviewStatus, BorderLayout.SOUTH);
        return panel;
    }

    private void loadReviews() {
        String sql = "SELECT r.review_id, m.title, r.rating, r.review_text, r.review_date "
            + "FROM Review r JOIN Movie m ON m.movie_id = r.movie_id "
            + "WHERE r.user_id = ? ORDER BY r.review_date DESC, r.review_id DESC";

        reviews.setRowCount(0);

        try (Connection db = openDatabase();
             PreparedStatement statement = db.prepareStatement(sql)) {
            statement.setInt(1, DEMO_USER_ID);

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    reviews.addRow(new Object[] {
                        rows.getInt("review_id"),
                        rows.getString("title"),
                        rows.getInt("rating"),
                        rows.getString("review_text"),
                        rows.getDate("review_date")
                    });
                }
            }

            reviewStatus.setText("Reviews found: " + reviews.getRowCount());
        } catch (SQLException error) {
            reviews.setRowCount(0);
            reviewStatus.setText("Could not load reviews: " + error.getMessage());
        }
    }

    private void addReview() {
        JComboBox<MovieOption> moviePicker = new JComboBox<>();
        String movieSql = "SELECT movie_id, title, release_year FROM Movie ORDER BY title, movie_id";

        try (Connection db = openDatabase();
             PreparedStatement statement = db.prepareStatement(movieSql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                moviePicker.addItem(new MovieOption(
                    rows.getInt("movie_id"),
                    rows.getString("title") + " (" + rows.getInt("release_year") + ")"
                ));
            }
        } catch (SQLException error) {
            showDatabaseError("Could not load movies", error);
            return;
        }

        if (moviePicker.getItemCount() == 0) {
            JOptionPane.showMessageDialog(frame, "There are no movies to review.");
            return;
        }

        JSpinner rating = ratingPicker(3);
        JTextArea text = reviewTextArea("");
        Object[] fields = {
            "Movie", moviePicker,
            "Rating (1–5)", rating,
            "Review text (optional)", new JScrollPane(text)
        };

        if (JOptionPane.showConfirmDialog(frame, fields, "Add Review",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }

        MovieOption movie = (MovieOption) moviePicker.getSelectedItem();
        String sql = "INSERT INTO Review (user_id, movie_id, rating, review_text) "
            + "SELECT ?, movie_id, ?, ? FROM Movie WHERE movie_id = ? "
            + "ON CONFLICT (user_id, movie_id) DO UPDATE SET movie_id = EXCLUDED.movie_id WHERE FALSE";

        try (Connection db = openDatabase();
             PreparedStatement statement = db.prepareStatement(sql)) {
            statement.setInt(1, DEMO_USER_ID);
            statement.setInt(2, (Integer) rating.getValue());
            statement.setString(3, text.getText().trim());
            statement.setInt(4, movie.id);

            if (statement.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(frame,
                    "A review already exists for this movie, or the movie is no longer available.");
                return;
            }
        } catch (SQLException error) {
            showDatabaseError("Could not add review", error);
            return;
        }

        loadReviews();
        JOptionPane.showMessageDialog(frame, "Review added.");
    }

    private void editReview(int row) {
        if (row < 0) {
            return;
        }

        int reviewId = (Integer) reviews.getValueAt(row, 0);
        String movieTitle = (String) reviews.getValueAt(row, 1);
        JSpinner rating = ratingPicker((Integer) reviews.getValueAt(row, 2));
        JTextArea text = reviewTextArea((String) reviews.getValueAt(row, 3));
        Object[] fields = {
            movieTitle,
            "Rating (1–5)", rating,
            "Review text (optional)", new JScrollPane(text)
        };

        if (JOptionPane.showConfirmDialog(frame, fields, "Edit Review",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }

        String sql = "UPDATE Review SET rating = ?, review_text = ? "
            + "WHERE review_id = ? AND user_id = ?";

        try (Connection db = openDatabase();
             PreparedStatement statement = db.prepareStatement(sql)) {
            statement.setInt(1, (Integer) rating.getValue());
            statement.setString(2, text.getText().trim());
            statement.setInt(3, reviewId);
            statement.setInt(4, DEMO_USER_ID);

            if (statement.executeUpdate() == 0) {
                loadReviews();
                JOptionPane.showMessageDialog(frame, "That review is no longer available.");
                return;
            }
        } catch (SQLException error) {
            showDatabaseError("Could not edit review", error);
            return;
        }

        loadReviews();
        JOptionPane.showMessageDialog(frame, "Review updated.");
    }

    private void deleteReview(int row) {
        if (row < 0) {
            return;
        }

        int reviewId = (Integer) reviews.getValueAt(row, 0);
        String movieTitle = (String) reviews.getValueAt(row, 1);

        if (JOptionPane.showConfirmDialog(frame, "Delete your review for " + movieTitle + "?",
                "Delete Review", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM Review WHERE review_id = ? AND user_id = ?";

        try (Connection db = openDatabase();
             PreparedStatement statement = db.prepareStatement(sql)) {
            statement.setInt(1, reviewId);
            statement.setInt(2, DEMO_USER_ID);

            if (statement.executeUpdate() == 0) {
                loadReviews();
                JOptionPane.showMessageDialog(frame, "That review is no longer available.");
                return;
            }
        } catch (SQLException error) {
            showDatabaseError("Could not delete review", error);
            return;
        }

        loadReviews();
        JOptionPane.showMessageDialog(frame, "Review deleted.");
    }

    private static JSpinner ratingPicker(int value) {
        JSpinner rating = new JSpinner(new SpinnerNumberModel(value, 1, 5, 1));
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) rating.getEditor();
        editor.getTextField().setEditable(false);
        return rating;
    }

    private static JTextArea reviewTextArea(String value) {
        JTextArea text = new JTextArea(value, 5, 30);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        return text;
    }

    private void showDatabaseError(String action, SQLException error) {
        JOptionPane.showMessageDialog(frame, action + ": " + error.getMessage(),
            "Database error", JOptionPane.ERROR_MESSAGE);
    }

    private void loadGenres() {
        genreFilter.addItem("All genres");

        String sql = "SELECT genre_name FROM Genre ORDER BY genre_name";

        try (Connection db = openDatabase();
            PreparedStatement statement = db.prepareStatement(sql);
            ResultSet results = statement.executeQuery()) {

            while (results.next()) {
                genreFilter.addItem(results.getString("genre_name"));
            }

        } catch (SQLException error) {
            showDatabaseError("Could not load genres", error);
        }
    }

    private void showMovieDetails(int movieId) {
        // For report as well
        String sql = "SELECT m.title, m.release_year, m.length_minutes, m.synopsis, "
            + "STRING_AGG(DISTINCT g.genre_name, ', ') AS genres, "
            + "STRING_AGG(DISTINCT a.actor_name, ', ') AS actors, "
            + "STRING_AGG(DISTINCT d.director_name, ', ') AS directors "
            + "FROM Movie m "
            + "JOIN Movie_Genre mg ON m.movie_id = mg.movie_id "
            + "JOIN Genre g ON mg.genre_id = g.genre_id "
            + "JOIN Movie_Actor ma ON m.movie_id = ma.movie_id "
            + "JOIN Actor a ON ma.actor_id = a.actor_id "
            + "JOIN Movie_Director md ON m.movie_id = md.movie_id "
            + "JOIN Director d ON md.director_id = d.director_id "
            + "WHERE m.movie_id = ? "
            + "GROUP BY m.movie_id";

        try (Connection db = openDatabase();
            PreparedStatement statement = db.prepareStatement(sql)) {

            statement.setInt(1, movieId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    String info = result.getString("title")
                        + " (" + result.getInt("release_year") + ")\n\n"
                        + "Runtime: " + result.getInt("length_minutes") + " minutes\n"
                        + "Genre: " + result.getString("genres") + "\n"
                        + "Directors: " + result.getString("directors") + "\n"
                        + "Cast: " + result.getString("actors") + "\n\n"
                        + "Synopsis: " + result.getString("synopsis");

                    JTextArea text = new JTextArea(info, 10, 40);
                    text.setEditable(false);
                    text.setLineWrap(true);
                    text.setWrapStyleWord(true);

                    JOptionPane.showMessageDialog(frame,
                        new JScrollPane(text), "Details",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (SQLException error) {
            showDatabaseError("Could not load movie details", error);
        }
    }

    private void searchMovies() {
        // For report queries: multiple joins
        String sql = "SELECT DISTINCT m.movie_id, m.title, m.release_year "
    + "FROM Movie m "
    + "LEFT JOIN Movie_Genre mg ON m.movie_id = mg.movie_id "
    + "LEFT JOIN Genre g ON mg.genre_id = g.genre_id "
    + "WHERE strpos(lower(m.title), lower(?)) > 0 "
    + "AND (? = 'All genres' OR g.genre_name = ?) "
    + "ORDER BY m.title, m.movie_id";
        movies.setRowCount(0);

        try (Connection db = openDatabase();
             PreparedStatement statement = db.prepareStatement(sql)) {
            statement.setString(1, searchField.getText().trim());
            String selectedGenre = (String) genreFilter.getSelectedItem();
            statement.setString(2, selectedGenre);
            statement.setString(3, selectedGenre);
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
            showDatabaseError("Could not search movies", error);
        }
    }

    private static class MovieOption {
        private final int id;
        private final String label;

        private MovieOption(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}