package edu.platform.ui;

import edu.platform.model.*;
import edu.platform.service.Services;
import edu.platform.util.AsyncTask;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Оқытушының жұмыс терезесі. */
public class TeacherFrame extends JFrame {
    private final Services services;
    private final User teacher;

    // 1. Курстар
    private final DefaultTableModel courseModel = UiUtil.model("Курс", "Сипаттама", "Студент саны");
    private final JTable courseTable = UiUtil.table(courseModel);
    private List<Course> courses = new ArrayList<>();
    private final DefaultListModel<Lesson> lessonModel = new DefaultListModel<>();
    private final JList<Lesson> lessonList = new JList<>(lessonModel);
    private final DefaultListModel<User> studentModel = new DefaultListModel<>();
    private final JTextArea lessonText = UiUtil.textArea(6);

    // 2. Тапсырмалар
    private final DefaultTableModel taskModel = UiUtil.model("Курс", "Тапсырма", "Мерзімі", "Макс. балл");
    private final JTable taskTable = UiUtil.table(taskModel);
    private List<Assignment> tasks = new ArrayList<>();
    private final JComboBox<Course> courseCombo = new JComboBox<>();
    private final JTextField taskTitle = new JTextField(18);
    private final JTextField taskDeadline = new JTextField(LocalDate.now().plusDays(7).toString(), 10);
    private final JSpinner taskMax = new JSpinner(new SpinnerNumberModel(100, 1, 100, 1));
    private final JTextArea taskDesc = UiUtil.textArea(3);

    // 3. Бағалау
    private final DefaultTableModel subModel = UiUtil.model("Студент", "Курс", "Тапсырма", "Жіберілген уақыты", "Балл");
    private final JTable subTable = UiUtil.table(subModel);
    private List<Submission> subs = new ArrayList<>();
    private final JTextArea answerView = UiUtil.textArea(5);
    private final JSpinner scoreSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1));
    private final JTextField feedbackField = new JTextField(24);

    public TeacherFrame(Services services, User teacher) {
        super("EduPlatform - Оқытушы: " + teacher.getFullName());
        this.services = services;
        this.teacher = teacher;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiUtil.BG);

        JButton logout = UiUtil.button("Шығу", UiUtil.PRIMARY_DARK);
        logout.addActionListener(e -> { dispose(); new LoginFrame(services).setVisible(true); });
        add(UiUtil.header("Оқытушы кабинеті", teacher.getFullName() + "  |  " + teacher.getExtraInfo(), logout), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Курстарым", buildCourses());
        tabs.addTab("Тапсырмалар", buildTasks());
        tabs.addTab("Жауаптарды бағалау", buildGrading());
        add(tabs, BorderLayout.CENTER);
        refreshAll();
    }

    private void refreshAll() { loadCourses(); loadTasks(); loadSubmissions(); }

    private Course selectedCourse() {
        int i = courseTable.getSelectedRow();
        return i < 0 || i >= courses.size() ? null : courses.get(i);
    }

    // ---------------- 1. Курстар ----------------
    private JPanel buildCourses() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton add = UiUtil.button("Жаңа курс", new Color(22, 163, 74));
        JButton edit = UiUtil.button("Өзгерту");
        JButton del = UiUtil.button("Курсты жою", UiUtil.DANGER);
        add.addActionListener(e -> courseDialog(null));
        edit.addActionListener(e -> {
            Course c = selectedCourse();
            if (c == null) UiUtil.info(this, "Курсты таңдаңыз"); else courseDialog(c);
        });
        del.addActionListener(e -> {
            Course c = selectedCourse();
            if (c == null) { UiUtil.info(this, "Курсты таңдаңыз"); return; }
            if (!UiUtil.confirm(this, "«" + c.getTitle() + "» курсы мен оған қатысты барлық сабақ, тапсырма жойылады. Жалғастырасыз ба?")) return;
            AsyncTask.run(() -> { services.courses.deleteCourse(teacher, c); return c; },
                    ok -> refreshAll(), ex -> UiUtil.error(this, ex));
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setOpaque(false);
        buttons.add(add); buttons.add(edit); buttons.add(del);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(new JScrollPane(courseTable), BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        courseTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadCourseDetails(selectedCourse());
        });

        // төменгі бөлік: сабақтар және студенттер
        lessonText.setEditable(false);
        lessonList.addListSelectionListener(e -> {
            Lesson l = lessonList.getSelectedValue();
            lessonText.setText(l == null ? "" : l.getContent());
        });
        JButton addLesson = UiUtil.button("Сабақ қосу");
        JButton delLesson = UiUtil.button("Сабақты жою", UiUtil.DANGER);
        addLesson.addActionListener(e -> lessonDialog());
        delLesson.addActionListener(e -> {
            Course c = selectedCourse(); Lesson l = lessonList.getSelectedValue();
            if (c == null || l == null) { UiUtil.info(this, "Сабақты таңдаңыз"); return; }
            AsyncTask.run(() -> { services.courses.deleteLesson(teacher, c, l); return c; },
                    ok -> loadCourseDetails(c), ex -> UiUtil.error(this, ex));
        });
        JPanel lessonButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lessonButtons.setOpaque(false);
        lessonButtons.add(addLesson); lessonButtons.add(delLesson);
        JPanel lessonsPanel = UiUtil.titled("Сабақтар", new JScrollPane(lessonList));
        lessonsPanel.add(lessonButtons, BorderLayout.SOUTH);

        JList<User> studentList = new JList<>(studentModel);
        JPanel bottom = new JPanel(new GridLayout(1, 3, 10, 0));
        bottom.setOpaque(false);
        bottom.add(lessonsPanel);
        bottom.add(UiUtil.titled("Сабақ мазмұны", new JScrollPane(lessonText)));
        bottom.add(UiUtil.titled("Жазылған студенттер", new JScrollPane(studentList)));
        bottom.setPreferredSize(new Dimension(100, 250));

        p.add(top, BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private void courseDialog(Course existing) {
        JTextField title = new JTextField(existing == null ? "" : existing.getTitle(), 25);
        JTextArea desc = UiUtil.textArea(4);
        desc.setText(existing == null ? "" : existing.getDescription());
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(new JLabel("Курс атауы:"), BorderLayout.NORTH);
        JPanel mid = new JPanel(new BorderLayout(6, 6));
        mid.add(title, BorderLayout.NORTH);
        mid.add(new JScrollPane(desc), BorderLayout.CENTER);
        panel.add(mid, BorderLayout.CENTER);
        int r = JOptionPane.showConfirmDialog(this, panel, existing == null ? "Жаңа курс" : "Курсты өзгерту",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        String t = title.getText(), d = desc.getText();
        AsyncTask.run(() -> {
            if (existing == null) return services.courses.createCourse(teacher, t, d);
            services.courses.updateCourse(teacher, existing, t, d);
            return existing;
        }, ok -> refreshAll(), ex -> UiUtil.error(this, ex));
    }

    private void lessonDialog() {
        Course c = selectedCourse();
        if (c == null) { UiUtil.info(this, "Алдымен курсты таңдаңыз"); return; }
        JTextField title = new JTextField(25);
        JTextArea content = UiUtil.textArea(6);
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(content), BorderLayout.CENTER);
        int r = JOptionPane.showConfirmDialog(this, panel, "Жаңа сабақ (тақырып / мазмұн)",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        String t = title.getText(), ct = content.getText();
        AsyncTask.run(() -> services.courses.addLesson(teacher, c, t, ct),
                ok -> loadCourseDetails(c), ex -> UiUtil.error(this, ex));
    }

    private void loadCourses() {
        AsyncTask.run(() -> {
            List<Course> list = services.courses.coursesOfTeacher(teacher);
            List<Integer> counts = new ArrayList<>();
            for (Course c : list) counts.add(services.courses.studentCount(c));
            return new Object[]{list, counts};
        }, res -> {
            @SuppressWarnings("unchecked") List<Course> list = (List<Course>) res[0];
            @SuppressWarnings("unchecked") List<Integer> counts = (List<Integer>) res[1];
            courses = list;
            courseModel.setRowCount(0);
            for (int i = 0; i < list.size(); i++)
                courseModel.addRow(new Object[]{list.get(i).getTitle(), list.get(i).getDescription(), counts.get(i)});
            courseCombo.removeAllItems();
            list.forEach(courseCombo::addItem);
            lessonModel.clear();
            studentModel.clear();
            lessonText.setText("");
        }, ex -> UiUtil.error(this, ex));
    }

    private void loadCourseDetails(Course c) {
        lessonModel.clear();
        studentModel.clear();
        lessonText.setText("");
        if (c == null) return;
        AsyncTask.run(() -> new Object[]{services.courses.lessons(c), services.courses.studentsOf(c)}, res -> {
            @SuppressWarnings("unchecked") List<Lesson> ls = (List<Lesson>) res[0];
            @SuppressWarnings("unchecked") List<User> us = (List<User>) res[1];
            ls.forEach(lessonModel::addElement);
            us.forEach(studentModel::addElement);
        }, ex -> UiUtil.error(this, ex));
    }

    // ---------------- 2. Тапсырмалар ----------------
    private JPanel buildTasks() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(new JScrollPane(taskTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Курс:"), g);
        g.gridx = 1; form.add(courseCombo, g);
        g.gridx = 2; form.add(new JLabel("Атауы:"), g);
        g.gridx = 3; form.add(taskTitle, g);
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Мерзімі (жжжж-аа-кк):"), g);
        g.gridx = 1; form.add(taskDeadline, g);
        g.gridx = 2; form.add(new JLabel("Макс. балл:"), g);
        g.gridx = 3; form.add(taskMax, g);
        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Сипаттама:"), g);
        g.gridx = 1; g.gridwidth = 3; g.fill = GridBagConstraints.HORIZONTAL;
        form.add(new JScrollPane(taskDesc), g);

        JButton add = UiUtil.button("Тапсырма қосу", new Color(22, 163, 74));
        JButton del = UiUtil.button("Таңдалғанды жою", UiUtil.DANGER);
        add.addActionListener(e -> addTask());
        del.addActionListener(e -> {
            int i = taskTable.getSelectedRow();
            if (i < 0) { UiUtil.info(this, "Тапсырманы таңдаңыз"); return; }
            Assignment a = tasks.get(i);
            if (!UiUtil.confirm(this, "«" + a.getTitle() + "» тапсырмасын жоясыз ба?")) return;
            AsyncTask.run(() -> { services.assignments.delete(teacher, a); return a; },
                    ok -> refreshAll(), ex -> UiUtil.error(this, ex));
        });
        g.gridx = 0; g.gridy = 3; g.gridwidth = 4; g.fill = GridBagConstraints.NONE;
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btns.setOpaque(false);
        btns.add(add); btns.add(del);
        form.add(btns, g);

        p.add(UiUtil.titled("Жаңа тапсырма", form), BorderLayout.SOUTH);
        return p;
    }

    private void addTask() {
        Course c = (Course) courseCombo.getSelectedItem();
        if (c == null) { UiUtil.info(this, "Алдымен курс жасаңыз"); return; }
        LocalDate deadline;
        try {
            deadline = LocalDate.parse(taskDeadline.getText().trim(), DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException ex) {
            UiUtil.error(this, new Exception("Мерзімі жжжж-аа-кк пішімінде болуы керек (мысалы, 2026-12-31)"));
            return;
        }
        String title = taskTitle.getText(), desc = taskDesc.getText();
        int max = (Integer) taskMax.getValue();
        AsyncTask.run(() -> services.assignments.create(teacher, c, title, desc, deadline, max),
                ok -> { taskTitle.setText(""); taskDesc.setText(""); refreshAll(); },
                ex -> UiUtil.error(this, ex));
    }

    private void loadTasks() {
        AsyncTask.run(() -> services.assignments.forTeacher(teacher), list -> {
            tasks = list;
            taskModel.setRowCount(0);
            for (Assignment a : list)
                taskModel.addRow(new Object[]{a.getCourseTitle(), a.getTitle(), a.getDeadline(), a.getMaxScore()});
        }, ex -> UiUtil.error(this, ex));
    }

    // ---------------- 3. Бағалау ----------------
    private JPanel buildGrading() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(new JScrollPane(subTable), BorderLayout.CENTER);

        answerView.setEditable(false);
        subTable.getSelectionModel().addListSelectionListener(e -> {
            int i = subTable.getSelectedRow();
            if (e.getValueIsAdjusting() || i < 0 || i >= subs.size()) return;
            Submission s = subs.get(i);
            answerView.setText(s.getAnswer());
            scoreSpinner.setModel(new SpinnerNumberModel(s.getScore(), 0, s.getMaxScore(), 1));
            feedbackField.setText(s.getFeedback() == null ? "" : s.getFeedback());
        });

        JButton grade = UiUtil.button("Бағалау", new Color(22, 163, 74));
        grade.addActionListener(e -> {
            int i = subTable.getSelectedRow();
            if (i < 0) { UiUtil.info(this, "Жауапты таңдаңыз"); return; }
            Submission s = subs.get(i);
            int score = (Integer) scoreSpinner.getValue();
            String fb = feedbackField.getText();
            AsyncTask.run(() -> { services.assignments.grade(teacher, s, score, fb); return s; },
                    ok -> { UiUtil.info(this, "Баға сақталды"); loadSubmissions(); },
                    ex -> UiUtil.error(this, ex));
        });

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.setOpaque(false);
        controls.add(new JLabel("Балл:")); controls.add(scoreSpinner);
        controls.add(new JLabel("Пікір:")); controls.add(feedbackField);
        controls.add(grade);

        JPanel bottom = UiUtil.titled("Студент жауабы", new JScrollPane(answerView));
        bottom.add(controls, BorderLayout.SOUTH);
        bottom.setPreferredSize(new Dimension(100, 230));
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private void loadSubmissions() {
        AsyncTask.run(() -> services.assignments.submissionsForTeacher(teacher), list -> {
            subs = list;
            subModel.setRowCount(0);
            for (Submission s : list)
                subModel.addRow(new Object[]{s.getStudentName(), s.getCourseTitle(), s.getAssignmentTitle(),
                        s.getSubmittedAt() == null ? "" : s.getSubmittedAt().toString().replace('T', ' ').substring(0, 16),
                        s.isGraded() ? s.getScore() + " / " + s.getMaxScore() : "Күтуде"});
            answerView.setText("");
        }, ex -> UiUtil.error(this, ex));
    }
}
