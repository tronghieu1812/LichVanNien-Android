package com.lichvannien.events;

public class NoteModel {
    private long id;
    private String noteDate;
    private String content;
    private String updatedAt;

    public NoteModel() {}

    public NoteModel(String noteDate, String content, String updatedAt) {
        this.noteDate = noteDate;
        this.content = content;
        this.updatedAt = updatedAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNoteDate() { return noteDate; }
    public void setNoteDate(String noteDate) { this.noteDate = noteDate; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
