import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class Timer {
    private String startTime;
    private String endTime;
    private String firstStartTime;
    private double totalTimeSpent;
    private double previousTotalTime;
    private double lastSessionDuration;

    private LocalDateTime internalStart;
    private Duration accumulatedTime;
    private boolean isRunning;

    public Timer() {
        this.totalTimeSpent = 0;
        this.previousTotalTime = 0;
        this.accumulatedTime = Duration.ZERO;
        this.isRunning = false;
    }

    public void start() {
        if (!isRunning) {
            internalStart = LocalDateTime.now();
            startTime = internalStart.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            if (firstStartTime == null) {
                firstStartTime = startTime;
            }
            isRunning = true;
        }
    }

    public void pause() {
        if (isRunning) {
            LocalDateTime pauseTime = LocalDateTime.now();
            Duration session = Duration.between(internalStart, pauseTime);
            accumulatedTime = accumulatedTime.plus(session);
            lastSessionDuration = session.toMinutes() / 60.0;
            endTime = pauseTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            totalTimeSpent = accumulatedTime.toMinutes() / 60.0;
            isRunning = false;
        }
    }

    public void stop() {
        if (isRunning) {
            pause();
        }
        previousTotalTime = totalTimeSpent - lastSessionDuration;
    }

    public void resume() {
        start(); // acts same as start in this design
    }

    public double getLastSessionDuration() {
        return lastSessionDuration;
    }

    public double getTotalTimeSpent() {
        if (isRunning) {
            Duration currentSession = Duration.between(internalStart, LocalDateTime.now());
            return (accumulatedTime.plus(currentSession)).toMinutes() / 60.0;
        }
        return totalTimeSpent;
    }

    public boolean isRunning() {
        return isRunning;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getFirstStartTime() {
        return firstStartTime;
    }

    public void setFirstStartTime(String time) {
        this.firstStartTime = time;
    }

    public double getPreviousTotalTime() {
        return previousTotalTime;
    }

    public void setPreviousTotalTime(double previousTotalTime) {
        this.previousTotalTime = previousTotalTime;
    }

    public void setTotalTimeSpent(double time) {
        this.totalTimeSpent = time;
        this.accumulatedTime = Duration.ofMinutes((long) (time * 60));
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }
}