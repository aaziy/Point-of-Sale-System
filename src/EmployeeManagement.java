import java.util.*;
import java.io.*;

public class EmployeeManagement {
    private static final String TEMP_FILE = "Database/newEmployeeDatabase.txt";
    private static final String EMPLOYEE_DATABASE = "Database/employeeDatabase.txt";
    private static final String ROLE_CASHIER = "Cashier";
    private static final String ROLE_ADMIN = "Admin";

    private List<Employee> employees = new ArrayList<>();

    public EmployeeManagement() {}

    public List<Employee> getEmployeeList() {
        readFile();
        return employees;
    }

    public void add(String name, String password, boolean isEmployee) {
        readFile();
        int username = getNextUsername();
        String toWrite = formatEmployeeData(username, name, password, isEmployee);
        writeToFile(toWrite);
    }

    private int getNextUsername() {
        return Integer.parseInt(employees.get(employees.size() - 1).getUsername()) + 1;
    }

    private String formatEmployeeData(int username, String name, String password, boolean isEmployee) {
        String position = isEmployee ? ROLE_CASHIER : ROLE_ADMIN;
        return username + " " + position + " " + name + " " + password;
    }

    private void writeToFile(String toWrite) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(EMPLOYEE_DATABASE, true))) {
            bw.write(toWrite);
            bw.write(System.getProperty("line.separator"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean delete(String username) {
        readFile();
        int index = findEmployeeIndex(username);
        if (index == -1) return false;

        employees.remove(index);
        return updateDatabase();
    }

    private int findEmployeeIndex(String username) {
        for (int i = 0; i < employees.size(); i++) {
            if (username.equals(employees.get(i).getUsername())) {
                return i;
            }
        }
        return -1;
    }

    private boolean updateDatabase() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TEMP_FILE))) {
            for (Employee emp : employees) {
                writer.write(emp.getUsername() + " " + emp.getPosition() + " " + emp.getName() + " " + emp.getPassword());
                writer.write(System.getProperty("line.separator"));
            }
            File originalFile = new File(EMPLOYEE_DATABASE);
            originalFile.delete();
            new File(TEMP_FILE).renameTo(originalFile);
            return true;
        } catch (IOException ex) {
            System.out.println("Error updating database");
            return false;
        }
    }

    public int update(String username, String password, String position, String name) {
        readFile();
        int index = findEmployeeIndex(username);
        if (index == -1) return -1;

        if (!isValidPosition(position)) return -2;

        updateEmployeeInfo(index, password, position, name);
        return updateDatabase() ? 0 : -1;
    }

    private boolean isValidPosition(String position) {
        return position.equals(ROLE_ADMIN) || position.equals(ROLE_CASHIER) || position.isEmpty();
    }

    private void updateEmployeeInfo(int index, String password, String position, String name) {
        Employee employee = employees.get(index);
        if (!password.isEmpty()) employee.setPassword(password);
        if (!position.isEmpty()) employee.setPosition(position);
        if (!name.isEmpty()) employee.setName(name);
    }

    private void readFile() {
        try (BufferedReader textReader = new BufferedReader(new FileReader(EMPLOYEE_DATABASE))) {
            String line;
            employees.clear();
            while ((line = textReader.readLine()) != null) {
                String[] lineSort = line.split(" ");
                String name = lineSort[2] + " " + lineSort[3];
                employees.add(new Employee(lineSort[0], name, lineSort[1], lineSort[4]));
            }
        } catch (IOException ex) {
            System.out.println("Error reading file '" + EMPLOYEE_DATABASE + "'");
        }
    }
}
