package edu.platform.ui;

import edu.platform.model.*;
import edu.platform.service.NotificationService;
import edu.platform.service.Services;
import edu.platform.util.AsyncTask;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Студенттің жұмыс терезесі. */
public class StudentFrame extends JFrame {
    private final Services services;
    private final User student;
    private final NotificationService notifier;
    private final JLabel status = new JLabel(" ");

    // 1. Барлық курстар
    private final DefaultTableModel allModel = UiUtil.model("Курс", "Оқытушы", "Сипаттама");
    private final JTable allTable = UiUtil.table(allModel);
    private List<Course> allCourses = new ArrayList<>();

    // 2. Менің курстарым
    private final DefaultListModel<Course> myCoursesModel = new DefaultListModel<>();
    private final JList<Course> myCoursesList = new JList<>(myCoursesModel);
    private final DefaultListModel<Lesson> lessonsModel = new DefaultListModel<>();
    private final JList<Lesson> lessonsList = new JList<>(lessonsModel);
    private final JTextArea lessonText = UiUtil.textArea(8);

    // 3. Тапсырмалар
    private final DefaultTableModel taskModel = UiUtil.model("Курс", "Тапсырма", "Мерзімі", "Макс. балл", "Күйі");
    private final JTable taskTable = UiUtil.table(taskModel);
    private List<Assignment> tasks = new ArrayList<>();
    private Map<Integer, Submission> mySubs = Map.of();
    private final JTextArea taskDesc = UiUtil.textArea(3);
    private final JTextArea answerArea = UiUtil.textArea(5);

    // 4. Бағалар
    private final DefaultTableModel gradeModel = UiUtil.model("Курс", "Тапсырма", "Балл", "Әріптік", "5 балдық", "Оқытушы пікірі");
    private final JTable gradeTable = UiUtil.table(gradeModel);
    private final JLabel avgLabel = new JLabel("Орташа көрсеткіш: -");
    private final GradingStrategy letter = new PercentGradingStrategy();
    private final GradingStrategy five = new FivePointGradingStrategy();

    public StudentFrame(Services services, User student) {
        super("EduPlatform - Студент: " + student.getFullName());
        this.services = services;
        this.student = student;
        this.notifier = new NotificationService(services.assignments);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiUtil.BG);

        JButton logout = UiUtil.button("Шығу", UiUtil.PRIMARY_DARK);
        logout.addActionListener(e -> logout());
        add(UiUtil.header("Студент кабинеті", student.getFullName() + "  |  Топ: " + student.getExtraInfo(), logout), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Барлық курстар", buildAllCourses());
        tabs.addTab("Менің курстарым", buildMyCourses());
        tabs.addTab("Тапсырмалар", buildTasks());
        tabs.addTab("Бағалар", buildGrades());
        add(tabs, BorderLayout.CENTER);

        status.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        add(status, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { notifier.stop(); }
        });
        notifier.start(student, list -> SwingUtilities.invokeLater(() -> {
            if (list.isEmpty()) {
                status.setForeground(new Color(22, 101, 52));
                status.setText("Жақын арада тапсыру мерзімі бар тапсырмалар жоқ");
            } else {
                status.setForeground(UiUtil.DANGER);
                status.setText("Назар аударыңыз! Мерзімі жақын: " + list.get(0).getTitle()
                        + " (" + list.get(0).getDeadline() + ")" + (list.size() > 1 ? " және тағы " + (list.size() - 1) : ""));
            }
        }));
        refreshAll();
    }

    private void logout() {
        notifier.stop();
        dispose();
        new LoginFrame(services).setVisible(true);
    }

    public void refreshAll() {
        loadAllCourses();
        loadMyCourses();
        loadTasks();
        loadGrades();
    }

    // ---------------- 1. Барлық курстар ----------------
    private JPanel buildAllCourses() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(new JScrollPane(allTable), BorderLayout.CENTER);
        JButton enroll = UiUtil.button("Курсқа жазылу", new Color(22, 163, 74));
        enroll.addActionListener(e -> {
            int i = allTable.getSelectedRow();
            if (i < 0) { UiUtil.info(this, "Алдымен курсты таңдаңыз"); return; }
            Course c = allCourses.get(i);
            AsyncTask.run(() -> { services.courses.enroll(student, c); return c; },
                    ok -> { UiUtil.info(this, "«" + ok.getTitle() + "» курсына жазылдыңыз"); refreshAll(); },
                    ex -> UiUtil.error(this, ex));
        });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(enroll);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private void loadAllCourses() {
        AsyncTask.run(services.courses::allCourses, list -> {
            allCourses = list;
            allModel.setRowCount(0);
            for (Course c : list) allModel.addRow(new Object[]{c.getTitle(), c.getTeacherName(), c.getDescription()});
        }, ex -> UiUtil.error(this, ex));
    }

    // ---------------- 2. Менің курстарым ----------------
    private JPanel buildMyCourses() {
        JPanel p = new JPanel(new GridLayout(1, 3, 10, 0));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        myCoursesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        myCoursesList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadLessons(myCoursesList.getSelectedValue());
        });
        JButton leave = UiUtil.button("Курстан шығу", UiUtil.DANGER);
        leave.addActionListener(e -> {
            Course c = myCoursesList.getSelectedValue();
            if (c == null || !UiUtil.confirm(this, "«" + c.getTitle() + "» курсынан шығасыз ба?")) return;
            AsyncTask.run(() -> { services.courses.unenroll(student, c); return c; },
                    ok -> refreshAll(), ex -> UiUtil.error(this, ex));
        });
        JPanel left = UiUtil.titled("Менің курстарым", new JScrollPane(myCoursesList));
        left.add(leave, BorderLayout.SOUTH);

        lessonsList.addListSelectionListener(e -> {
            Lesson l = lessonsList.getSelectedValue();
            lessonText.setText(l == null ? "" : l.getTitle() + "\n\n" + l.getContent());
            lessonText.setCaretPosition(0);
        });
        lessonText.setEditable(false);

        p.add(left);
        p.add(UiUtil.titled("Сабақтар", new JScrollPane(lessonsList)));
        p.add(UiUtil.titled("Сабақ мазмұны", new JScrollPane(lessonText)));
        return p;
    }

    private void loadMyCourses() {
        AsyncTask.run(() -> services.courses.coursesOfStudent(student), list -> {
            myCoursesModel.clear();
            list.forEach(myCoursesModel::addElement);
            lessonsModel.clear();
            lessonText.setText("");
        }, ex -> UiUtil.error(this, ex));
    }

    private void loadLessons(Course c) {
        lessonsModel.clear();
        lessonText.setText("");
        if (c == null) return;
        AsyncTask.run(() -> services.courses.lessons(c),
                list -> list.forEach(lessonsModel::addElement), ex -> UiUtil.error(this, ex));
    }

    // ---------------- 3. Тапсырмалар ----------------
    private JPanel buildTasks() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(new JScrollPane(taskTable), BorderLayout.CENTER);

        taskDesc.setEditable(false);
        taskDesc.setBackground(new Color(248, 250, 252));
        taskTable.getSelectionModel().addListSelectionListener(e -> {
            int i = taskTable.getSelectedRow();
            if (e.getValueIsAdjusting() || i < 0 || i >= tasks.size()) return;
            Assignment a = tasks.get(i);
            taskDesc.setText(a.getDescription());
            Submission s = mySubs.get(a.getId());
            answerArea.setText(s == null ? "" : s.getAnswer());
        });

        JButton send = UiUtil.button("Жауап жіберу", new Color(22, 163, 74));
        send.addActionListener(e -> {
            int i = taskTable.getSelectedRow();
            if (i < 0) { UiUtil.info(this, "Тапсырманы таңдаңыз"); return; }
            Assignment a = tasks.get(i);
            String text = answerArea.getText();
            AsyncTask.run(() -> services.assignments.submit(student, a, text),
                    s -> { UiUtil.info(this, "Жауап сәтті жіберілді"); loadTasks(); loadGrades(); },
                    ex -> UiUtil.error(this, ex));
        });

        JPanel bottom = new JPanel(new GridLayout(1, 2, 10, 0));
        bottom.setOpaque(false);
        bottom.add(UiUtil.titled("Тапсырма сипаттамасы", new JScrollPane(taskDesc)));
        JPanel ans = UiUtil.titled("Менің жауабым", new JScrollPane(answerArea));
        ans.add(send, BorderLayout.SOUTH);
        bottom.add(ans);
        bottom.setPreferredSize(new Dimension(100, 200));
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private void loadTasks() {
        AsyncTask.run(() -> {
            List<Assignment> list = services.assignments.forStudent(student);
            Map<Integer, Submission> subs = services.assignments.submissionMap(student);
            return new Object[]{list, subs};
        }, res -> {
            @SuppressWarnings("unchecked") List<Assignment> list = (List<Assignment>) res[0];
            @SuppressWarnings("unchecked") Map<Integer, Submission> subs = (Map<Integer, Submission>) res[1];
            tasks = list;
            mySubs = subs;
            taskModel.setRowCount(0);
            for (Assignment a : list) {
                Submission s = subs.get(a.getId());
                String state = s == null ? (a.isOverdue() ? "Мерзімі өтті" : "Тапсырылмаған")
                        : (s.isGraded() ? "Бағаланды" : "Тексеруде");
                taskModel.addRow(new Object[]{a.getCourseTitle(), a.getTitle(), a.getDeadline(), a.getMaxScore(), state});
            }
        }, ex -> UiUtil.error(this, ex));
    }

    // ---------------- 4. Бағалар ----------------
    private JPanel buildGrades() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(new JScrollPane(gradeTable), BorderLayout.CENTER);
        avgLabel.setFont(UiUtil.FONT_BOLD);
        p.add(avgLabel, BorderLayout.SOUTH);
        return p;
    }

    private void loadGrades() {
        AsyncTask.run(() -> services.assignments.submissionsOfStudent(student), list -> {
            gradeModel.setRowCount(0);
            for (Submission s : list) {
                gradeModel.addRow(new Object[]{s.getCourseTitle(), s.getAssignmentTitle(),
                        s.isGraded() ? s.getScore() + " / " + s.getMaxScore() : "-",
                        letter.convert(s), five.convert(s), s.getFeedback() == null ? "" : s.getFeedback()});
            }
            double avg = services.assignments.averagePercent(list);
            avgLabel.setText(list.stream().anyMatch(Submission::isGraded)
                    ? String.format("Орташа көрсеткіш: %.1f%%", avg) : "Орташа көрсеткіш: әлі бағаланған жұмыс жоқ");
        }, ex -> UiUtil.error(this, ex));
    }
}
