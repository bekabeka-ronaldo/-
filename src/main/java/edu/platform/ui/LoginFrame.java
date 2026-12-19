package edu.platform.ui;

import edu.platform.model.Role;
import edu.platform.model.User;
import edu.platform.service.Services;
import edu.platform.util.AsyncTask;
import javax.swing.*;
import java.awt.*;

/** Кіру және тіркелу терезесі. */
public class LoginFrame extends JFrame {
    private final Services services;

    private final JTextField loginEmail = new JTextField(22);
    private final JPasswordField loginPass = new JPasswordField(22);

    private final JTextField regName = new JTextField(22);
    private final JTextField regEmail = new JTextField(22);
    private final JPasswordField regPass = new JPasswordField(22);
    private final JComboBox<Role> regRole = new JComboBox<>(Role.values());
    private final JTextField regExtra = new JTextField(22);
    private final JLabel extraLabel = new JLabel("Топ:");

    public LoginFrame(Services services) {
        super("EduPlatform - Білім беру платформасы");
        this.services = services;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 560);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiUtil.BG);
        setLayout(new BorderLayout());

        add(UiUtil.header("EduPlatform", "Студенттер мен оқытушыларға арналған білім беру платформасы"), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Кіру", buildLogin());
        tabs.addTab("Тіркелу", buildRegister());
        add(tabs, BorderLayout.CENTER);

        JLabel hint = new JLabel("<html><center>Демо: dana@edu.kz / student123 &nbsp;|&nbsp; aigul@edu.kz / teacher123</center></html>", SwingConstants.CENTER);
        hint.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        hint.setForeground(Color.GRAY);
        add(hint, BorderLayout.SOUTH);
    }

    private JPanel form(Object[][] rows, JButton action) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 12, 8, 12);
        g.anchor = GridBagConstraints.WEST;
        int y = 0;
        for (Object[] r : rows) {
            g.gridx = 0; g.gridy = y; g.fill = GridBagConstraints.NONE;
            p.add((Component) r[0], g);
            g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL;
            p.add((Component) r[1], g);
            y++;
        }
        g.gridx = 0; g.gridy = y; g.gridwidth = 2; g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(20, 12, 8, 12);
        p.add(action, g);
        return p;
    }

    private JPanel buildLogin() {
        JButton btn = UiUtil.button("Кіру");
        btn.addActionListener(e -> doLogin());
        loginPass.addActionListener(e -> doLogin());
        return form(new Object[][]{
                {new JLabel("Email:"), loginEmail},
                {new JLabel("Құпиясөз:"), loginPass}}, btn);
    }

    private JPanel buildRegister() {
        regRole.addActionListener(e ->
                extraLabel.setText(regRole.getSelectedItem() == Role.STUDENT ? "Топ:" : "Кафедра:"));
        regRole.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, v instanceof Role r ? r.getTitle() : v, i, s, f);
            }
        });
        JButton btn = UiUtil.button("Тіркелу", new Color(22, 163, 74));
        btn.addActionListener(e -> doRegister());
        return form(new Object[][]{
                {new JLabel("Аты-жөні:"), regName},
                {new JLabel("Email:"), regEmail},
                {new JLabel("Құпиясөз:"), regPass},
                {new JLabel("Рөл:"), regRole},
                {extraLabel, regExtra}}, btn);
    }

    private void doLogin() {
        String email = loginEmail.getText();
        String pass = new String(loginPass.getPassword());
        AsyncTask.run(() -> services.auth.login(email, pass), this::openMain, ex -> UiUtil.error(this, ex));
    }

    private void doRegister() {
        String name = regName.getText(), email = regEmail.getText();
        String pass = new String(regPass.getPassword()), extra = regExtra.getText();
        Role role = (Role) regRole.getSelectedItem();
        AsyncTask.run(() -> services.auth.register(name, email, pass, role, extra),
                user -> { UiUtil.info(this, "Тіркелу сәтті аяқталды!"); openMain(user); },
                ex -> UiUtil.error(this, ex));
    }

    private void openMain(User user) {
        dispose();
        JFrame next = user.getRole() == Role.STUDENT
                ? new StudentFrame(services, user) : new TeacherFrame(services, user);
        next.setVisible(true);
    }
}
