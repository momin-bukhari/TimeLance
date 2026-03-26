import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;



public class Freelancer extends User {
    private String skills;
    private List<Project> appliedProjects;
    private List<Project> inProgressProjects;

 public void viewAssignmentRequests() {
    List<ProjectAssignmentRequest> requests = ProjectAssignmentRequest.loadAllRequests().stream()
            .filter(req -> req.getFreelancerId().equals(this.id))
            .filter(req -> req.getStatus() == ProjectAssignmentRequest.RequestStatus.PENDING)
            .collect(Collectors.toList());

    if (requests.isEmpty()) {
        JOptionPane.showMessageDialog(null, "No pending assignment requests.");
        return;
    }

    // Create dialog
    JDialog requestDialog = new JDialog();
    requestDialog.setTitle("Assignment Requests");
    requestDialog.setLayout(new BorderLayout());

    // Create list model
    DefaultListModel<String> listModel = new DefaultListModel<>();
    for (ProjectAssignmentRequest req : requests) {
        Project p = new ProjectManager().getProjectById(req.getProjectId());
        listModel.addElement(p.getProjectName() + " (Client: " + req.getClientId() + ")");
    }

    JList<String> requestList = new JList<>(listModel);
    requestDialog.add(new JScrollPane(requestList), BorderLayout.CENTER);

    // Create button panel
    JPanel buttonPanel = new JPanel();
    JButton acceptButton = new JButton("Accept");
    JButton rejectButton = new JButton("Reject");

    acceptButton.addActionListener(e -> {
        int selectedIndex = requestList.getSelectedIndex();
        if (selectedIndex != -1) {
            ProjectAssignmentRequest selectedReq = requests.get(selectedIndex);
            selectedReq.setStatus(ProjectAssignmentRequest.RequestStatus.ACCEPTED);
            ProjectAssignmentRequest.updateRequest(selectedReq);
            new ProjectManager().finalizeAssignment(selectedReq);
            requestDialog.dispose();
            JOptionPane.showMessageDialog(requestDialog, "Project accepted!");
        }
    });

    rejectButton.addActionListener(e -> {
        int selectedIndex = requestList.getSelectedIndex();
        if (selectedIndex != -1) {
            ProjectAssignmentRequest selectedReq = requests.get(selectedIndex);
            selectedReq.setStatus(ProjectAssignmentRequest.RequestStatus.REJECTED);
            ProjectAssignmentRequest.updateRequest(selectedReq);
            requestDialog.dispose();
            JOptionPane.showMessageDialog(requestDialog, "Project rejected.");
        }
    });

    buttonPanel.add(acceptButton);
    buttonPanel.add(rejectButton);
    requestDialog.add(buttonPanel, BorderLayout.SOUTH);

    requestDialog.pack();
    requestDialog.setLocationRelativeTo(null);
    requestDialog.setVisible(true);
}
    public Freelancer(String id, String username, String password, String name, String skills) {
        super(id, username, password, name);
        this.skills = skills;
        this.appliedProjects = new ArrayList<>();
        this.inProgressProjects = new ArrayList<>();
    }

    public String getSkills() {
        return skills;
    }

    @Override
    public String getUserType() {
        return "Freelancer";
    }

    public List<Project> getAppliedProjects() {
        return appliedProjects;
    }

    public List<Project> getInProgressProjects() {
        return inProgressProjects;
    }

    public void applyForProject(Project project) {
        ProjectStatus.Status status = ProjectStatus.getStatusOfProject(project.getProjectId());
        if (status == ProjectStatus.Status.PENDING) {
            appliedProjects.add(project);
            System.out.println("Applied for project: " + project.getProjectName());
        } else {
            System.out.println("Project is not open for applications.");
        }
    }

    public void viewAvailableProjects(List<Project> allProjects) {
        System.out.println("Available Projects: ");
        for (Project project : allProjects) {
            ProjectStatus.Status status = ProjectStatus.getStatusOfProject(project.getProjectId());
            if (status == ProjectStatus.Status.PENDING) {
                System.out.println(project.getProjectName() + " - " + project.getProjectId());
            }
        }
    }

    public void trackTimeForProject(String projectId) {
        Project project = findProjectInProgress(projectId);
        if (project != null) {
            project.getTimer().start();
            System.out.println("Tracking time for project: " + project.getProjectName());
        } else {
            System.out.println("Project is not assigned to you or is not in progress.");
        }
    }

    private Project findProjectInProgress(String projectId) {
        for (Project project : inProgressProjects) {
            if (project.getProjectId().equals(projectId)
                    && project.getStatus() == ProjectStatus.Status.ASSIGNED) {
                return project;
            }
        }
        return null;
    }

    public void markProjectAsCompleted(ProjectManager pm, String projectId) {
        Project project = findProjectInProgress(projectId);
        if (project != null) {
            project.setStatus(ProjectStatus.Status.COMPLETED);
            ProjectStatus.updateStatus(projectId, ProjectStatus.Status.COMPLETED);
            pm.updateProject(project);
            inProgressProjects.remove(project);
            System.out.println("Project '" + project.getProjectName() + "' marked as completed.");
        } else {
            System.out.println("No in-progress project found with the given ID.");
        }
    }

    public void saveFreelancerData() {
        List<Freelancer> existingFreelancers = loadAllFreelancers();
        boolean exists = existingFreelancers.stream()
                .anyMatch(f -> f.getId().equals(this.getId()));

        if (!exists) {
            try (PrintWriter writer = new PrintWriter(new FileWriter("freelancers.txt", true))) {
                writer.println(getId() + "|" + getUsername() + "|" + getPassword() + "|" + getName() + "|" + skills);
                System.out.println("Freelancer data saved successfully.");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static List<Freelancer> loadAllFreelancers() {
        List<Freelancer> freelancers = new ArrayList<>();
        File file = new File("freelancers.txt");

        if (!file.exists())
            return freelancers;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;

                String[] parts = line.split("\\|");
                if (parts.length == 5) {
                    String id = parts[0];
                    String username = parts[1];
                    String password = parts[2];
                    String name = parts[3];
                    String skills = parts[4];

                    Freelancer freelancer = new Freelancer(id, username, password, name, skills);
                    freelancers.add(freelancer);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return freelancers;
    }

    public void viewTimeHistory() {
        System.out.println("\n=== Time Tracking Options ===");
        System.out.println("1. View time history for assigned projects");
        System.out.println("2. View time history for completed projects");
        System.out.println("3. Back to dashboard");

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    viewProjectTimeHistory(false);
                    break;
                case 2:
                    viewProjectTimeHistory(true);
                    break;
                case 3:
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    public static void showTimeHistory(String freelancerId) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Enter the Project ID to view time history: ");
            String targetProjectId = scanner.nextLine();

            File file = new File("time_history.txt");
            boolean found = false;

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                boolean displayBlock = false;

                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("Project ID: ")) {
                        displayBlock = line.equals("Project ID: " + targetProjectId);
                    }

                    if (displayBlock) {
                        System.out.println(line);
                        if (line.equals("---------------------------------")) {
                            found = true;
                            displayBlock = false;
                        }
                    }
                }

                if (!found) {
                    System.out.println("No time history found for the given Project ID.");
                }
            } catch (IOException e) {
                System.out.println("An error occurred while reading the time history.");
                e.printStackTrace();
            }
        }
    }

    private void viewProjectTimeHistory(boolean completed) {
        ProjectManager projectManager = new ProjectManager();
        List<Project> projectList;

        if (completed) {
            projectList = projectManager.getCompletedProjectsByFreelancer(id);
            System.out.println("\n=== Time History for Completed Projects ===");
        } else {
            projectList = projectManager.getAssignedProjects(id);
            System.out.println("\n=== Time History for Assigned Projects ===");
        }

        if (projectList.isEmpty()) {
            System.out.println("No " + (completed ? "completed" : "assigned") + " projects found.");
            return;
        }

        for (int i = 0; i < projectList.size(); i++) {
            Project project = projectList.get(i);
            System.out.println((i + 1) + ". " + project.getProjectName() + " (ID: " + project.getProjectId() + ")");
        }

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Select a project to view time history (0 to cancel): ");
            int selection = scanner.nextInt();
            scanner.nextLine();

            if (selection == 0) {
                return;
            }

            if (selection > 0 && selection <= projectList.size()) {
                Project selectedProject = projectList.get(selection - 1);
                displayTimeHistoryForProject(selectedProject.getProjectId());
            } else {
                System.out.println("Invalid selection.");
            }
        }
    }

    private void displayTimeHistoryForProject(String projectId) {
        try (BufferedReader reader = new BufferedReader(new FileReader("time_history.txt"))) {
            String line;
            boolean foundProject = false;
            boolean isCurrentRecord = false;

            System.out.println("\n=== Time Sessions ===");

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Project ID: " + projectId)) {
                    foundProject = true;
                    isCurrentRecord = true;
                    System.out.println(line);
                } else if (isCurrentRecord) {
                    if (line.equals("---------------------------------")) {
                        System.out.println(line);
                        isCurrentRecord = false;
                    } else {
                        System.out.println(line);
                    }
                }
            }

            if (!foundProject) {
                System.out.println("No time history found for this project.");
            }
        } catch (IOException e) {
            System.out.println("Error reading time history: " + e.getMessage());
        }
    }
}
