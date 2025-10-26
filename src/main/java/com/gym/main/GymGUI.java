package com.gym.main;

import javax.swing.*;
import java.awt.*;
import com.gym.repository.MemberRepository;
import com.gym.storage.CsvStorage;
import com.gym.model.Member;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.awt.geom.RoundRectangle2D;

class RoundedButton extends JButton {
  private static final int ARC_WIDTH = 4;
  private static final int ARC_HEIGHT = 4;
  static final int SHADOW_GAP = 1;
  private static final Color SHADOW_COLOR = new Color(0, 0, 0, 80);

  public RoundedButton(String text) {
    super(text);
    setOpaque(false);
    setContentAreaFilled(false);
    setFocusPainted(false);
    setBorderPainted(false);
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    int width = getWidth();
    int height = getHeight();

    g2.setColor(SHADOW_COLOR);
    g2.fill(new RoundRectangle2D.Double(
      SHADOW_GAP, SHADOW_GAP,
      width - SHADOW_GAP,
      height - SHADOW_GAP,
      ARC_WIDTH, ARC_HEIGHT));

    if (getModel().isArmed()) {

      g2.setColor(getBackground().darker());
    } else {
      g2.setColor(getBackground());
    }
    g2.fill(new RoundRectangle2D.Double(
      0, 0,
      width - SHADOW_GAP,
      height - SHADOW_GAP,
      ARC_WIDTH, ARC_HEIGHT));

    g2.setColor(getForeground());

    FontMetrics fm = g2.getFontMetrics();
    int x = (width - SHADOW_GAP - fm.stringWidth(getText())) / 2;
    int y = (height - SHADOW_GAP - fm.getHeight()) / 2 + fm.getAscent();
    g2.drawString(getText(), x, y);

    g2.dispose();
  }
}
public class GymGUI extends JFrame {

  private final MemberRepository repo = new MemberRepository();
  private final CsvStorage storage = new CsvStorage();
  private final String MEMBERS_FILE = "data/members.csv";
  private final String PERF_FILE = "data/performances.csv";

  private JTextArea outputArea;
  private JTextField firstField;
  private JTextField lastField;
  private JTextField ageField;
  private JTextField joinField;
  private JTextField baseFeeField;
  private JTextField sessionsField;
  private JTextField feePerSessionField;
  private JComboBox < String > typeCombo;
  private CardLayout cardLayout;
  private JPanel mainContentPanel;

  public GymGUI() {
    setTitle("Gym Member Management System");

    setExtendedState(JFrame.MAXIMIZED_BOTH);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    UIManager.put("Panel.background", Color.WHITE);

    JPanel mainPanel = new JPanel(new BorderLayout());
    mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    JLabel title = new JLabel("Gym Member Management System", SwingConstants.LEFT);
    title.setFont(new Font("Segoe UI", Font.BOLD, 24));
    title.setForeground(new Color(44, 62, 80));
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(Color.WHITE);
    headerPanel.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(220, 220, 220)),
      BorderFactory.createEmptyBorder(10, 0, 10, 0)
    ));
    headerPanel.add(title, BorderLayout.WEST);
    mainPanel.add(headerPanel, BorderLayout.NORTH);

    JPanel sidebar = createSidebar();
    mainPanel.add(sidebar, BorderLayout.WEST);

    cardLayout = new CardLayout();
    mainContentPanel = new JPanel(cardLayout);

    outputArea = new JTextArea();
    outputArea.setEditable(false);
    outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
    outputArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    JScrollPane scrollPane = new JScrollPane(outputArea);
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));

    mainContentPanel.add(scrollPane, "OUTPUT");

    JPanel contentPanel = new JPanel(new BorderLayout());
    contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
    contentPanel.add(mainContentPanel, BorderLayout.CENTER);

    mainPanel.add(contentPanel, BorderLayout.CENTER);
    add(mainPanel);

    setVisible(true);
  }

  private JPanel createSidebar() {
    JPanel sidebar = new JPanel();
    sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
    sidebar.setBackground(Color.WHITE);
    sidebar.setPreferredSize(new Dimension(220, 0));
    sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

    JLabel searchLabel = new JLabel("Search Members");
    searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    searchLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    sidebar.add(searchLabel);
    sidebar.add(Box.createRigidArea(new Dimension(0, 5)));

    JTextField searchField = new JTextField(15);
    searchField.setPreferredSize(new Dimension(100, 30));
    ImageIcon searchIcon = new ImageIcon("searchIcon.png");

    JButton searchBtn = createStyledButton("Q", new Color(52, 152, 219));
    searchBtn.setIcon(searchIcon);

    JPanel searchPanel = new JPanel();
    searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.X_AXIS));
    searchPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    searchPanel.setBackground(Color.WHITE);

    searchPanel.setMaximumSize(new Dimension(200, searchField.getPreferredSize().height));

    searchPanel.add(searchField);
    searchPanel.add(Box.createRigidArea(new Dimension(5, 0)));

    searchBtn.setPreferredSize(new Dimension(40, searchField.getPreferredSize().height));
    searchBtn.setMaximumSize(new Dimension(40, searchField.getPreferredSize().height));

    searchPanel.add(searchBtn);

    sidebar.add(searchPanel);
    sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

    JLabel actionLabel = new JLabel("Actions");
    actionLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    actionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    sidebar.add(actionLabel);
    sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

    JButton loadBtn = createStyledButton("Load Members", new Color(46, 204, 113));
    JButton addBtn = createStyledButton("Add Member", new Color(52, 152, 219));
    JButton deleteBtn = createStyledButton("Delete Member", null);
    JButton sortBtn = createStyledButton("Sort Members", null);

    sidebar.add(loadBtn);
    sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
    sidebar.add(addBtn);
    sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
    sidebar.add(deleteBtn);
    sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
    sidebar.add(sortBtn);
    sidebar.add(Box.createVerticalGlue());

    JButton exitBtn = createStyledButton("Exit", new Color(192, 57, 43));
    sidebar.add(exitBtn);

    loadBtn.addActionListener(e -> loadMembers());
    addBtn.addActionListener(e -> addMemberGui());
    deleteBtn.addActionListener(e -> {
      if (repo.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Repository is empty. Load or add members first.");
        return;
      }

      String id = JOptionPane.showInputDialog(this, "Enter Member ID to delete:");
      if (id == null || id.trim().isEmpty()) {
        return;
      }

      boolean ok = repo.deleteMember(id.trim());
      if (ok) {
        outputArea.setText("Deleted Member with ID: " + id.trim() + "\n");

        List < Member > all = repo.getAllMembers();
        outputArea.append("Updated Members List:\n\n");
        displayMembersTable(all);

        saveSnapshot();
      } else {
        outputArea.setText("Member with ID " + id.trim() + " not found.\n");
      }
    });
    exitBtn.addActionListener(e -> System.exit(0));

    sortBtn.addActionListener(e -> {
      List < Member > all = new ArrayList < > (repo.getAllMembers());
      if (all.isEmpty()) {
        JOptionPane.showMessageDialog(this, "No members loaded yet!");
        return;
      }

      String sortBy = "id";

      if (sortBy.equalsIgnoreCase("id")) {
        quickSort(all, 0, all.size() - 1, (m1, m2) -> m1.getMemberId().compareToIgnoreCase(m2.getMemberId()));
      } else if (sortBy.equalsIgnoreCase("name")) {
        quickSort(all, 0, all.size() - 1, (m1, m2) -> {
          int cmp = m1.getLastName().compareToIgnoreCase(m2.getLastName());
          if (cmp == 0) cmp = m1.getFirstName().compareToIgnoreCase(m2.getFirstName());
          return cmp;
        });
      }

      repo.replaceAllMembers(all);

      outputArea.setText("Sorted Members:\n\n");

      displayMembersTable(all);
    });

    searchBtn.addActionListener(e -> {
      String query = searchField.getText().trim().toLowerCase();
      if (query.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter a name to search.");
        return;
      }

      List < Member > all = repo.getAllMembers();
      List < Member > results = new ArrayList < > ();

      for (Member m: all) {
        if (m.getFirstName().toLowerCase().contains(query) ||
          m.getLastName().toLowerCase().contains(query)) {
          results.add(m);
        }
      }

      if (results.isEmpty()) {
        outputArea.setText("No members found for: " + query);
        cardLayout.show(mainContentPanel, "OUTPUT");
      } else {
        displayMembersTable(results);
      }
    });

    return sidebar;
  }

  private < T > void quickSort(List < T > list, int low, int high, Comparator < T > comp) {
    if (low < high) {
      int pivotIndex = partition(list, low, high, comp);
      quickSort(list, low, pivotIndex - 1, comp);
      quickSort(list, pivotIndex + 1, high, comp);
    }
  }

  private < T > int partition(List < T > list, int low, int high, Comparator < T > comp) {
    T pivot = list.get(high);
    int i = low - 1;
    for (int j = low; j < high; j++) {
      if (comp.compare(list.get(j), pivot) <= 0) {
        i++;
        Collections.swap(list, i, j);
      }
    }
    Collections.swap(list, i + 1, high);
    return i + 1;
  }

  private void displayMembersTable(List < Member > members) {

    String[] columnNames = {
      "ID",
      "First Name",
      "Last Name",
      "Join Date",
      "Base Fee"
    };

    Object[][] data = new Object[members.size()][columnNames.length];
    for (int i = 0; i < members.size(); i++) {
      Member m = members.get(i);
      data[i][0] = m.getMemberId();
      data[i][1] = m.getFirstName();
      data[i][2] = m.getLastName();
      data[i][3] = m.getJoinDate();
      data[i][4] = String.format("$%.2f", m.getBaseFee());
    }

    JTable table = new JTable(data, columnNames);
    table.setFillsViewportHeight(true);
    table.setRowHeight(25);
    table.setEnabled(false);
    table.getTableHeader().setReorderingAllowed(false);

    JScrollPane scrollPane = new JScrollPane(table);

    mainContentPanel.removeAll();
    mainContentPanel.add(scrollPane, "TABLE_VIEW");

    cardLayout.show(mainContentPanel, "TABLE_VIEW");
    mainContentPanel.revalidate();
    mainContentPanel.repaint();
  }

  private void loadMembers() {
    try {
      List < Member > members = storage.loadMembers(MEMBERS_FILE);
      repo.replaceAllMembers(members);
      outputArea.setText("Loaded " + members.size() + " members:\n\n");

      displayMembersTable(members);
    } catch (IOException ex) {
      JOptionPane.showMessageDialog(this, "Failed to load members: " + ex.getMessage());
    }
  }

  private void addMemberGui() {
    JPanel formPanel = new JPanel(new GridBagLayout());
    formPanel.setBackground(Color.WHITE);
    formPanel.setBorder(BorderFactory.createEmptyBorder(40, 20, 40, 20));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(10, 10, 10, 10);
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    int row = 0;

    gbc.gridx = 0;
    gbc.gridy = row;
    formPanel.add(new JLabel("Member Type:"), gbc);
    gbc.gridx = 1;
    typeCombo = new JComboBox < > (new String[] {
      "Regular",
      "Personal Training"
    });
    typeCombo.setBackground(Color.WHITE);
    formPanel.add(typeCombo, gbc);

    row++;
    gbc.gridx = 0;
    gbc.gridy = row;
    formPanel.add(new JLabel("First Name:"), gbc);
    gbc.gridx = 1;
    firstField = createStyledTextField(15);
    formPanel.add(firstField, gbc);

    row++;
    gbc.gridx = 0;
    gbc.gridy = row;
    formPanel.add(new JLabel("Last Name:"), gbc);
    gbc.gridx = 1;
    lastField = createStyledTextField(15);
    formPanel.add(lastField, gbc);

    row++;
    gbc.gridx = 0;
    gbc.gridy = row;
    formPanel.add(new JLabel("Age:"), gbc);
    gbc.gridx = 1;
    ageField = createStyledTextField(5);
    formPanel.add(ageField, gbc);

    row++;
    gbc.gridx = 0;
    gbc.gridy = row;
    formPanel.add(new JLabel("Join Date (YYYY-MM-DD):"), gbc);
    gbc.gridx = 1;
    joinField = createStyledTextField(10);
    formPanel.add(joinField, gbc);

    row++;
    gbc.gridx = 0;
    gbc.gridy = row;
    formPanel.add(new JLabel("Base Fee:"), gbc);
    gbc.gridx = 1;
    baseFeeField = createStyledTextField(10);
    formPanel.add(baseFeeField, gbc);

    row++;
    gbc.gridx = 0;
    gbc.gridy = row;
    formPanel.add(new JLabel("Sessions per month:"), gbc);
    gbc.gridx = 1;
    sessionsField = createStyledTextField(5);
    formPanel.add(sessionsField, gbc);

    row++;
    gbc.gridx = 0;
    gbc.gridy = row;
    formPanel.add(new JLabel("Fee per session:"), gbc);
    gbc.gridx = 1;
    feePerSessionField = createStyledTextField(10);
    formPanel.add(feePerSessionField, gbc);

    row++;
    gbc.gridx = 0;
    gbc.gridy = row;
    gbc.gridwidth = 2;
    gbc.anchor = GridBagConstraints.CENTER;
    JButton submitBtn = new JButton("Add Member");
    styleButton(submitBtn);
    formPanel.add(submitBtn, gbc);

    typeCombo.addActionListener(e -> {
      boolean personal = typeCombo.getSelectedIndex() == 1;
      sessionsField.setEnabled(personal);
      feePerSessionField.setEnabled(personal);
    });
    typeCombo.setSelectedIndex(0);

    row++;
    gbc.gridy = row;
    JButton backBtn = new JButton("Back");
    styleButton(backBtn);
    formPanel.add(backBtn, gbc);

    backBtn.addActionListener(e -> cardLayout.show(mainContentPanel, "OUTPUT"));

    mainContentPanel.add(formPanel, "ADD_MEMBER");
    cardLayout.show(mainContentPanel, "ADD_MEMBER");

    submitBtn.addActionListener(e -> handleSubmit(null));
  }

  private void styleButton(JButton button) {
    button.setBackground(new Color(52, 152, 219));
    button.setForeground(Color.WHITE);
    button.setFont(new Font("Arial", Font.BOLD, 14));
    button.setFocusPainted(false);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(new Color(41, 128, 185), 1, true),
      BorderFactory.createEmptyBorder(10, 20, 10, 20)
    ));
    button.addMouseListener(new java.awt.event.MouseAdapter() {
      public void mouseEntered(java.awt.event.MouseEvent evt) {
        button.setBackground(new Color(41, 128, 185));
      }
      public void mouseExited(java.awt.event.MouseEvent evt) {
        button.setBackground(new Color(52, 152, 219));
      }
    });
  }

  private JButton createStyledButton(String text, Color bgColor) {

    RoundedButton btn = new RoundedButton(text);

    btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    btn.setAlignmentX(Component.LEFT_ALIGNMENT);
    btn.setFocusPainted(false);
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

    int desiredContentHeight = 40;

    btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, desiredContentHeight + RoundedButton.SHADOW_GAP));

    btn.setMinimumSize(new Dimension(0, desiredContentHeight + RoundedButton.SHADOW_GAP));

    final Color primaryColor;
    final Color hoverColor;

    if (bgColor != null) {

      primaryColor = bgColor;
      hoverColor = primaryColor.darker();
    } else {

      primaryColor = new Color(255, 255, 255);
      hoverColor = new Color(240, 240, 240);
      btn.setForeground(new Color(44, 62, 80));
    }

    btn.setBackground(primaryColor);

    if (bgColor != null) {
      btn.setForeground(Color.WHITE);
    }

    btn.addMouseListener(new java.awt.event.MouseAdapter() {
      @Override
      public void mouseEntered(java.awt.event.MouseEvent evt) {
        btn.setBackground(hoverColor);
      }
      @Override
      public void mouseExited(java.awt.event.MouseEvent evt) {
        btn.setBackground(primaryColor);
      }
    });

    return btn;
  }
  private void handleSubmit(JDialog dialog) {
    try {
      String first = firstField.getText();
      String last = lastField.getText();
      int age = Integer.parseInt(ageField.getText());
      LocalDate join = LocalDate.parse(joinField.getText());
      double base = Double.parseDouble(baseFeeField.getText());

      Member member;
      if (typeCombo.getSelectedIndex() == 0) {
        member = new com.gym.model.RegularMember(first, last, age, join, base);
      } else {
        int sessions = Integer.parseInt(sessionsField.getText());
        double feePer = Double.parseDouble(feePerSessionField.getText());
        member = new com.gym.model.PersonalTrainingMember(first, last, age, join, base, sessions, feePer);
      }

      if (!repo.addMember(member)) {
        JOptionPane.showMessageDialog(dialog, "Could not add member (duplicate or null).");
      } else {
        saveSnapshot();
        outputArea.append(member.getSummary() + "\n");
        JOptionPane.showMessageDialog(dialog, "Member added successfully!");
        dialog.dispose();
      }

    } catch (NumberFormatException | java.time.format.DateTimeParseException ex) {
      JOptionPane.showMessageDialog(dialog, "Invalid input: " + ex.getMessage());
    }
  }
  public static void setGlobalFont(Font font) {

    java.util.Enumeration < Object > keys = UIManager.getDefaults().keys();
    while (keys.hasMoreElements()) {
      Object key = keys.nextElement();
      Object value = UIManager.get(key);

      if (value instanceof javax.swing.plaf.FontUIResource) {
        UIManager.put(key, new javax.swing.plaf.FontUIResource(font));
      }
    }
  }

  private JTextField createStyledTextField(int columns) {
    JTextField textField = new JTextField(columns);
    textField.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
      BorderFactory.createEmptyBorder(5, 8, 5, 8)
    ));
    return textField;
  }

  private void saveSnapshot() {
    try {
      storage.saveMembersToFile(repo.getAllMembers(), MEMBERS_FILE);
      storage.savePerformancesOfMembersToFile(repo.getAllMembers(), PERF_FILE);

    } catch (IOException e) {
      JOptionPane.showMessageDialog(this, "Failed to save: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  public static void main(String[] args) {
    SwingUtilities.invokeLater(GymGUI::new);
  }
}