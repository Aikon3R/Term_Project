package canvas.dankook.ac.jobmatchapp;

import java.io.Serializable;

public class CandidateIntro implements Serializable {
    private String candidateName;
    private String candidateEmail;
    private String headline;
    private String skills;
    private String bio;

    public CandidateIntro() {
        // Required for Firestore serialization/deserialization
    }

    public CandidateIntro(String candidateName, String candidateEmail, String headline, String skills, String bio) {
        this.candidateName = candidateName;
        this.candidateEmail = candidateEmail;
        this.headline = headline;
        this.skills = skills;
        this.bio = bio;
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

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}
