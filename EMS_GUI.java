import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class EMS_GUI extends JFrame {

    // ===================== Employee Class =====================
    static class Employee implements Serializable {
        int id;
        String name;
        String dept;
        double salary;
        int attendance = 0;

        Employee(int id, String name, String dept, double salary) {
            this.id = id;
            this.name = name;
            this.dept = dept;
            this.salary = salary;
        }

        double calculatePayroll() {
            return salary + (attendance * 200); // bonus per day
        }
    }

    // ===================== Manager Class =====================
    static class EmployeeManager {
        ArrayList<Employee> list = new ArrayList<>();
        final String FILE = "employees_data.dat";

        EmployeeManager() { load(); }

        void add(Employee e) { list.add(e); save(); }
        Employee get(int id) { return list.stream().filter(x -> x.id == id).findFirst().orElse(null); }
        void delete(int id) { list.removeIf(e -> e.id == id); save(); }
        void save() {
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE))) {
                out.writeObject(list);
            } catch (Exception ex) {}
        }
        void load() {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE))) {
                list = (ArrayList<Employee>) in.readObject();
            } catch (Exception ex) {
                list = new ArrayList<>();
            }
        }
    }

    // ===================== GUI Components =====================
    EmployeeManager manager = new EmployeeManager();
    DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Dept", "Salary", "Attendance", "Payroll"}, 0);
    JTable table = new JTable(model);

    JTextField idField = new JTextField();
    JTextField nameField = new JTextField();
    JTextField deptField = new JTextField();
    JTextField salaryField = new JTextField();
    JTextField searchField = new JTextField();

    // ===================== Constructor =====================
    EMS_GUI() {
        setTitle("Employee Management System - Swing");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ====== TOP PANEL (Add Employee) ======
        JPanel top = new JPanel(new GridLayout(2, 4, 10, 10));
        top.setBorder(BorderFactory.createTitledBorder("Add / Update Employee"));

        top.add(new JLabel("ID:"));        top.add(idField);
        top.add(new JLabel("Name:"));      top.add(nameField);
        top.add(new JLabel("Department:"));; top.add(deptField);
        top.add(new JLabel("Salary:"));    top.add(salaryField);

        JButton addBtn = new JButton("Add Employee");
        addBtn.addActionListener(e -> addEmployee());

        JButton updateBtn = new JButton("Update Employee");
        updateBtn.addActionListener(e -> updateEmployee());

        JPanel topButtons = new JPanel();
        topButtons.add(addBtn);
        topButtons.add(updateBtn);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(top, BorderLayout.CENTER);
        topContainer.add(topButtons, BorderLayout.SOUTH);

        add(topContainer, BorderLayout.NORTH);

        // ===== CENTER TABLE =====
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== BOTTOM PANEL =====
        JPanel bottom = new JPanel();

        JButton delBtn = new JButton("Delete");
        delBtn.addActionListener(e -> deleteEmployee());

        JButton attBtn = new JButton("Mark Attendance");
        attBtn.addActionListener(e -> markAttendance());

        JButton sortBtn = new JButton("Sort By Name");
        sortBtn.addActionListener(e -> sortByName());

        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> searchEmployee());

        bottom.add(new JLabel("Search Name:"));
        bottom.add(searchField);
        bottom.add(searchBtn);
        bottom.add(sortBtn);
        bottom.add(attBtn);
        bottom.add(delBtn);

        add(bottom, BorderLayout.SOUTH);

        refreshTable();
        setVisible(true);
    }

    // ===================== FUNCTIONS =====================
    void refreshTable() {
        model.setRowCount(0);
        for (Employee e : manager.list) {
            model.addRow(new Object[]{
                    e.id, e.name, e.dept, e.salary, e.attendance, e.calculatePayroll()
            });
        }
    }

    void addEmployee() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String name = nameField.getText().trim();
            String dept = deptField.getText().trim();
            double salary = Double.parseDouble(salaryField.getText().trim());

            if (name.isEmpty() || dept.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and Department cannot be empty!");
                return;
            }

            manager.add(new Employee(id, name, dept, salary));
            refreshTable();
            JOptionPane.showMessageDialog(this, "Employee Added!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid Input!");
        }
    }

    void updateEmployee() {
        try {
            int id = Integer.parseInt(idField.getText());
            Employee e = manager.get(id);

            if (e == null) {
                JOptionPane.showMessageDialog(this, "Employee Not Found!");
                return;
            }

            e.name = nameField.getText();
            e.dept = deptField.getText();
            e.salary = Double.parseDouble(salaryField.getText());

            manager.save();
            refreshTable();
            JOptionPane.showMessageDialog(this, "Employee Updated!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error!");
        }
    }

    void deleteEmployee() {
        try {
            int id = Integer.parseInt(idField.getText());
            manager.delete(id);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Employee Deleted!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error!");
        }
    }

    void markAttendance() {
        try {
            int id = Integer.parseInt(idField.getText());
            Employee e = manager.get(id);

            if (e != null) {
                e.attendance++;
                manager.save();
                refreshTable();
                JOptionPane.showMessageDialog(this, "Attendance Marked!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error!");
        }
    }

    void sortByName() {
        manager.list.sort(Comparator.comparing(a -> a.name.toLowerCase()));
        refreshTable();
    }

    void searchEmployee() {
        String name = searchField.getText().trim().toLowerCase();
        model.setRowCount(0);

        for (Employee e : manager.list) {
            if (e.name.toLowerCase().contains(name))
                model.addRow(new Object[]{e.id, e.name, e.dept, e.salary, e.attendance, e.calculatePayroll()});
        }
    }

    // ===================== MAIN =====================
    public static void main(String[] args) {
        new EMS_GUI();
    }
}

