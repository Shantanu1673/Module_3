package Module_3;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SwingExample extends JFrame {
    private JTextField txtEmpNo, txtEname, txtJob;
    private JButton btnSave, btnLoad;
    private JTable table;
    private DefaultTableModel model;

    private final String URL = "jdbc:postgresql://localhost:5432/rdbms_java";
    private final String USER = "postgres";
    private final String PASS = "Shantanu";

    public SwingExample()
    {
        setTitle("Employee Data - PostgreSQL");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        formPanel.add(new JLabel("Emp No:"));
        txtEmpNo = new JTextField();
        formPanel.add(txtEmpNo);
        formPanel.add(new JLabel("Name:"));
        txtEname = new JTextField();
        formPanel.add(txtEname);
        formPanel.add(new JLabel("Job:"));
        txtJob = new JTextField();
        formPanel.add(txtJob);
        btnSave = new JButton("Save");
        btnLoad = new JButton("Load Data");
        formPanel.add(btnSave);
        formPanel.add(btnLoad);
        add(formPanel, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"EmpNo", "Name", "Job"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSave.addActionListener(e -> insertData());
        btnLoad.addActionListener(e -> loadData());
    }

    private void insertData() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "INSERT INTO emp (empno, ename, job) VALUES (?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, Integer.parseInt(txtEmpNo.getText()));
            pst.setString(2, txtEname.getText());
            pst.setString(3, txtJob.getText());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data inserted successfully!");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void loadData() {
        model.setRowCount(0);
        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "SELECT empno, ename, job FROM emp";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("empno"),
                        rs.getString("ename"),
                        rs.getString("job")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingExample frame = new SwingExample();
        frame.setVisible(true);
    }
}
