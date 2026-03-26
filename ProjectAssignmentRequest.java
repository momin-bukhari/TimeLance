import java.io.*;
import java.util.*;

public class ProjectAssignmentRequest {
    private String requestId;
    private String projectId;
    private String freelancerId;
    private String clientId;
    private RequestStatus status;
    
    public enum RequestStatus {
        PENDING, ACCEPTED, REJECTED
    }

    public ProjectAssignmentRequest(String projectId, String freelancerId, String clientId) {
        this.requestId = "req_" + System.currentTimeMillis();
        this.projectId = projectId;
        this.freelancerId = freelancerId;
        this.clientId = clientId;
        this.status = RequestStatus.PENDING;
    }

    // Getters and setters
    public String getProjectId() { return projectId; }
    public String getFreelancerId() { return freelancerId; }
    public String getClientId() { return clientId; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    // File operations
    private static final String REQUEST_FILE = "assignment_requests.txt";
    private static final String DELIMITER = "|";

    public void saveRequest() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(REQUEST_FILE, true))) {
            writer.println(String.join(DELIMITER,
                    requestId,
                    projectId,
                    freelancerId,
                    clientId,
                    status.toString()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<ProjectAssignmentRequest> loadAllRequests() {
        List<ProjectAssignmentRequest> requests = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(REQUEST_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\" + DELIMITER);
                if (parts.length == 5) {
                    ProjectAssignmentRequest req = new ProjectAssignmentRequest(
                            parts[1], parts[2], parts[3]);
                    req.setStatus(RequestStatus.valueOf(parts[4]));
                    requests.add(req);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return requests;
    }

    public static void updateRequest(ProjectAssignmentRequest updatedReq) {
        List<ProjectAssignmentRequest> requests = loadAllRequests();
        requests.removeIf(req -> req.requestId.equals(updatedReq.requestId));
        requests.add(updatedReq);
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(REQUEST_FILE))) {
            for (ProjectAssignmentRequest req : requests) {
                writer.println(String.join(DELIMITER,
                        req.requestId,
                        req.projectId,
                        req.freelancerId,
                        req.clientId,
                        req.status.toString()));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}