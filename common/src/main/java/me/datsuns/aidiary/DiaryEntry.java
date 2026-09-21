package me.datsuns.aidiary;

public class DiaryEntry {
    private long day;
    private long timestamp;
    private String text;

    public DiaryEntry() {
    }

    public DiaryEntry(long day, long timestamp, String text) {
        this.day = day;
        this.timestamp = timestamp;
        this.text = text;
    }

    public long getDay() {
        return day;
    }

    public void setDay(long day) {
        this.day = day;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
