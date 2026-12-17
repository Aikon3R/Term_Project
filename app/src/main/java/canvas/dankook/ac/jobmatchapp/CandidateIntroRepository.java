package canvas.dankook.ac.jobmatchapp;

import java.util.ArrayList;
import java.util.List;

public class CandidateIntroRepository {
    private static List<CandidateIntro> introList = null;

    public static synchronized List<CandidateIntro> getIntros() {
        if (introList == null) {
            introList = new ArrayList<>();
            introList.add(new CandidateIntro("Alex Johnson", "alex@candidate.com", "Junior Android Developer", "Java, Kotlin, XML, Git", "Computer Science student looking for an internship in mobile development. Passionate about clean code and UI design."));
            introList.add(new CandidateIntro("Sophia Smith", "sophia@candidate.com", "Mobile UI/UX Enthusiast", "Figma, Android Studio, Material Design", "Recent graduate with a strong eye for user experience. Eager to contribute to innovative mobile apps."));
        }
        return introList;
    }

    public static synchronized void addIntro(CandidateIntro intro) {
        getIntros().add(0, intro);
    }
}
