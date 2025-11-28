import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos; 
import java.util.List;
import java.util.stream.Collectors;

/**
 * The main JavaFX application class for the Note Taker.
 * This class handles the UI layout, event handling, and calls the Notebook controller.
 */
public class NoteFXApp extends Application {
    
    // 1. Core Model/Controller Reference
    private Notebook notebook = new Notebook();

    // 2. UI Controls (Fields in the Center Pane)
    private TextField noteTitleField = new TextField();
    private TextArea noteContentArea = new TextArea();
    private ListView<String> noteListView = new ListView<>();

    // A reference to the note currently being edited
    private Note currentNote;

    public static void main(String[] args) {
        // Launches the JavaFX application
        Application.launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("OOP JavaFX Note Taker");

        // Set up the Layout: BorderPane allows top, bottom, left, right, and center sections
        BorderPane root = new BorderPane();
        root.setLeft(createNoteListPanel());
        root.setCenter(createNoteEditorPanel());
        root.setBottom(createControlPanel());

        loadNotesList();
        
        // Listener for selection changes in the list view (using clean lambda)
        noteListView.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> { 
                if (newVal != null) {
                    displayNoteDetails(newVal);
                }
            }
        );

        // Set the size and show the window
        Scene scene = new Scene(root, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // --- Panel Creation Methods ---

    /** Creates the left panel: the list of note titles. */
    private VBox createNoteListPanel() {
        VBox listPanel = new VBox(10);
        listPanel.setPadding(new Insets(10));
        listPanel.setPrefWidth(200);

        Label header = new Label("📝 All Notes");
        header.setStyle("-fx-font-weight: bold; -fx-font-size: 1.2em;");
        
        // The ListView is where the note titles will appear
        listPanel.getChildren().addAll(header, noteListView);
        return listPanel;
    }

    /** Creates the center panel: the title field and content area. */
    private VBox createNoteEditorPanel() {
        VBox editorPanel = new VBox(10);
        editorPanel.setPadding(new Insets(10));
        
        noteTitleField.setPromptText("Enter Note Title...");
        noteContentArea.setPromptText("Write your note content here...");
        
        // Allows the TextArea to grow and fill available vertical space
        VBox.setVgrow(noteContentArea, Priority.ALWAYS);

        editorPanel.getChildren().addAll(noteTitleField, noteContentArea);
        return editorPanel;
    }

    /** Creates the bottom panel: the control buttons. */
    private HBox createControlPanel() {
        HBox controlPanel = new HBox(10);
        controlPanel.setPadding(new Insets(10));
        // Align buttons to the right side of the panel
        controlPanel.setAlignment(Pos.CENTER_RIGHT);

        Button newButton = new Button("+ New Note");
        Button saveButton = new Button("💾 Save Note");
        Button deleteButton = new Button("🗑️ Delete Note");

        // Set up event handlers using clean lambda expressions
        newButton.setOnAction(e -> newNote());
        saveButton.setOnAction(e -> saveNote());
        deleteButton.setOnAction(e -> deleteNote());
        
        controlPanel.getChildren().addAll(newButton, saveButton, deleteButton);
        return controlPanel;
    }
    
    // --- Data Handling Methods (Connecting UI to Model) ---

    /** Loads all note titles from the Notebook into the ListView. */
    private void loadNotesList() {
        // Use Java Streams to map Note objects to a list of String titles
        List<String> titles = notebook.getAllNotes().stream()
                                    .map(Note::getTitle) // Method reference to get the title
                                    .collect(Collectors.toList());

        // Update the ListView with the new list of titles
        noteListView.setItems(FXCollections.observableArrayList(titles));
    }

    /** Displays the details of the selected note in the editor fields. */
    private void displayNoteDetails(String title) {
        Note note = notebook.getNoteByTitle(title);
        if (note != null) {
            currentNote = note;
            noteTitleField.setText(note.getTitle());
            noteContentArea.setText(note.getContent());
        }
    }

    /** Clears the editor fields and unselects the current note to start a new entry. */
    private void newNote() {
        noteListView.getSelectionModel().clearSelection();
        noteTitleField.clear();
        noteContentArea.clear();
        currentNote = null;
    }

    /** Saves a new note or updates the currently selected note. */
    private void saveNote() {
        String title = noteTitleField.getText().trim();
        String content = noteContentArea.getText().trim();

        if (title.isEmpty() || content.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error", "Title and content cannot be empty.");
            return;
        }

        if (currentNote == null) {
            // New Note
            Note newNote = new Note(title, content);
            notebook.addNote(newNote);
            currentNote = newNote;
            showAlert(Alert.AlertType.INFORMATION, "Success", "New note saved!");
        } else {
            // Update Existing Note
            currentNote.setTitle(title);
            currentNote.setContent(content);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Note updated!");
        }

        loadNotesList();
        noteListView.getSelectionModel().select(title);
    }

    /** Deletes the currently selected note. */
    private void deleteNote() {
        if (currentNote == null) {
            showAlert(Alert.AlertType.WARNING, "Warning", "No note selected to delete.");
            return;
        }

        String titleToDelete = currentNote.getTitle();
        boolean success = notebook.deleteNoteByTitle(titleToDelete);

        if (success) {
            newNote(); // Clear fields after deletion
            loadNotesList();
            showAlert(Alert.AlertType.INFORMATION, "Deleted", "'" + titleToDelete + "' was deleted.");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not delete note.");
        }
    }

    /** Utility method to display user alerts (instead of using System.out.println for errors). */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

