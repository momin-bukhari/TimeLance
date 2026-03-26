import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class ProjectManager {
    private final String PROJECT_FILE = "projects.txt";
    private final String DELIMITER = "|";

    public void postProject(String name, String description, String type, double rate, String clientId) {
        String projectId = "project" + System.currentTimeMillis();
        Project project = null;

        if (type.equalsIgnoreCase("hourly")) {
            project = new HourlyRateProject(name, description, rate, projectId, clientId);
        } else if (type.equalsIgnoreCase("fixed")) {
            project = new FixedRateProject(name, description, rate, projectId, clientId);
        }

        if (project != null) {
            saveProjectToFile(project);
        }
    }

    public Project getProjectById(String projectId) {
        return viewAllProjects().stream()
                .filter(p -> p.getProjectId().equals(projectId))
                .findFirst()
                .orElse(null);
    }

    public void markProjectAsCompleted(Project project) {
        project.setStatus(ProjectStatus.Status.COMPLETED);
        project.calculateProjectEarning(); // Finalize earnings
        updateProject(project);
    }

    private void saveProjectToFile(Project project) {
        List<Project> projects = viewAllProjects();
        projects.add(project);
        saveAllProjects(projects);
    }

    public List<Project> viewAllProjects() {
        List<Project> projects = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(PROJECT_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;
                String[] parts = line.split("\\" + DELIMITER, -1);
                if (parts.length < 10)
                    continue;

                String projectId = parts[0];
                String projectName = parts[1];
                String description = parts[2];
                double rate = Double.parseDouble(parts[3]);
                String clientId = parts[4];
                ProjectStatus.Status status;
                try {
                    status = ProjectStatus.Status.valueOf(parts[5].toUpperCase());
                } catch (Exception e) {
                    status = ProjectStatus.Status.PENDING;
                }
                String projectType = parts[6];
                String freelancerId = parts[7].equals("None") ? null : parts[7];
                double totalEarnings = Double.parseDouble(parts[8]);
                double totalTimeSpent = Double.parseDouble(parts[9]);

                Project project = null;
                if ("HOURLY".equalsIgnoreCase(projectType)) {
                    HourlyRateProject hProj = new HourlyRateProject(projectName, description, rate, projectId,
                            clientId);
                    hProj.totalEarnings = totalEarnings;
                    hProj.getTimer().setTotalTimeSpent(totalTimeSpent);
                    project = hProj;
                } else if ("FIXED".equalsIgnoreCase(projectType)) {
                    FixedRateProject fProj = new FixedRateProject(projectName, description, rate, projectId,
                            clientId);
                    fProj.totalEarnings = totalEarnings;
                    fProj.getTimer().setTotalTimeSpent(totalTimeSpent);
                    project = fProj;
                } else {
                    // Unknown project type fallback, create as Hourly
                    HourlyRateProject hProj = new HourlyRateProject(projectName, description, rate, projectId,
                            clientId);
                    hProj.totalEarnings = totalEarnings;
                    hProj.getTimer().setTotalTimeSpent(totalTimeSpent);
                    project = hProj;
                }

                if (project != null) {
                    project.setStatus(status);
                    project.setFreelancerId(freelancerId);
                    projects.add(project);
                }
            }
        } catch (FileNotFoundException e) {
            // No projects yet; just return empty list
        } catch (IOException e) {
            e.printStackTrace();
        }
        return projects;
    }

public List<Project> getAllProjectsForFreelancer(String freelancerId) {
return viewAllProjects().stream()
        .filter(p -> p.getFreelancerId() != null && p.getFreelancerId().equals(freelancerId))
        .collect(Collectors.toList());
}

    public void createAssignmentRequest(String projectId, String freelancerId, String clientId) {
    Project project = getProjectById(projectId);
    if (project != null && project.getStatus() == ProjectStatus.Status.PENDING) {
        ProjectAssignmentRequest request = new ProjectAssignmentRequest(
                projectId, freelancerId, clientId);
        request.saveRequest();
        System.out.println("Assignment request sent to freelancer.");
    } else {
        System.out.println("Project not available for assignment.");
    }
}

public void finalizeAssignment(ProjectAssignmentRequest request) {
    if (request.getStatus() == ProjectAssignmentRequest.RequestStatus.ACCEPTED) {
        List<Project> projects = viewAllProjects();
        for (Project p : projects) {
            if (p.getProjectId().equals(request.getProjectId())) {
                p.setStatus(ProjectStatus.Status.ASSIGNED);
                p.setFreelancerId(request.getFreelancerId());
                saveAllProjects(projects); 
                break;
            }
        }
    }
    ProjectAssignmentRequest.updateRequest(request);
}

    private void saveAllProjects(List<Project> projects) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PROJECT_FILE))) {
            for (Project project : projects) {
                String freelancerId = project.getFreelancerId() != null ? project.getFreelancerId() : "None";
                String line = String.join(DELIMITER,
                        project.getProjectId(),
                        project.getProjectName(),
                        project.getDescription(),
                        String.valueOf(project.getProjectRate()),
                        project.getClientId(),
                        project.getStatus().name(),
                        project.getProjectType(),
                        freelancerId,
                        String.valueOf(project.getTotalEarnings()),
                        String.valueOf(project.getTimer().getTotalTimeSpent()));
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void updateProject(Project updatedProject) {
        List<Project> projects = viewAllProjects();
        for (int i = 0; i < projects.size(); i++) {
            if (projects.get(i).getProjectId().equals(updatedProject.getProjectId())) {
                projects.set(i, updatedProject);
                break;
            }
        }
        saveAllProjects(projects);
        updatedProject.saveProjectData();
    }

    public List<Project> getCompletedProjectsByFreelancer(String freelancerId) {
        List<Project> completedProjects = new ArrayList<>();
        for (Project project : viewAllProjects()) {
            if (freelancerId.equals(project.getFreelancerId())
                    && project.getStatus() == ProjectStatus.Status.COMPLETED) {
                completedProjects.add(project);
            }
        }
        return completedProjects;
    }

    public List<Project> getAssignedProjects(String freelancerId) {
        List<Project> assignedProjects = new ArrayList<>();
        for (Project project : viewAllProjects()) {
            if (freelancerId.equals(project.getFreelancerId())
                    && project.getStatus() == ProjectStatus.Status.ASSIGNED) {
                assignedProjects.add(project);
            }
        }
        return assignedProjects;
    }

}
