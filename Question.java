package src;

import java.util.List;

public class Question {
    private final int id;
    private final String text;
    private final List<String> options;
    private final int correctOptionIndex;

    public Question(int id, String text, List<String> options, int correctOptionIndex) {
        this.id = id;
        this.text = text;
        this.options = options;
        this.correctOptionIndex = correctOptionIndex;
    }

    public int getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }

    /**
     * Serializes this question to JSON *without* the correct answer index.
     * This ensures the client cannot inspect the correct answer in the devtools.
     */
    public String toJsonString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(id).append(",");
        sb.append("\"text\":\"").append(escapeJson(text)).append("\",");
        sb.append("\"options\":[");
        for (int i = 0; i < options.size(); i++) {
            sb.append("\"").append(escapeJson(options.get(i))).append("\"");
            if (i < options.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        sb.append("}");
        return sb.toString();
    }

    private String escapeJson(String val) {
        if (val == null) {
            return "";
        }
        return val.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\b", "\\b")
                  .replace("\f", "\\f")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}
