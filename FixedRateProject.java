import java.io.*;
import java.util.*;

public class FixedRateProject extends Project {
    private double projectRate;
    private static final String PROJECT_FILE = "fixed_projects.txt";
    private static final String TIME_FILE = "time_history.txt";
    private boolean isLoading;

    public FixedRateProject(String projectName, String description, double projectRate, String projectId,
            String clientId) {
        super(projectName, description, projectId, clientId);
        this.projectRate = projectRate;
    }

    @Override
    public void calculateProjectEarning() {
        if (this.status == ProjectStatus.Status.COMPLETED) {
            this.totalEarnings = this.projectRate;
        }
    }

    @Override
    public String getProjectType() {
        return "Fixed";
    }

    @Override
    public String getDescription() {
        return this.description;
    }

    @Override
    public double getProjectRate() {
        return this.projectRate;
    }

    @Override
    public void saveProjectData() {
        if (isLoading)
            return;

        List<String> lines = new ArrayList<>();
        boolean projectExists = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(PROJECT_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Project ID: " + projectId)) {
                    lines.add("Project ID: " + projectId);
                    lines.add("Project Name: " + projectName);
                    lines.add("Description: " + description);
                    lines.add("Project Rate: " + projectRate);
                    lines.add("Total Earnings: " + totalEarnings);
                    lines.add("First Start Time: " + timer.getFirstStartTime());
                    lines.add("Last End Time: " + timer.getEndTime());
                    lines.add("Total Time Spent: " + timer.getTotalTimeSpent() + " hours");
                    lines.add("Status: " + status);
                    lines.add("Assigned Freelancer: " + freelancerId);
                    lines.add("---------------------------------");
                    for (int i = 0; i < 9; i++) {
                        if (reader.readLine() == null)
                            break;
                    }
                    projectExists = true;
                } else {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
        }

        if (!projectExists) {
            lines.add("Project ID: " + projectId);
            lines.add("Project Name: " + projectName);
            lines.add("Description: " + description);
            lines.add("Project Rate: " + projectRate);
            lines.add("Total Earnings: " + totalEarnings);
            lines.add("First Start Time: " + timer.getFirstStartTime());
            lines.add("Last End Time: " + timer.getEndTime());
            lines.add("Total Time Spent: " + timer.getTotalTimeSpent() + " hours");
            lines.add("Status: " + status);
            lines.add("Assigned Freelancer: " + freelancerId);
            lines.add("---------------------------------");
        }

        try (PrintWriter writer = new PrintWriter(PROJECT_FILE)) {
            for (String line : lines) {
                writer.println(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void recordTimeSession() {
        if (isLoading)
            return;

        double sessionDuration = timer.getLastSessionDuration();

        try (FileWriter writer = new FileWriter(TIME_FILE, true)) {
            writer.write("Project ID: " + projectId + "\n");
            writer.write("Project Name: " + projectName + "\n");
            writer.write("Session Start: " + timer.getStartTime() + "\n");
            writer.write("Session End: " + timer.getEndTime() + "\n");
            writer.write("Session Duration: " + sessionDuration + " hours\n");
            writer.write("Total Time So Far: " + timer.getTotalTimeSpent() + " hours\n");
            writer.write("Status: " + status + "\n");
            writer.write("---------------------------------\n");
        } catch (IOException e) {
            e.printStackTrace();
        }

        saveProjectData();
    }

    public static List<FixedRateProject> loadAll() {
        List<FixedRateProject> projects = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(PROJECT_FILE))) {
            String line;
            String id = null, name = null, freelancer = null, description = null;
            double rate = 0, earnings = 0;
            String firstStart = null, lastEnd = null;
            double totalTime = 0;
            String status = null;

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Project ID: ")) {
                    id = line.substring(12);
                } else if (line.startsWith("Project Name: ")) {
                    name = line.substring(14);
                } else if (line.startsWith("Description: ")) {
                    description = line.substring(13);
                } else if (line.startsWith("Project Rate: ")) {
                    rate = Double.parseDouble(line.substring(14));
                } else if (line.startsWith("Total Earnings: ")) {
                    earnings = Double.parseDouble(line.substring(16));
                } else if (line.startsWith("First Start Time: ")) {
                    firstStart = line.substring(18);
                } else if (line.startsWith("Last End Time: ")) {
                    lastEnd = line.substring(15);
                } else if (line.startsWith("Total Time Spent: ")) {
                    totalTime = Double.parseDouble(line.substring(18).replace(" hours", ""));
                } else if (line.startsWith("Status: ")) {
                    status = line.substring(8);
                } else if (line.startsWith("Assigned Freelancer: ")) {
                    freelancer = line.substring(21);
                } else if (line.equals("---------------------------------")) {
                    FixedRateProject project = new FixedRateProject(name, description, rate, id, "");
                    project.isLoading = true;
                    project.totalEarnings = earnings;
                    project.timer.setFirstStartTime(firstStart);
                    project.timer.setEndTime(lastEnd);
                    project.timer.setTotalTimeSpent(totalTime);
                    project.status = ProjectStatus.Status.valueOf(status.toUpperCase());
                    project.freelancerId = freelancer;
                    projects.add(project);
                    project.isLoading = false;
                }
            }
        } catch (IOException e) {
        }
        return projects;
    }
}
