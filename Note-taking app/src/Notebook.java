import java.util.ArrayList;
import java.util.List;

public class Notebook {
    private List<Note> notes;

    public Notebook() {
        this.notes = new ArrayList<>();
    }

    public void addNote(Note note) {
        notes.add(note);
        System.out.println("Note added: " + note.getTitle());
    }

    public Note getNoteByTitle(String title) {
        return notes.stream()
                    .filter(note -> note.getTitle().equalsIgnoreCase(title))
                    .findFirst()
                    .orElse(null);
    }

    public boolean deleteNoteByTitle(String title) {
        return notes.removeIf(note -> note.getTitle().equalsIgnoreCase(title));
    }

    public List<Note> getAllNotes() {
        return notes;
    }
}

