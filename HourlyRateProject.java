import java.io.*;
import java.util.*;


public class HourlyRateProject extends Project {
    private double hourlyRate;
    private static final String PROJECT_FILE = "hourly_projects.txt";
    private static final String TIME_FILE = "time_history.txt";
    private boolean isLoading;

    public HourlyRateProject(String projectName, String description, double hourlyRate, String projectId,
            String clientId) {
        super(projectName, description, projectId, clientId);
        this.hourlyRate = hourlyRate;
    }

    @Override
    public void calculateProjectEarning() {
        // Already correct - no changes needed
        double lastSessionDuration = timer.getLastSessionDuration();
        double sessionEarnings = hourlyRate * lastSessionDuration;
        totalEarnings += sessionEarnings;
    }

    @Override
    public String getProjectType() {
        return "Hourly";
    }

    @Override
    public String getDescription() {
        return this.description;
    }

    @Override
    public double getProjectRate() {
        return this.hourlyRate;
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
                    lines.add("Hourly Rate: " + hourlyRate);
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
            lines.add("Hourly Rate: " + hourlyRate);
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
        double sessionEarnings = sessionDuration * hourlyRate;

        try (FileWriter writer = new FileWriter(TIME_FILE, true)) {
            writer.write("Project ID: " + projectId + "\n");
            writer.write("Project Name: " + projectName + "\n");
            writer.write("Session Start: " + timer.getStartTime() + "\n");
            writer.write("Session End: " + timer.getEndTime() + "\n");
            writer.write("Session Duration: " + sessionDuration + " hours\n");
            writer.write("Earnings This Session: " + sessionEarnings + "\n");
            writer.write("Total Earnings So Far: " + totalEarnings + "\n");
            writer.write("Status: " + status + "\n");
            writer.write("---------------------------------\n");
        } catch (IOException e) {
            e.printStackTrace();
        }

        saveProjectData();
    }

    public static List<HourlyRateProject> loadAll() {
        List<HourlyRateProject> projects = new ArrayList<>();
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
                } else if (line.startsWith("Hourly Rate: ")) {
                    rate = Double.parseDouble(line.substring(13));
                } else if (line.startsWith("Total Earnings: ")) {
                    try {
                        earnings = Double.parseDouble(line.substring(16));
                    } catch (NumberFormatException e) {
                        earnings = 0;
                    }
                } else if (line.startsWith("First Start Time: ")) {
                    firstStart = line.substring(18);
                } else if (line.startsWith("Last End Time: ")) {
                    lastEnd = line.substring(15);
                } else if (line.startsWith("Total Time Spent: ")) {
                    try {
                        String timeText = line.substring(18).replace(" hours", "").trim();
                        totalTime = Double.parseDouble(timeText);
                    } catch (NumberFormatException e) {
                        totalTime = 0;
                    }
                } else if (line.startsWith("Status: ")) {
                    status = line.substring(8);
                } else if (line.startsWith("Assigned Freelancer: ")) {
                    freelancer = line.substring(21);
                } else if (line.equals("---------------------------------")) {
                    HourlyRateProject project = new HourlyRateProject(name, description, rate, id, "");
                    project.isLoading = true;
                    project.totalEarnings = earnings;
                    if (firstStart != null)
                        project.timer.setFirstStartTime(firstStart);
                    if (lastEnd != null)
                        project.timer.setEndTime(lastEnd);
                    if (totalTime > 0)
                        project.timer.setTotalTimeSpent(totalTime);
                    if (status != null) {
                        try {
                            project.status = ProjectStatus.Status.valueOf(status.toUpperCase());
                        } catch (IllegalArgumentException e) {
                            project.status = ProjectStatus.Status.PENDING;
                        }
                    }
                    project.freelancerId = freelancer;
                    projects.add(project);
                    project.isLoading = false;

                    id = null;
                    name = null;
                    freelancer = null;
                    description = null;
                    rate = 0;
                    earnings = 0;
                    firstStart = null;
                    lastEnd = null;
                    totalTime = 0;
                    status = null;
                }
            }
        } catch (IOException e) {
        }
        return projects;
    }
}
