package canvas.dankook.ac.jobmatchapp;

import java.util.ArrayList;
import java.util.List;

public class JobRepository {
    private static List<Job> jobList = null;

    public static synchronized List<Job> getJobs() {
        if (jobList == null) {
            jobList = new ArrayList<>();
            jobList.add(new Job("Android Developer Intern", "TechCorp Inc.", "Seoul (Hybrid)", "Develop and maintain Android applications using Java and Kotlin. Work closely with UI/UX designers and back-end engineers. Experience with Room and REST APIs is a plus."));
            jobList.add(new Job("Junior Mobile Engineer", "StartupLab", "Gangnam, Seoul", "Build scalable mobile experiences. Looking for students or recent graduates familiar with Android SDK, XML layouts, and Git version control."));
            jobList.add(new Job("Frontend Web & App Developer", "Global Solutions", "Pangyo, Seongnam", "Support our web and mobile apps. Responsibilities include UI implementation, debugging, and writing unit tests. Mentorship provided."));
            jobList.add(new Job("UI/UX Mobile Assistant", "Creative Minds", "Online / Remote", "Assist in designing user interfaces for upcoming mobile products, creating wireframes, and testing user flows on various Android screen sizes."));
            jobList.add(new Job("Java Software Engineer (Entry)", "Enterprise Systems", "Incheon", "Design backend services and internal Android tools using Java. Strong fundamentals in Object-Oriented Programming and database management required."));
        }
        return jobList;
    }

    public static synchronized void addJob(Job job) {
        getJobs().add(0, job);
    }
}
