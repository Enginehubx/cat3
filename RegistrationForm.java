import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class RegistrationForm extends JFrame {

    JTextField txtName, txtMobile, txtDOB;
    JTextArea txtAddress;
    JRadioButton male, female;
    JTable table;
    DefaultTableModel model;
    Connection conn;

    RegistrationForm() {
        setTitle("Registration Form");
        setSize(850, 450);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        connectDB();
        initComponents();
        loadTable();
    }

    void connectDB() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/registration",
                    "root",
                    ""
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage());
        }
    }

    void initComponents() {

        JLabel title = new JLabel("Registration Form");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBounds(20, 10, 400, 30);
        add(title);

        add(new JLabel("Name:")).setBounds(20, 60, 100, 25);
        txtName = new JTextField();
        txtName.setBounds(120, 60, 150, 25);
        add(txtName);

        add(new JLabel("Mobile:")).setBounds(20, 100, 100, 25);
        txtMobile = new JTextField();
        txtMobile.setBounds(120, 100, 150, 25);
        add(txtMobile);

        add(new JLabel("Gender:")).setBounds(20, 140, 100, 25);
        male = new JRadioButton("Male");
        female = new JRadioButton("Female");
        ButtonGroup g = new ButtonGroup();
        g.add(male); g.add(female);

        male.setBounds(120, 140, 60, 25);
        female.setBounds(200, 140, 80, 25);
        add(male); add(female);

        add(new JLabel("DOB:")).setBounds(20, 180, 100, 25);
        txtDOB = new JTextField();
        txtDOB.setBounds(120, 180, 150, 25);
        add(txtDOB);

        add(new JLabel("Address:")).setBounds(20, 220, 100, 25);
        txtAddress = new JTextArea();
        JScrollPane sp = new JScrollPane(txtAddress);
        sp.setBounds(120, 220, 150, 70);
        add(sp);

        JButton submit = new JButton("Submit");
        submit.setBounds(20, 320, 120, 30);
        add(submit);

        JButton reset = new JButton("Reset");
        reset.setBounds(150, 320, 120, 30);
        add(reset);

        JButton exit = new JButton("Exit");
        exit.setBounds(20, 360, 250, 30);
        add(exit);

        model = new DefaultTableModel(new String[]{"ID", "Name", "Gender", "Address", "Mobile"}, 0);
        table = new JTable(model);
        JScrollPane tablePane = new JScrollPane(table);
        tablePane.setBounds(300, 60, 520, 300);
        add(tablePane);

        submit.addActionListener(e -> save());
        reset.addActionListener(e -> clear());
        exit.addActionListener(e -> System.exit(0));
    }

    void save() {
        try {
            String gender = male.isSelected() ? "Male" : "Female";

            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO users(name, mobile, gender, dob, address) VALUES (?,?,?,?,?)"
            );

            pst.setString(1, txtName.getText());
            pst.setString(2, txtMobile.getText());
            pst.setString(3, gender);
            pst.setString(4, txtDOB.getText());
            pst.setString(5, txtAddress.getText());
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Saved Successfully!");

            loadTable();
            clear();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    void loadTable() {
        try {
            model.setRowCount(0);
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM users");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getString("address"),
                        rs.getString("mobile")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Load Error: " + e.getMessage());
        }
    }

    void clear() {
        txtName.setText("");
        txtMobile.setText("");
        txtDOB.setText("");
        txtAddress.setText("");
        male.setSelected(false);
        female.setSelected(false);
    }

    public static void main(String[] args) {
        new RegistrationForm().setVisible(true);
    }
}
