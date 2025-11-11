package frame;

import model.Task;
import javax.swing.*;
import java.awt.*;

public class TaskCellRenderer extends DefaultListCellRenderer {
    private static final String HIGH_COLOR = "#B40000";     // Dark Red
    private static final String MEDIUM_COLOR = "#E67800";   // Orange
    private static final String LOW_COLOR = "#006400";      // Dark Green
    private static final String COMPLETED_COLOR = "#808080";  // Gray
    private static final String TEXT_COLOR = "#000000";      // Default Black

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                  boolean isSelected, boolean cellHasFocus) {

        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

        if (value instanceof Task) {
            Task task = (Task) value;

            String status = task.isComplete() ? "[Done]" : "[Pending]";
            String category = (task.getCategory() != null) ?
                    "[" + escapeHtml(task.getCategory().getName()) + "]" :
                    "[No Category]";
            String description = escapeHtml(task.getDescription());

            String priority = "[" + task.getPriority().toString() + "]";

            StringBuilder html = new StringBuilder("<html>");

            if (task.isComplete()) {
                html.append("<strike><font color='").append(COMPLETED_COLOR).append("'>");
                html.append(status).append(" ").append(category).append(" ");
                html.append(description).append(" ").append(priority);
                html.append("</font></strike>");

            } else {
                String priorityColor = LOW_COLOR;
                priorityColor = switch (task.getPriority()) {
                    case HIGH -> HIGH_COLOR;
                    case MEDIUM -> MEDIUM_COLOR;
                    default -> priorityColor;
                };

                if (!isSelected) {
                    html.append("<font color='").append(TEXT_COLOR).append("'>");
                }

                html.append(status).append(" ").append(category).append(" ");
                html.append(description).append(" ");

                if (!isSelected) {
                    html.append("</font>");
                }

                html.append("<font color='").append(priorityColor).append("'><b>");
                html.append(priority);
                html.append("</b></font>");
            }

            html.append("</html>");
            setText(html.toString());
        }

        return this;
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}