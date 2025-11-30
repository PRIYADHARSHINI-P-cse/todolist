import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

class Task {
    String name;
    boolean isCompleted;

    Task(String name) {
        this.name = name;
        this.isCompleted = false;
    }

    public String toString() {
        return (isCompleted ? "✔ " : "✦ ") + name + (isCompleted ? " (Done)" : " (Pending)");
    }
}

public class ToDoList extends JFrame {

    ArrayList<Task> tasks = new ArrayList<>();

    JTextField taskInput = new JTextField(20);

    JButton addBtn = new JButton("➕ Add Task");
    JButton deleteBtn = new JButton("🗑 Delete Task");
    JButton completeBtn = new JButton("✔ Mark Done");
    JButton viewBtn = new JButton("📋 View List");

    JFrame viewFrame; // separate window

    public ToDoList() {
        super("🌸 To-Do List App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 600);
        setLocationRelativeTo(null);

        // ---------- MAIN PREMIUM BACKGROUND PANEL ----------
        JPanel mainPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(255, 175, 189),
                        getWidth(), getHeight(), new Color(255, 195, 160)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout(25, 25));
        setContentPane(mainPanel);

        // ---------- TITLE ----------
        JLabel title = new JLabel("🌈 To-Do App", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 40));
        title.setForeground(new Color(80, 0, 60));
        title.setBorder(BorderFactory.createEmptyBorder(30, 10, 20, 10));
        mainPanel.add(title, BorderLayout.NORTH);

        // ---------- CENTER INPUT CARD ----------
        JPanel inputCard = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 240, 245));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            }
        };
        inputCard.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 25));
        inputCard.setPreferredSize(new Dimension(550, 160));
        inputCard.setOpaque(false);

        JLabel enterLabel = new JLabel("Enter To-Do Item:");
        enterLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        enterLabel.setForeground(new Color(120, 30, 90));

        taskInput.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        taskInput.setPreferredSize(new Dimension(330, 45));
        taskInput.setBorder(BorderFactory.createLineBorder(new Color(255, 120, 180), 3));
        taskInput.setBackground(new Color(255, 245, 250));

        styleButton(addBtn);

        inputCard.add(enterLabel);
        inputCard.add(taskInput);
        inputCard.add(addBtn);

        mainPanel.add(inputCard, BorderLayout.CENTER);

        // ---------- BOTTOM BUTTONS ----------
        JPanel bottomPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(255, 230, 240));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };
        bottomPanel.setOpaque(false);
        bottomPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));

        styleButton(deleteBtn);
        styleButton(completeBtn);
        styleButton(viewBtn);

        bottomPanel.add(deleteBtn);
        bottomPanel.add(completeBtn);
        bottomPanel.add(viewBtn);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // ---------- ACTIONS ----------
        addBtn.addActionListener(e -> addTask());
        deleteBtn.addActionListener(e -> deleteTask());
        completeBtn.addActionListener(e -> completeTask());
        viewBtn.addActionListener(e -> openViewWindow());

        // allow Enter key to add task
        taskInput.addActionListener(e -> addTask());

        setVisible(true);
    }

    // premium button style + hover animation
    private void styleButton(JButton btn) {
        btn.setFont(new Font("Segoe UI Semibold", Font.BOLD, 16));
        btn.setPreferredSize(new Dimension(160, 45));
        btn.setFocusPainted(false);
        btn.setBackground(new Color(255, 210, 225));
        btn.setBorder(BorderFactory.createLineBorder(new Color(255, 120, 200), 2));

        btn.addMouseListener(new MouseAdapter() {
            int normalW = 160, normalH = 45;
            int bigW = 170, bigH = 50;

            public void mouseEntered(MouseEvent e) {
                Timer grow = new Timer(10, new ActionListener() {
                    int w = normalW, h = normalH;
                    public void actionPerformed(ActionEvent evt) {
                        w += 2; h += 1;
                        btn.setPreferredSize(new Dimension(w, h));
                        btn.revalidate();
                        if (w >= bigW) ((Timer) evt.getSource()).stop();
                    }
                });
                grow.start();
                btn.setBackground(new Color(255, 150, 200));
            }

            public void mouseExited(MouseEvent e) {
                Timer shrink = new Timer(10, new ActionListener() {
                    int w = bigW, h = bigH;
                    public void actionPerformed(ActionEvent evt) {
                        w -= 2; h -= 1;
                        btn.setPreferredSize(new Dimension(w, h));
                        btn.revalidate();
                        if (w <= normalW) ((Timer) evt.getSource()).stop();
                    }
                });
                shrink.start();
                btn.setBackground(new Color(255, 210, 225));
            }
        });
    }

    // METHODS
    void addTask() {
        String name = taskInput.getText().trim();
        if (!name.isEmpty()) {
            tasks.add(new Task(name));
            taskInput.setText("");
            // visual feedback
            JOptionPane.showMessageDialog(this, "Task added!");
        } else {
            JOptionPane.showMessageDialog(this, "Please enter a task!");
        }
    }

    void deleteTask() {
        if (tasks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No tasks to delete!");
            return;
        }
        String name = JOptionPane.showInputDialog(this, "Enter exact task name to delete:");
        if (name != null && !name.trim().isEmpty()) {
            boolean removed = tasks.removeIf(t -> t.name.equals(name.trim()));
            JOptionPane.showMessageDialog(this, removed ? "Deleted (if matched)." : "No matching task found.");
        }
    }

    void completeTask() {
        if (tasks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No tasks available!");
            return;
        }
        String name = JOptionPane.showInputDialog(this, "Enter task name to mark done:");
        if (name != null && !name.trim().isEmpty()) {
            boolean found = false;
            for (Task t : tasks) {
                if (t.name.equals(name.trim())) {
                    t.isCompleted = true;
                    found = true;
                }
            }
            JOptionPane.showMessageDialog(this, found ? "Marked done." : "No matching task found.");
        }
    }

    // VIEW LIST: separate undecorated window with fade-in + custom title bar
    void openViewWindow() {
        if (viewFrame != null) viewFrame.dispose();

        viewFrame = new JFrame();
        viewFrame.setUndecorated(true); // required for setOpacity on many platforms
        viewFrame.setSize(560, 620);
        viewFrame.setLocationRelativeTo(this);
        viewFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // root panel with gradient
        JPanel bgPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(255, 200, 220),
                        getWidth(), getHeight(), new Color(180, 220, 255)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        bgPanel.setLayout(new BorderLayout(12, 12));
        bgPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 150, 190), 3));

        // custom title bar
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setOpaque(false);
        titleBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JLabel viewTitle = new JLabel("  📜 Your Tasks");
        viewTitle.setFont(new Font("Serif", Font.BOLD, 22));
        viewTitle.setForeground(new Color(90, 20, 60));

        JButton closeBtn = new JButton("✖");
        closeBtn.setFocusPainted(false);
        closeBtn.setBorder(null);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setFont(new Font("Dialog", Font.BOLD, 18));
        closeBtn.setForeground(new Color(90, 20, 60));
        closeBtn.addActionListener(e -> viewFrame.dispose());

        titleBar.add(viewTitle, BorderLayout.WEST);
        titleBar.add(closeBtn, BorderLayout.EAST);

        bgPanel.add(titleBar, BorderLayout.NORTH);

        // list card
        JPanel listCard = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 240, 250));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };
        listCard.setOpaque(false);
        listCard.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        DefaultListModel<String> model = new DefaultListModel<>();
        if (tasks.isEmpty()) {
            model.addElement("No tasks yet. Add tasks from the main window.");
        } else {
            for (Task t : tasks) model.addElement(t.toString());
        }

        JList<String> viewList = new JList<>(model);
        viewList.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        viewList.setForeground(new Color(90, 40, 80));
        viewList.setFixedCellHeight(36);
        viewList.setSelectionBackground(new Color(248, 150, 255));
        viewList.setSelectionForeground(Color.white);
        viewList.setOpaque(false);

        JScrollPane pane = new JScrollPane(viewList);
        pane.getViewport().setOpaque(false);
        pane.setOpaque(false);
        pane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        listCard.add(pane, BorderLayout.CENTER);

        bgPanel.add(listCard, BorderLayout.CENTER);

        // small footer with count
        JLabel countLabel = new JLabel("Total tasks: " + tasks.size(), SwingConstants.CENTER);
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setBorder(BorderFactory.createEmptyBorder(8, 10, 12, 10));
        bgPanel.add(countLabel, BorderLayout.SOUTH);

        viewFrame.setContentPane(bgPanel);

        // Fade-in (works reliably because frame is undecorated)
        viewFrame.setOpacity(0f);
        viewFrame.setVisible(true);

        Timer fade = new Timer(20, null);
        fade.addActionListener(new ActionListener() {
            float opacity = 0f;
            public void actionPerformed(ActionEvent e) {
                opacity += 0.06f;
                if (opacity >= 1f) {
                    opacity = 1f;
                    viewFrame.setOpacity(1f);
                    ((Timer) e.getSource()).stop();
                } else {
                    viewFrame.setOpacity(opacity);
                }
            }
        });
        fade.start();
    }

    public static void main(String[] args) {
        // Ensure GUI created on EDT
        SwingUtilities.invokeLater(() -> new ToDoList());
    }
}
