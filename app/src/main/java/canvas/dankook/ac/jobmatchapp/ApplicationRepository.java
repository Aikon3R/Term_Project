package canvas.dankook.ac.jobmatchapp;

import java.util.ArrayList;
import java.util.List;

public class ApplicationRepository {
    private static List<Application> applicationList = null;

    public static synchronized List<Application> getApplications() {
        if (applicationList == null) {
            applicationList = new ArrayList<>();
        }
        return applicationList;
    }

    public static synchronized void addApplication(Application application) {
        if (applicationList == null) {
            applicationList = new ArrayList<>();
        }
        applicationList.add(0, application);
    }
}
