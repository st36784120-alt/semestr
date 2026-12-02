import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Task1StudentGradeBook {
    public static void main(String[] args) {
        StudentGradeBook book = new StudentGradeBook("Олександр Коваленко");

        System.out.println("================ 🎓 ЕЛЕКТРОННИЙ ЖУРНАЛ СТУДЕНТА ================");
        System.out.println("Студент: " + book.getStudentName());

        book.setGrade("Java", 95);
        book.setGrade("Алгоритми", 82);
        book.setGrade("Вища математика", 54);
        book.setGrade("Бази даних", 89);
        book.setGrade("Фізика", 48);

        if (!book.setGrade("Java", 120)) {
            System.out.println("  ⚠️ Відхилено некоректну оцінку: Java -> 120");
        }

        String best = book.getBestSubject();
        System.out.println();
        System.out.println("--- Стан до відсіву (" + book.getGradesCopy().size() + " предметів) ---");
        System.out.printf(Locale.US, "  • Середній бал:      %.2f%n", book.getAverageGrade());
        System.out.println("  • Найкращий предмет: " + best + " (" + book.getGrade(best) + ")");
        System.out.println("  • Оцінка з \"Англійська\" (getOrDefault): " + book.getGrade("Англійська"));

        List<String> failingNames = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : book.getGradesCopy().entrySet()) {
            if (entry.getValue() < 60) {
                failingNames.add(entry.getKey());
            }
        }

        int removedCount = book.removeFailingSubjects(60);
        System.out.println();
        System.out.println("--- Очищення нескладених предметів (< 60) через Iterator ---");
        System.out.println("  🗑️ Видалено предметів: " + removedCount + " (" + String.join(", ", failingNames) + ")");
        System.out.println("  • Залишилось предметів: " + book.getGradesCopy().size());
        System.out.printf(Locale.US, "  • Новий середній бал:   %.2f%n", book.getAverageGrade());

        HashMap<String, Integer> copy = book.getGradesCopy();
        copy.clear();
        System.out.println();
        System.out.println("--- Перевірка захисної копії ---");
        System.out.println("  Розмір copy після clear(): " + copy.size() + " | Розмір у журналі: " + book.getGradesCopy().size() + " ✅");
        System.out.println("================================================================");
    }
}

class StudentGradeBook {
    private String studentName;
    private HashMap<String, Integer> grades = new HashMap<>();

    public StudentGradeBook(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentName() {
        return studentName;
    }

    public boolean setGrade(String subject, int score) {
        if (subject == null || subject.trim().isEmpty() || score < 0 || score > 100) {
            return false;
        }
        grades.put(subject, score);
        return true;
    }

    public int getGrade(String subject) {
        return grades.getOrDefault(subject, 0);
    }

    public double getAverageGrade() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        int sum = 0;
        for (int score : grades.values()) {
            sum += score;
        }
        return (double) sum / grades.size();
    }

    public String getBestSubject() {
        if (grades.isEmpty()) {
            return "Немає";
        }
        String bestSubject = null;
        int maxScore = -1;
        for (Map.Entry<String, Integer> entry : grades.entrySet()) {
            if (entry.getValue() > maxScore) {
                maxScore = entry.getValue();
                bestSubject = entry.getKey();
            }
        }
        return bestSubject;
    }

    public int removeFailingSubjects(int minPassScore) {
        int removed = 0;
        Iterator<Map.Entry<String, Integer>> it = grades.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            if (entry.getValue() < minPassScore) {
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public HashMap<String, Integer> getGradesCopy() {
        return new HashMap<>(grades);
    }
}