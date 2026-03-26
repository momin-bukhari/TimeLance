abstract class Project {
    protected String projectName;
    protected String description;
    protected String projectId;
    protected Timer timer;
    protected double totalEarnings;
    protected ProjectStatus.Status status;
    protected String clientId;
    protected String freelancerId;

    public Project(String projectName, String description, String projectId, String clientId) {
        this.projectName = projectName;
        this.description = description;
        this.projectId = projectId != null ? projectId : String.valueOf(System.currentTimeMillis());
        this.clientId = clientId;
        this.timer = new Timer();
        this.status = ProjectStatus.Status.PENDING;
        this.freelancerId = null;
    }

    public abstract String getDescription();

    public abstract double getProjectRate();

    public abstract void calculateProjectEarning();

    public abstract String getProjectType();

    public String getProjectName() {
        return projectName;
    }

    public String getProjectId() {
        return projectId;
    }

    public ProjectStatus.Status getStatus() {
        return status;
    }

    public Timer getTimer() {
        return timer;
    }

    public void setTimer(Timer timer) {
        this.timer = timer;
    }

    public double getTotalEarnings() {
        return totalEarnings;
    }

    public String getClientId() {
        return clientId;
    }

    public String getFreelancerId() {
        return freelancerId;
    }

    public void setFreelancerId(String freelancerId) {
        this.freelancerId = freelancerId;
    }

    public abstract void saveProjectData();

    public abstract void recordTimeSession();

    @Override
    public String toString() {
        return "Project ID: " + projectId +
                "\nName: " + projectName +
                "\nType: " + getProjectType() +
                "\nStatus: " + status +
                "\nRate: $" + getProjectRate() +
                "\nClient: " + clientId;
    }

    public void setStatus(ProjectStatus.Status status) {
        this.status = status;
    }

    public String getEarningsBreakdown() {
        if ("Hourly".equalsIgnoreCase(getProjectType())) {
            return String.format("%.2f hours × $%.2f/hr = $%.2f",
                    getTimer().getTotalTimeSpent(),
                    getProjectRate(),
                    getTotalEarnings());
        } else {
            return String.format("Fixed rate: $%.2f", getTotalEarnings());
        }
    }
}

