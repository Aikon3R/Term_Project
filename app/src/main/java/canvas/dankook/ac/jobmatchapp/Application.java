package canvas.dankook.ac.jobmatchapp;

import java.io.Serializable;

public class Application implements Serializable {
    private String candidateName;
    private String candidateEmail;
    private String jobTitle;
    private String company;
    private String cvFileName;
    private String status; // "Pending", "Reviewing", "Accepted", "Rejected"
    private String timestamp;

    public Application() {
        // Required for Firestore
    }

    public Application(String candidateName, String candidateEmail, String jobTitle, String company, String cvFileName, String status, String timestamp) {
        this.candidateName = candidateName;
        this.candidateEmail = candidateEmail;
        this.jobTitle = jobTitle;
        this.company = company;
        this.cvFileName = cvFileName;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getCandidateEmail() {
        return candidateEmail;
    }

    public void setCandidateEmail(String candidateEmail) {
        this.candidateEmail = candidateEmail;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getCvFileName() {
        return cvFileName;
    }

    public void setCvFileName(String cvFileName) {
        this.cvFileName = cvFileName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
