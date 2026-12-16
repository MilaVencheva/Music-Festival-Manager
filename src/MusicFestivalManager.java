import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MusicFestivalManager {
    // Попълват се преди предаване на проекта.
    private static final String STUDENT_NAME = "Мила Асенова Венчева";
    private static final String FACULTY_NUMBER = "24180064";
    private static final String TOPIC = "Music Festival Manager";

    private JFrame frame;
    private JTable table;
    private JScrollPane scrollPane;

    // Настройки за локалния SQL Server
    private String connectionUrl = "jdbc:sqlserver://localhost:1433;"
            + "databaseName=festivalmanager;encrypt=true;"
            + "trustServerCertificate=true;loginTimeout=5;";
    private String user = "festival_user";
    private String password;

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(connectionUrl, user, password);
    }

    public JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("File");
        menu.setMnemonic(KeyEvent.VK_F);

        JMenuItem menuItem = new JMenuItem("Exit", KeyEvent.VK_X);
        menuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        menu = new JMenu("Data");
        menu.setMnemonic(KeyEvent.VK_D);

        menuItem = new JMenuItem("Add festival", KeyEvent.VK_N);
        menuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                createNew();
            }
        });
        menu.add(menuItem);

        menuItem = new JMenuItem("Delete festival", KeyEvent.VK_D);
        menuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteRow();
            }
        });
        menu.add(menuItem);

        menuItem = new JMenuItem("Refresh table", KeyEvent.VK_R);
        menuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);
        menu = new JMenu("Help");
        menuItem = new JMenuItem("About");
        menuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(frame,
                        "Topic: " + TOPIC + "\nName: " + STUDENT_NAME
                        + "\nFaculty number: " + FACULTY_NUMBER,
                        "About", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);
        return menuBar;
    }

    private DefaultTableModel createTableModel() {
        String[] columns = {"ID", "Festival", "Country", "Price (EUR)", "Days"};
        return new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            public Class<?> getColumnClass(int column) {
                if (column == 0 || column == 4) {
                    return Integer.class;
                } else if (column == 3) {
                    return Double.class;
                }
                return String.class;
            }
        };
    }

    public Container createContentPane() {
        JPanel contentPane = new JPanel(new BorderLayout());
        table = new JTable(createTableModel());
        table.setPreferredScrollableViewportSize(new Dimension(620, 250));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scrollPane = new JScrollPane(table);
        contentPane.add(scrollPane, BorderLayout.CENTER);
        return contentPane;
    }

    // Извличане на фестивалите от базата данни
    private DefaultTableModel selectData() {
        DefaultTableModel model = createTableModel();
        String sql = "select id, festival, country, price, days from dbo.festivals order by id";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rset = stmt.executeQuery(sql)) {

            while (rset.next()) {
                Object[] row = {
                    rset.getInt("id"),
                    rset.getString("festival"),
                    rset.getString("country"),
                    rset.getObject("price"),
                    rset.getObject("days")
                };
                model.addRow(row);
            }
            return model;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(),
                    "SQL error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void refreshTable() {
        DefaultTableModel model = selectData();
        if (model != null) {
            table.setModel(model);
        }
    }

    // Прозорец за въвеждане на нов фестивал
    private void createNew() {
        JDialog dialog = new JDialog(frame, "Add festival", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JPanel fields = new JPanel(new GridLayout(5, 2, 5, 5));
        JTextField tfId = new JTextField(20);
        JTextField tfFestival = new JTextField(20);
        JTextField tfCountry = new JTextField(20);
        JTextField tfPrice = new JTextField(20);
        JTextField tfDays = new JTextField(20);

        fields.add(new JLabel("ID"));
        fields.add(tfId);
        fields.add(new JLabel("Festival"));
        fields.add(tfFestival);
        fields.add(new JLabel("Country"));
        fields.add(tfCountry);
        fields.add(new JLabel("Price (EUR)"));
        fields.add(tfPrice);
        fields.add(new JLabel("Days"));
        fields.add(tfDays);

        JButton bInsert = new JButton("Insert");
        bInsert.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    int id = Integer.parseInt(tfId.getText().trim());
                    String festival = tfFestival.getText().trim();
                    String country = tfCountry.getText().trim();
                    double price = Double.parseDouble(tfPrice.getText().trim().replace(',', '.'));
                    int days = Integer.parseInt(tfDays.getText().trim());

                    if (id <= 0 || festival.isEmpty() || country.isEmpty()
                            || festival.length() > 50 || country.length() > 50
                            || !Double.isFinite(price) || price < 0 || days <= 0) {
                        JOptionPane.showMessageDialog(dialog,
                                "Enter a positive ID, festival and country (max 50 characters), and non-negative price and positive number of days.");
                    } else if (insertData(id, festival, country, price, days)) {
                        dialog.dispose();
                        refreshTable();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog,
                            "ID and Days must be integers. Price must be a number.");
                }
            }
        });

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(bInsert);
        JPanel content = new JPanel(new BorderLayout(5, 5));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(fields, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(bInsert);
        dialog.pack();
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    // Вмъкване на запис в таблицата festivals
    private boolean insertData(int id, String festival, String country, double price, int days) {
        String sql = "insert into dbo.festivals (id, festival, country, price, days) values (?, ?, ?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.setString(2, festival);
            pstmt.setString(3, country);
            pstmt.setDouble(4, price);
            pstmt.setInt(5, days);
            return pstmt.executeUpdate() == 1;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(),
                    "SQL error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // Изтриване на избрания запис
    private void deleteRow() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Select a row first.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        int id = (Integer) table.getModel().getValueAt(modelRow, 0);
        int answer = JOptionPane.showConfirmDialog(frame,
                "Delete festival with ID " + id + "?", "Delete festival", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "delete from dbo.festivals where id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int count = pstmt.executeUpdate();
            if (count == 0) {
                JOptionPane.showMessageDialog(frame, "The record no longer exists.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(),
                    "SQL error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        refreshTable();
    }

    private static void createAndShowGUI() {
        MusicFestivalManager demo = new MusicFestivalManager();
        JPasswordField field = new JPasswordField(20);
        int answer = JOptionPane.showConfirmDialog(null, field,
                "SQL Server password (" + demo.user + ")", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        demo.password = new String(field.getPassword());
        demo.frame = new JFrame(TOPIC);
        demo.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        demo.frame.setJMenuBar(demo.createMenuBar());
        demo.frame.setContentPane(demo.createContentPane());
        demo.frame.pack();
        demo.frame.setLocationRelativeTo(null);
        demo.frame.setVisible(true);
        demo.refreshTable();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                createAndShowGUI();
            }
        });
    }
}