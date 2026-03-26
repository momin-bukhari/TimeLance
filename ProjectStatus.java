import java.io.*;
import java.util.*;

public class ProjectStatus {
    private static final String STATUS_FILE = "project_status.txt";
    private static final String DELIMITER = "|";

    public enum Status {
        PENDING,
        ASSIGNED,
        COMPLETED;

        public static Status fromString(String status) {
            try {
                return Status.valueOf(status);
            } catch (IllegalArgumentException e) {
                return Status.PENDING;
            }
        }
    }

    private String projectId;
    private Status status;

    public ProjectStatus(String projectId, Status status) {
        this.projectId = projectId;
        this.status = status;
    }

    public String getProjectId() {
        return projectId;
    }

    public Status getStatus() {
        return status;
    }

    public void saveStatus() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(STATUS_FILE, true))) {
            writer.write(projectId + DELIMITER + status.toString());
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<ProjectStatus> loadAllStatuses() {
        List<ProjectStatus> statuses = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(STATUS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] statusInfo = line.split("\\" + DELIMITER);
                String projectId = statusInfo[0];
                Status status = Status.fromString(statusInfo[1]);
                statuses.add(new ProjectStatus(projectId, status));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return statuses;
    }

    public static void updateStatus(String projectId, Status newStatus) {
        List<ProjectStatus> statuses = loadAllStatuses();
        boolean updated = false;

        for (ProjectStatus projectStatus : statuses) {
            if (projectStatus.getProjectId().equals(projectId)) {
                projectStatus.status = newStatus;
                updated = true;
                break;
            }
        }

        if (!updated) {
            ProjectStatus newProjectStatus = new ProjectStatus(projectId, newStatus);
            statuses.add(newProjectStatus);
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(STATUS_FILE))) {
            for (ProjectStatus projectStatus : statuses) {
                writer.write(projectStatus.getProjectId() + DELIMITER + projectStatus.getStatus().toString());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Status getStatusOfProject(String projectId) {
        List<ProjectStatus> statuses = loadAllStatuses();
        for (ProjectStatus projectStatus : statuses) {
            if (projectStatus.getProjectId().equals(projectId)) {
                return projectStatus.getStatus();
            }
        }
        return Status.PENDING;
    }
}
