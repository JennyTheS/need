package com.jcorp.jlauncher;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.Arrays;
import java.util.Comparator;
import java.util.prefs.Preferences;

public class Main extends JFrame {
    private final Color BG = new Color(10, 15, 29);
    private final Color PANEL = new Color(18, 27, 47);
    private final Color CARD = new Color(23, 34, 57);
    private final Color TEXT = new Color(235, 241, 255);
    private final Color MUTED = new Color(139, 154, 183);
    private final Color ACCENT = new Color(105, 125, 255);

    private JPanel content;
    private JPanel navPanel;

    private final File backgroundsDirectory =
            new File("assets/images/backgrounds");

    private final Preferences appearancePrefs =
            Preferences.userNodeForPackage(Main.class).node("appearance");

    private String selectedBackground =
            appearancePrefs.get("background", "fon1.png");

    private BufferedImage backgroundImage;

    private final AccountClient accountClient = new AccountClient();
    private final Preferences accountPrefs =
            Preferences.userNodeForPackage(Main.class);
    private String sessionToken = accountPrefs.get("sessionToken", "");
    private JPanel accountBody;
    private boolean registerMode = false;
    private String currentPage = "Головна";
    private String gamePath = System.getProperty("user.home")
            + "\\AppData\\Roaming\\JLaunchergames\\";

    private final String[] pageNames = {
            "Головна", "Магазин", "Акаунти", "Преміум", "Налаштування"
    };

    private final String[] pageIcons = {
            "home", "store", "user", "crown", "settings"
    };

    public Main() {
        setTitle("JLauncher");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
        setUndecorated(false);
        loadSelectedBackground();

        BackgroundPanel root = new BackgroundPanel();
        root.setBackground(BG);
        setContentPane(root);

        createSidebar(root);

        content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(28, 34, 28, 34));
        root.add(content, BorderLayout.CENTER);

        showPage("Головна");
    }

    private void createSidebar(JPanel root) {
        navPanel = new JPanel();
        navPanel.setPreferredSize(new Dimension(235, 0));
        navPanel.setBackground(new Color(13, 20, 37));
        navPanel.setBorder(new EmptyBorder(27, 16, 20, 16));
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));

        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logo.setOpaque(false);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logoIcon = new JLabel("⬡");
        logoIcon.setForeground(new Color(133, 151, 255));
        logoIcon.setFont(new Font("Segoe UI Symbol", Font.BOLD, 32));

        JLabel logoText = new JLabel("JLauncher");
        logoText.setForeground(TEXT);
        logoText.setFont(new Font("Segoe UI", Font.BOLD, 21));

        logo.add(logoIcon);
        logo.add(logoText);
        navPanel.add(logo);
        navPanel.add(Box.createVerticalStrut(42));

        JLabel section = new JLabel("МЕНЮ");
        section.setForeground(new Color(105, 121, 153));
        section.setFont(new Font("Segoe UI", Font.BOLD, 10));
        section.setBorder(new EmptyBorder(0, 12, 12, 0));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        navPanel.add(section);

        for (int i = 0; i < pageNames.length; i++) {
            final String name = pageNames[i];
            final String icon = pageIcons[i];
            JButton button = createNavButton(name, icon);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            navPanel.add(button);
            navPanel.add(Box.createVerticalStrut(7));
        }

        navPanel.add(Box.createVerticalGlue());

        JLabel version = new JLabel("JLauncher  •  0.1.0");
        version.setForeground(new Color(91, 106, 136));
        version.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        version.setBorder(new EmptyBorder(0, 10, 0, 0));
        navPanel.add(version);

        root.add(navPanel, BorderLayout.WEST);
    }

    private JButton createNavButton(String name, String icon) {
        NavButton button = new NavButton(name, icon);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 47));
        button.setPreferredSize(new Dimension(200, 47));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> showPage(name));
        return button;
    }

    private void showPage(String page) {
        if (page.equals(currentPage)) {
            return;
        }
        if (page.equals("Магазин") ||
            page.equals("Преміум")) {
            showConnectionError();
        }

        currentPage = page;

        for (Component component : navPanel.getComponents()) {
            if (component instanceof NavButton) {
                NavButton button = (NavButton) component;
                button.setActive(button.getText().equals(page));
            }
        }

        JPanel next = new JPanel(new BorderLayout());
        next.setOpaque(false);

        switch (page) {
            case "Головна" -> buildHome(next);
            case "Магазин" -> buildStore(next);
            case "Акаунти" -> buildAccounts(next);
            case "Преміум" -> buildEmpty(next);
            case "Налаштування" -> buildSettings(next);
        }

        content.removeAll();
        content.add(next, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();


    }

    private void buildHome(JPanel page) {
        page.add(header("Головна", "Твої ігри та встановлені версії"), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(Box.createVerticalStrut(25));

        RoundedPanel empty = new RoundedPanel(CARD, 22);
        empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
        empty.setBorder(new EmptyBorder(35, 30, 35, 30));
        empty.setAlignmentX(Component.LEFT_ALIGNMENT);
        empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        JLabel icon = new JLabel("▣");
        icon.setForeground(new Color(126, 145, 255));
        icon.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 48));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Тут поки немає ігор");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 21));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel desc = new JLabel("Встановлені ігри з'являтимуться на цій сторінці");
        desc.setForeground(MUTED);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        empty.add(icon);
        empty.add(Box.createVerticalStrut(14));
        empty.add(title);
        empty.add(Box.createVerticalStrut(9));
        empty.add(desc);

        body.add(empty);
        page.add(body, BorderLayout.CENTER);
    }

    private void buildStore(JPanel page) {
        page.add(header("Магазин", "Знаходь ігри для своєї бібліотеки"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 22));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(28, 0, 0, 0));

        JPanel searchRow = new JPanel(new BorderLayout(12, 0));
        searchRow.setOpaque(false);

        JTextField search = new JTextField();
        search.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        search.setForeground(TEXT);
        search.setCaretColor(TEXT);
        search.setBackground(CARD);
        search.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 61, 91), 1, true),
                new EmptyBorder(13, 15, 13, 15)
        ));
        search.setToolTipText("Введи назву гри");

        JButton searchButton = modernButton("Шукати");
        searchButton.addActionListener(e -> {
            if (!search.getText().trim().isEmpty()) {
                showConnectionError();
            }
        });
        search.addActionListener(e -> {
            if (!search.getText().trim().isEmpty()) {
                showConnectionError();
            }
        });

        searchRow.add(search, BorderLayout.CENTER);
        searchRow.add(searchButton, BorderLayout.EAST);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);

        JLabel sortLabel = new JLabel("Сортування:");
        sortLabel.setForeground(MUTED);
        sortLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JComboBox<String> sort = new JComboBox<>(new String[]{
                "За популярністю", "За назвою", "Спочатку нові"
        });
        styleCombo(sort);

        filters.add(sortLabel);
        filters.add(sort);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(searchRow);
        top.add(Box.createVerticalStrut(18));
        top.add(filters);

        body.add(top, BorderLayout.NORTH);
        page.add(body, BorderLayout.CENTER);
    }


    // ================= ACCOUNT SYSTEM =================

    private void buildAccounts(JPanel page) {
        page.add(header("Акаунти", "Твій обліковий запис J-Corp"),
                BorderLayout.NORTH);

        accountBody = new JPanel();
        accountBody.setOpaque(false);
        accountBody.setLayout(new BoxLayout(accountBody, BoxLayout.Y_AXIS));
        accountBody.setBorder(new EmptyBorder(28, 0, 0, 0));

        page.add(accountBody, BorderLayout.CENTER);

        if (sessionToken == null || sessionToken.isBlank()) {
            showAuthForm();
        } else {
            showAccountLoading();
            loadProfile();
        }
    }

    private void showAccountLoading() {
        accountBody.removeAll();

        JLabel loading = new JLabel("Завантаження профілю...");
        loading.setForeground(MUTED);
        loading.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loading.setAlignmentX(Component.LEFT_ALIGNMENT);

        accountBody.add(loading);
        accountBody.revalidate();
        accountBody.repaint();
    }

    private JTextField accountTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBackground(new Color(14, 22, 39));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 61, 91)),
                new EmptyBorder(12, 13, 12, 13)
        ));
        field.setToolTipText(placeholder);
        return field;
    }

    private JPasswordField accountPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBackground(new Color(14, 22, 39));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 61, 91)),
                new EmptyBorder(12, 13, 12, 13)
        ));
        return field;
    }

    private JLabel accountLabel(String value) {
        JLabel label = new JLabel(value);
        label.setForeground(MUTED);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void showAuthForm() {
        if (accountBody == null) return;

        accountBody.removeAll();

        RoundedPanel card = new RoundedPanel(CARD, 20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(25, 27, 25, 27));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(520, 650));

        JLabel title = new JLabel(
                registerMode ? "Створення акаунта" : "Вхід в акаунт");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 21));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel(
                registerMode
                        ? "Зареєструйся в системі J-Corp"
                        : "Увійди до свого облікового запису");
        description.setForeground(MUTED);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(7));
        card.add(description);
        card.add(Box.createVerticalStrut(25));

        JTextField username = null;
        JTextField email = null;

        if (registerMode) {
            card.add(accountLabel("Ім'я користувача"));
            card.add(Box.createVerticalStrut(7));
            username = accountTextField("Username");
            username.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            card.add(username);
            card.add(Box.createVerticalStrut(17));

            card.add(accountLabel("Електронна пошта"));
            card.add(Box.createVerticalStrut(7));
            email = accountTextField("Email");
            email.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            card.add(email);
            card.add(Box.createVerticalStrut(17));
        }

        card.add(accountLabel(registerMode ? "Пароль" : "Логін або пошта"));
        card.add(Box.createVerticalStrut(7));

        JTextField login = registerMode
                ? null : accountTextField("Логін або електронна пошта");

        if (login != null) {
            login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            card.add(login);
            card.add(Box.createVerticalStrut(17));
        }

        JPasswordField password = accountPasswordField();
        password.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        if (registerMode) {
            card.add(password);
        } else {
            card.add(password);
        }

        card.add(Box.createVerticalStrut(20));

        JLabel status = new JLabel(" ");
        status.setForeground(new Color(255, 130, 130));
        status.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        status.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton submit = modernButton(
                registerMode ? "Зареєструватися" : "Увійти");
        submit.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton toggle = new JButton(
                registerMode
                        ? "Вже маєш акаунт? Увійти"
                        : "Ще немає акаунта? Зареєструватися");
        toggle.setForeground(new Color(155, 171, 255));
        toggle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        toggle.setBorderPainted(false);
        toggle.setContentAreaFilled(false);
        toggle.setFocusPainted(false);
        toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField finalUsername = username;
        JTextField finalEmail = email;

        submit.addActionListener(e -> {
            String pass = new String(password.getPassword());

            if (registerMode) {
                if (finalUsername.getText().trim().isEmpty()
                        || finalEmail.getText().trim().isEmpty()
                        || pass.isEmpty()) {
                    status.setText("Заповни всі поля.");
                    return;
                }
            } else {
                if (login.getText().trim().isEmpty() || pass.isEmpty()) {
                    status.setText("Введи логін та пароль.");
                    return;
                }
            }

            submit.setEnabled(false);
            toggle.setEnabled(false);
            status.setForeground(MUTED);
            status.setText("З'єднання із сервером...");

            SwingWorker<java.util.Map<String, String>, Void> worker =
                    new SwingWorker<>() {
                protected java.util.Map<String, String> doInBackground()
                        throws Exception {
                    if (registerMode) {
                        return accountClient.register(
                                finalUsername.getText().trim(),
                                finalEmail.getText().trim(),
                                pass
                        );
                    }

                    return accountClient.login(
                            login.getText().trim(), pass);
                }

                protected void done() {
                    submit.setEnabled(true);
                    toggle.setEnabled(true);

                    try {
                        java.util.Map<String, String> result = get();
                        String token = result.get("token");

                        if (token == null || token.isBlank()) {
                            status.setForeground(new Color(255, 130, 130));
                            status.setText("Сервер не повернув токен.");
                            return;
                        }

                        sessionToken = token;
                        accountPrefs.put("sessionToken", token);
                        showAccountLoading();
                        loadProfile();

                    } catch (Exception ex) {
                        status.setForeground(new Color(255, 130, 130));
                        String message = ex.getCause() != null
                                ? ex.getCause().getMessage()
                                : ex.getMessage();
                        status.setText(message == null
                                ? "Не вдалося виконати запит."
                                : message);
                    }
                }
            };

            worker.execute();
        });

        toggle.addActionListener(e -> {
            registerMode = !registerMode;
            showAuthForm();
        });

        card.add(status);
        card.add(submit);
        card.add(Box.createVerticalStrut(12));
        card.add(toggle);

        accountBody.add(card);
        accountBody.revalidate();
        accountBody.repaint();
    }

    private void loadProfile() {
        SwingWorker<java.util.Map<String, String>, Void> worker =
                new SwingWorker<>() {
            protected java.util.Map<String, String> doInBackground()
                    throws Exception {
                return accountClient.me(sessionToken);
            }

            protected void done() {
                try {
                    java.util.Map<String, String> profile = get();
                    showProfile(profile);
                } catch (Exception ex) {
                    sessionToken = "";
                    accountPrefs.remove("sessionToken");
                    showAuthForm();
                }
            }
        };

        worker.execute();
    }

    private void showProfile(java.util.Map<String, String> profile) {
        accountBody.removeAll();

        RoundedPanel card = new RoundedPanel(CARD, 20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(27, 28, 27, 28));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(520, 360));

        JLabel avatar = new JLabel("◉");
        avatar.setForeground(new Color(133, 151, 255));
        avatar.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 48));
        avatar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel(
                profile.getOrDefault("username", "Користувач"));
        heading.setForeground(TEXT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 23));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel email = new JLabel(
                profile.getOrDefault("email", ""));
        email.setForeground(MUTED);
        email.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        email.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel state = new JLabel("●  Ви увійшли в акаунт J-Corp");
        state.setForeground(new Color(100, 210, 145));
        state.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        state.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton logout = modernButton("Вийти з акаунта");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);

        logout.addActionListener(e -> {
            logout.setEnabled(false);

            SwingWorker<java.util.Map<String, String>, Void> worker =
                    new SwingWorker<>() {
                protected java.util.Map<String, String> doInBackground()
                        throws Exception {
                    return accountClient.logout(sessionToken);
                }

                protected void done() {
                    sessionToken = "";
                    accountPrefs.remove("sessionToken");
                    registerMode = false;
                    showAuthForm();
                }
            };

            worker.execute();
        });

        card.add(avatar);
        card.add(Box.createVerticalStrut(12));
        card.add(heading);
        card.add(Box.createVerticalStrut(5));
        card.add(email);
        card.add(Box.createVerticalStrut(22));
        card.add(state);
        card.add(Box.createVerticalStrut(25));
        card.add(logout);

        accountBody.add(card);
        accountBody.revalidate();
        accountBody.repaint();
    }

    // ================= END ACCOUNT SYSTEM =================

    private void buildEmpty(JPanel page) {
        // Акаунти та Преміум поки залишаються порожніми.
    }

    private void buildSettings(JPanel page) {
        page.add(header("Налаштування", "Налаштуй JLauncher під себе"), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(24, 0, 0, 0));

        RoundedPanel appearance = settingsCard("Зовнішній вигляд",
                "Персоналізація інтерфейсу лаунчера");
        JPanel appearanceContent = new JPanel(new GridLayout(0, 1, 0, 13));
        appearanceContent.setOpaque(false);

        appearanceContent.add(settingRow("Тема", "Вибери оформлення інтерфейсу",
                createThemeSelector()));
        appearanceContent.add(settingRow("Мова", "Мова інтерфейсу",
                createLanguageSelector()));

        appearanceContent.add(settingRow("Фон", "Вибери фонове зображення",
                createBackgroundControls()));
        appearance.add(appearanceContent, BorderLayout.CENTER);

        RoundedPanel storage = settingsCard("Сховище",
                "Місце, де зберігатимуться встановлені ігри");

        JPanel pathRow = new JPanel(new BorderLayout(10, 0));
        pathRow.setOpaque(false);

        JTextField pathField = new JTextField(gamePath);
        pathField.setForeground(TEXT);
        pathField.setCaretColor(TEXT);
        pathField.setBackground(new Color(14, 22, 39));
        pathField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pathField.setBorder(new EmptyBorder(12, 12, 12, 12));

        JButton browse = modernButton("Огляд");
        browse.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            chooser.setDialogTitle("Вибери папку для ігор");
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                pathField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        pathRow.add(pathField, BorderLayout.CENTER);
        pathRow.add(browse, BorderLayout.EAST);
        storage.add(pathRow, BorderLayout.CENTER);

        JButton save = modernButton("Зберегти налаштування");
        save.setAlignmentX(Component.LEFT_ALIGNMENT);
        save.addActionListener(e -> {
            gamePath = pathField.getText().trim();
            JOptionPane.showMessageDialog(this,
                    "Налаштування збережено.",
                    "JLauncher",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        body.add(appearance);
        body.add(Box.createVerticalStrut(18));
        body.add(storage);
        body.add(Box.createVerticalStrut(18));
        body.add(save);

        page.add(body, BorderLayout.CENTER);
    }

    private JPanel header(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel(title);
        heading.setForeground(TEXT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 29));

        JLabel sub = new JLabel(subtitle);
        sub.setForeground(MUTED);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        panel.add(heading);
        panel.add(Box.createVerticalStrut(6));
        panel.add(sub);
        return panel;
    }

    private RoundedPanel settingsCard(String title, String subtitle) {
        RoundedPanel card = new RoundedPanel(CARD, 18);
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel(title);
        heading.setForeground(TEXT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JLabel desc = new JLabel(subtitle);
        desc.setForeground(MUTED);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        labels.add(heading);
        labels.add(Box.createVerticalStrut(4));
        labels.add(desc);
        card.add(labels, BorderLayout.NORTH);
        return card;
    }

    private JPanel settingRow(String title, String subtitle, JComponent control) {
        JPanel row = new JPanel(new BorderLayout(15, 0));
        row.setOpaque(false);

        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(title);
        name.setForeground(TEXT);
        name.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JLabel desc = new JLabel(subtitle);
        desc.setForeground(MUTED);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        labels.add(name);
        labels.add(Box.createVerticalStrut(3));
        labels.add(desc);

        row.add(labels, BorderLayout.CENTER);
        row.add(control, BorderLayout.EAST);
        return row;
    }

    private JComboBox<String> createThemeSelector() {
        JComboBox<String> combo = new JComboBox<>(new String[]{
                "Темна", "Світла", "Системна"
        });
        styleCombo(combo);
        return combo;
    }

    private JComboBox<String> createLanguageSelector() {
        JComboBox<String> combo = new JComboBox<>(new String[]{
                "Українська", "English"
        });
        styleCombo(combo);
        return combo;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setBackground(new Color(31, 44, 69));
        combo.setForeground(TEXT);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setFocusable(false);
    }

    private JButton modernButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(Color.WHITE);
        button.setBackground(ACCENT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 20, 12, 20));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(126, 143, 255));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(ACCENT);
            }
        });
        return button;
    }

    // ================= BACKGROUND SYSTEM =================

    private void loadSelectedBackground() {
        backgroundsDirectory.mkdirs();

        File selected = new File(backgroundsDirectory, selectedBackground);

        if (!selected.isFile() || !isSupportedImage(selected)) {
            File defaultFile = new File(backgroundsDirectory, "fon1.png");

            if (defaultFile.isFile()) {
                selected = defaultFile;
            } else {
                File[] files = getBackgroundFiles();
                selected = files.length > 0 ? files[0] : null;
            }
        }

        if (selected != null) {
            applyBackground(selected);
        } else {
            backgroundImage = null;
        }
    }

    private File[] getBackgroundFiles() {
        backgroundsDirectory.mkdirs();

        File[] files = backgroundsDirectory.listFiles(
                file -> file.isFile() && isSupportedImage(file)
        );

        if (files == null) return new File[0];

        Arrays.sort(files, Comparator.comparing(File::getName));
        return files;
    }

    private boolean isSupportedImage(File file) {
        String name = file.getName().toLowerCase();

        return name.endsWith(".png")
                || name.endsWith(".jpg")
                || name.endsWith(".jpeg");
    }

    private void applyBackground(File file) {
        try {
            BufferedImage loaded = ImageIO.read(file);

            if (loaded == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Не вдалося прочитати це зображення.",
                        "JLauncher",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            backgroundImage = loaded;
            selectedBackground = file.getName();

            appearancePrefs.put("background", selectedBackground);

            repaint();

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Помилка завантаження фону: " + ex.getMessage(),
                    "JLauncher",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JPanel createBackgroundControls() {
        JPanel controls = new JPanel(new BorderLayout(8, 0));
        controls.setOpaque(false);

        JComboBox<String> backgrounds = new JComboBox<>();

        backgrounds.setBackground(new Color(31, 44, 69));
        backgrounds.setForeground(TEXT);
        backgrounds.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        backgrounds.setFocusable(false);

        refreshBackgroundList(backgrounds);

        backgrounds.addActionListener(e -> {
            Object selected = backgrounds.getSelectedItem();

            if (selected == null) return;

            String fileName = selected.toString();

            if (fileName.equals("Немає фонів")) return;

            File file = new File(backgroundsDirectory, fileName);

            if (file.isFile()) {
                applyBackground(file);
            }
        });

        JButton addButton = modernButton("Додати");

        addButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Додати власний фон");
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

            chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Зображення PNG та JPG", "png", "jpg", "jpeg"
            ));

            chooser.setCurrentDirectory(backgroundsDirectory);

            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File source = chooser.getSelectedFile();

                if (!isSupportedImage(source)) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Підтримуються лише PNG, JPG та JPEG.",
                            "JLauncher",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                try {
                    String extension = source.getName().substring(
                            source.getName().lastIndexOf('.')
                    );

                    String newName = "custom_"
                            + System.currentTimeMillis()
                            + extension.toLowerCase();

                    File destination = new File(backgroundsDirectory, newName);

                    Files.copy(
                            source.toPath(),
                            destination.toPath(),
                            StandardCopyOption.REPLACE_EXISTING
                    );

                    refreshBackgroundList(backgrounds);
                    backgrounds.setSelectedItem(newName);
                    applyBackground(destination);

                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Не вдалося додати фон: " + ex.getMessage(),
                            "JLauncher",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        controls.add(backgrounds, BorderLayout.CENTER);
        controls.add(addButton, BorderLayout.EAST);

        return controls;
    }

    private void refreshBackgroundList(JComboBox<String> combo) {
        combo.removeAllItems();

        File[] files = getBackgroundFiles();

        if (files.length == 0) {
            combo.addItem("Немає фонів");
            return;
        }

        for (File file : files) {
            combo.addItem(file.getName());
        }

        combo.setSelectedItem(selectedBackground);

        if (combo.getSelectedItem() == null) {
            combo.setSelectedIndex(0);
        }
    }

    // ================= END BACKGROUND SYSTEM =================

    private void showConnectionError() {
        try {
            String customLook = UIManager.getLookAndFeel().getClass().getName();
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            JOptionPane.showMessageDialog(
                    this,
                    "Error: 404 No Connection",
                    "JLauncher",
                    JOptionPane.ERROR_MESSAGE
            );

            UIManager.setLookAndFeel(customLook);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error: 404 No Connection",
                    "JLauncher",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private class BackgroundPanel extends JPanel {
        BackgroundPanel() {
            super(new BorderLayout());
            setOpaque(true);
            setBackground(BG);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            if (backgroundImage == null) return;

            Graphics2D g = (Graphics2D) graphics.create();

            int panelWidth = getWidth();
            int panelHeight = getHeight();

            double scale = Math.max(
                    (double) panelWidth / backgroundImage.getWidth(),
                    (double) panelHeight / backgroundImage.getHeight()
            );

            int imageWidth = (int) (backgroundImage.getWidth() * scale);
            int imageHeight = (int) (backgroundImage.getHeight() * scale);

            int x = (panelWidth - imageWidth) / 2;
            int y = (panelHeight - imageHeight) / 2;

            g.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            g.drawImage(
                    backgroundImage,
                    x, y,
                    imageWidth, imageHeight,
                    null
            );

            g.setColor(new Color(5, 10, 22, 105));
            g.fillRect(0, 0, panelWidth, panelHeight);

            g.dispose();
        }
    }

    private class NavButton extends JButton {
        private boolean active = false;
        private float hover = 0f;
        private final String iconName;
        private Timer hoverTimer;

        NavButton(String text, String iconName) {
            super(text);
            this.iconName = iconName;
            setHorizontalAlignment(SwingConstants.LEFT);
            setIcon(new MenuIcon(iconName));
            setIconTextGap(14);
            setForeground(MUTED);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setFocusPainted(false);
            setBorder(new EmptyBorder(0, 13, 0, 10));
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    animateHover(1f);
                }
                public void mouseExited(MouseEvent e) {
                    animateHover(0f);
                }
            });
        }

        void setActive(boolean value) {
            active = value;
            setForeground(active ? Color.WHITE : MUTED);
            repaint();
        }

        private void animateHover(float target) {
            if (hoverTimer != null && hoverTimer.isRunning()) hoverTimer.stop();
            hoverTimer = new Timer(12, null);
            hoverTimer.addActionListener(e -> {
                if (Math.abs(hover - target) < 0.06f) {
                    hover = target;
                    hoverTimer.stop();
                } else {
                    hover += (target - hover) * 0.28f;
                }
                repaint();
            });
            hoverTimer.start();
        }

        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                g.setColor(new Color(55, 75, 143, 150));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g.setColor(new Color(130, 151, 255));
                g.fillRoundRect(0, 9, 3, getHeight() - 18, 4, 4);
            } else if (hover > 0) {
                g.setColor(new Color(75, 95, 145,
                        (int) (65 * hover)));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class MenuIcon implements Icon {
        private final String type;

        MenuIcon(String type) {
            this.type = type;
        }

        public int getIconWidth() { return 21; }
        public int getIconHeight() { return 21; }

        public void paintIcon(Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            boolean active = c instanceof Main.NavButton
                    && ((Main.NavButton) c).active;

            g.setColor(active ? new Color(165, 181, 255) : new Color(145, 160, 190));
            g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));

            int a = x + 2, b = y + 2;

            switch (type) {
                case "home":
                    g.drawLine(a + 1, b + 9, a + 9, b + 2);
                    g.drawLine(a + 9, b + 2, a + 17, b + 9);
                    g.drawRoundRect(a + 4, b + 8, 11, 10, 2, 2);
                    g.drawLine(a + 8, b + 18, a + 8, b + 12);
                    g.drawLine(a + 12, b + 18, a + 12, b + 12);
                    break;
                case "store":
                    g.drawRoundRect(a + 2, b + 7, 16, 11, 2, 2);
                    g.drawLine(a + 2, b + 7, a + 5, b + 2);
                    g.drawLine(a + 5, b + 2, a + 15, b + 2);
                    g.drawLine(a + 15, b + 2, a + 18, b + 7);
                    g.drawLine(a + 2, b + 10, a + 18, b + 10);
                    break;
                case "user":
                    g.drawOval(a + 6, b + 1, 8, 8);
                    g.drawArc(a + 2, b + 10, 16, 11, 0, 180);
                    break;
                case "crown":
                    g.drawLine(a + 2, b + 7, a + 5, b + 17);
                    g.drawLine(a + 5, b + 17, a + 16, b + 17);
                    g.drawLine(a + 16, b + 17, a + 19, b + 7);
                    g.drawLine(a + 2, b + 7, a + 7, b + 11);
                    g.drawLine(a + 7, b + 11, a + 10, b + 4);
                    g.drawLine(a + 10, b + 4, a + 14, b + 11);
                    g.drawLine(a + 14, b + 11, a + 19, b + 7);
                    break;
                case "settings":
                    g.drawOval(a + 5, b + 5, 10, 10);
                    g.drawOval(a + 8, b + 8, 4, 4);
                    g.drawLine(a + 10, b + 1, a + 10, b + 5);
                    g.drawLine(a + 10, b + 15, a + 10, b + 19);
                    g.drawLine(a + 1, b + 10, a + 5, b + 10);
                    g.drawLine(a + 15, b + 10, a + 19, b + 10);
                    break;
            }
            g.dispose();
        }
    }

    private static class RoundedPanel extends JPanel {
        private final Color color;
        private final int radius;

        RoundedPanel(Color color, int radius) {
            this.color = color;
            this.radius = radius;
            setOpaque(false);
        }

        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            g.fill(new RoundRectangle2D.Float(
                    0, 0, getWidth(), getHeight(), radius, radius));
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                UIManager.put("Panel.background", new Color(18, 27, 47));
                UIManager.put("OptionPane.background", new Color(18, 27, 47));
                UIManager.put("OptionPane.messageForeground", Color.WHITE);
                UIManager.put("Button.focus", new Color(105, 125, 255));
                UIManager.put("ComboBox.background", new Color(31, 44, 69));
                UIManager.put("ComboBox.foreground", Color.WHITE);
                UIManager.put("TextField.background", new Color(14, 22, 39));
                UIManager.put("TextField.foreground", Color.WHITE);
            } catch (Exception ignored) {}

            Main app = new Main();
            app.setVisible(true);
        });
    }
}