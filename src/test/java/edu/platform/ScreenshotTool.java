package edu.platform;

import edu.platform.model.User;
import edu.platform.service.Services;
import edu.platform.ui.*;
import edu.platform.util.DatabaseManager;
import edu.platform.util.DemoData;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/** Есепке арналған скриншоттарды автоматты түрде түсіреді (тек құжаттама үшін). */
public class ScreenshotTool {
    static void shot(Window w, String name) throws Exception {
        Thread.sleep(1200);
        BufferedImage img = new BufferedImage(w.getWidth(), w.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        w.paint(g);
        g.dispose();
        ImageIO.write(img, "png", new File("docs/img/" + name + ".png"));
        System.out.println("saved " + name);
    }

    static void selectTab(Window w, int idx) throws Exception {
        SwingUtilities.invokeAndWait(() -> find(w, JTabbedPane.class).setSelectedIndex(idx));
    }

    static <T extends Component> T find(Container c, Class<T> type) {
        for (Component x : c.getComponents()) {
            if (type.isInstance(x)) return type.cast(x);
            if (x instanceof Container cc) { T r = find(cc, type); if (r != null) return r; }
        }
        return null;
    }

    static void selectRow(Window w, int tabContentIndex, int row) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JTabbedPane tp = find(w, JTabbedPane.class);
            JTable t = find((Container) tp.getComponentAt(tabContentIndex), JTable.class);
            if (t != null && t.getRowCount() > row) t.setRowSelectionInterval(row, row);
        });
    }

    public static void main(String[] a) throws Exception {
        try { run(); } catch (Throwable e) { e.printStackTrace(); System.exit(2); }
    }

    static void run() throws Exception {
        System.setProperty("edu.db.url", "jdbc:postgresql://localhost:5432/eduplatform_test");
        DatabaseManager.getInstance().init();
        try (java.sql.Connection c = DatabaseManager.getInstance().getConnection(); java.sql.Statement st = c.createStatement()) {
            st.execute("TRUNCATE submissions, assignments, enrollments, lessons, courses, users RESTART IDENTITY CASCADE");
        }
        Services s = new Services();
        DemoData.seedIfEmpty(s);
        SwingUtilities.invokeAndWait(UiUtil::applyLookAndFeel);

        LoginFrame lf = new LoginFrame(s);
        SwingUtilities.invokeAndWait(() -> lf.setVisible(true));
        shot(lf, "01-login");
        SwingUtilities.invokeAndWait(() -> { lf.dispose(); });

        // Студент
        User dana = s.auth.login("dana@edu.kz", "student123");
        StudentFrame sf = new StudentFrame(s, dana);
        SwingUtilities.invokeAndWait(() -> sf.setVisible(true));
        shot(sf, "02-student-allcourses");
        selectTab(sf, 1);
        SwingUtilities.invokeAndWait(() -> {
            JTabbedPane tp = find(sf, JTabbedPane.class);
            JList<?> l = find((Container) tp.getComponentAt(1), JList.class);
            l.setSelectedIndex(0);
        });
        Thread.sleep(800);
        SwingUtilities.invokeAndWait(() -> {
            JTabbedPane tp = find(sf, JTabbedPane.class);
            Container c = (Container) tp.getComponentAt(1);
            java.util.List<JList> lists = new java.util.ArrayList<>();
            collect(c, JList.class, lists);
            if (lists.size() > 1) lists.get(1).setSelectedIndex(0);
        });
        shot(sf, "03-student-mycourses");
        selectTab(sf, 2);
        selectRow(sf, 2, 0);
        shot(sf, "04-student-tasks");
        // баға қойып, бағалар қойындысын көрсету
        User teacher = s.auth.login("aigul@edu.kz", "teacher123");
        var sub = s.assignments.submit(dana, s.assignments.forStudent(dana).stream().filter(x -> x.getMaxScore() == 100).findFirst().get(), "Student және Teacher кластары User класынан мұраланады, барлық өрістер private.");
        s.assignments.grade(teacher, s.assignments.submissionsForTeacher(teacher).get(0), 92, "Өте жақсы орындалған!");
        SwingUtilities.invokeAndWait(sf::refreshAll);
        Thread.sleep(800);
        selectTab(sf, 3);
        shot(sf, "05-student-grades");
        SwingUtilities.invokeAndWait(sf::dispose);

        // Оқытушы
        TeacherFrame tf = new TeacherFrame(s, teacher);
        SwingUtilities.invokeAndWait(() -> tf.setVisible(true));
        selectRow(tf, 0, 0);
        shot(tf, "06-teacher-courses");
        selectTab(tf, 1);
        shot(tf, "07-teacher-tasks");
        selectTab(tf, 2);
        selectRow(tf, 2, 0);
        shot(tf, "08-teacher-grading");
        System.exit(0);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    static void collect(Container c, Class type, java.util.List out) {
        for (Component x : c.getComponents()) {
            if (type.isInstance(x)) out.add(x);
            if (x instanceof Container cc) collect(cc, type, out);
        }
    }
}
