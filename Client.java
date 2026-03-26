import java.io.*;
import java.util.*;

public class Client extends User {
    private List<Project> createdProjects;
    private List<Project> assignedProjects;

    public Client(String id, String username, String password, String name) {
        super(id, username, password, name);
        this.createdProjects = new ArrayList<>();
        this.assignedProjects = new ArrayList<>();
    }

    public List<Project> getCreatedProjects() {
        return createdProjects;
    }

    public String getUserType() {
        return "Client";
    }

    public List<Project> getAssignedProjects() {
        return assignedProjects;
    }

    public void postProject(String projectName, String description, String projectType, double rate) {
        String projectId = "proj" + System.currentTimeMillis();
        String clientId = getId();

        Project project = null;
        if ("Hourly".equalsIgnoreCase(projectType)) {
            project = new HourlyRateProject(projectName, description, rate, projectId, clientId);
        } else if ("Fixed".equalsIgnoreCase(projectType)) {
            project = new FixedRateProject(projectName, description, rate, projectId, clientId);
        }

        if (project != null) {
            createdProjects.add(project);
            saveProjectToFile(project);
            System.out.println("Project posted successfully: " + projectName);
        }
    }

    public void assignProject(Freelancer freelancer, Project project) {
        ProjectStatus.Status currentStatus = ProjectStatus.getStatusOfProject(project.getProjectId());

        if (currentStatus == ProjectStatus.Status.PENDING) {
            project.setFreelancerId(freelancer.getId());
            project.setStatus(ProjectStatus.Status.ASSIGNED);

            freelancer.getInProgressProjects().add(project);
            assignedProjects.add(project);

            updateProjectInFile(project);
            System.out.println("Assigned project to freelancer: " + freelancer.getUsername());
        } else {
            System.out.println("Project is already assigned or completed.");
        }
    }

    private void saveProjectToFile(Project project) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("projects.txt", true))) {
            writer.println(project.getProjectId() + "|" + project.getProjectName() + "|" + project.getClientId() +
                    "|" + project.getStatus() + "|" + project.getFreelancerId());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void updateProjectInFile(Project project) {
        List<Project> allProjects = loadAllProjects();

        for (int i = 0; i < allProjects.size(); i++) {
            if (allProjects.get(i).getProjectId().equals(project.getProjectId())) {
                allProjects.set(i, project);
                break;
            }
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter("projects.txt"))) {
            for (Project p : allProjects) {
                writer.println(p.getProjectId() + "|" + p.getProjectName() + "|" + p.getClientId() +
                        "|" + p.getStatus() + "|" + p.getFreelancerId());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private List<Project> loadAllProjects() {
        List<Project> projects = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("projects.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                String projectId = parts[0];
                String projectName = parts[1];
                String description = parts[2];
                String clientId = parts[2];
                ProjectStatus.Status status = ProjectStatus.Status.valueOf(parts[3]);
                String freelancerId = parts[4];

                Project project = new Project(projectName, description, projectId, clientId) {
                    @Override
                    public String getDescription() {
                        return "Description of " + projectName;
                    }

                    @Override
                    public double getProjectRate() {
                        return 50.0;
                    }

                    @Override
                    public void calculateProjectEarning() {
                    }

                    @Override
                    public String getProjectType() {
                        return "Hourly";
                    }

                    @Override
                    public void saveProjectData() {
                    }

                    @Override
                    public void recordTimeSession() {
                    }
                };
                project.setFreelancerId(freelancerId);
                project.setStatus(status);
                projects.add(project);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return projects;
    }

    public void saveClientData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("clients.txt", true))) {
            writer.println(getId());
            writer.println(getUsername());
            writer.println(getPassword());
            writer.println(getName());
            System.out.println("Client data saved.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<Client> loadAllClients() {
        List<Client> clients = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("clients.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String clientId = line;
                String username = reader.readLine();
                String password = reader.readLine();
                String name = reader.readLine();

                Client client = new Client(clientId, username, password, name);
                clients.add(client);

                reader.readLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return clients;
    }
}
