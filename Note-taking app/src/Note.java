import java.util.Date;

public class Note {
    private String title;
    private String content;
    private Date creationDate;

    public Note(String title, String content) {
        this.title = title;
        this.content = content;
        this.creationDate = new Date();
    }

    // Getters
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public Date getCreationDate() { return creationDate; }

    // Setters
    public void setTitle(String title) { this.title = title; }
    public void setContent(String content) { this.content = content; }

    @Override
    public String toString() {
        return "--- Note: " + title + " ---\n" +
               "Created: " + creationDate + "\n" +
               "Content:\n" + content + "\n" +
               "---------------------------------";
    }
}

