import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.io.*;
import java.io.FileNotFoundException;

public class POSSystem {
    public boolean unixOS = true; 
    public static String employeeDatabase = "Database/employeeDatabase.txt";
    public static String rentalDatabaseFile = "Database/rentalDatabase.txt"; 
    public static String itemDatabaseFile = "Database/itemDatabase.txt"; 
    public List<Employee> employees = new ArrayList<Employee>();
    DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    Calendar cal = null;
    private int index = -1;
    String username = "";
    String password = "";
    String name = "";

    // Read employee data from the file and populate the employee list
    private void readFile() {
        String line = null;
        String[] lineSort;
        try {
            FileReader fileR = new FileReader(employeeDatabase);
            BufferedReader textReader = new BufferedReader(fileR);
            while ((line = textReader.readLine()) != null) {
                lineSort = line.split(" ");
                String name = lineSort[2] + " " + lineSort[3];
                employees.add(new Employee(lineSort[0], name, lineSort[1], lineSort[4]));
            }
            textReader.close();
        } catch (FileNotFoundException ex) {
            System.out.println("Unable to open file '" + employeeDatabase + "'");
        } catch (IOException ex) {
            System.out.println("Error reading file '" + employeeDatabase + "'");
        }
    }

    // Log employee login action to a file
    private void logInToFile(String username, String name, String position, Calendar cal) {
        try {
            String temp = "Database/employeeLogfile.txt";
            FileWriter fw = new FileWriter(temp, true);
            BufferedWriter bw = new BufferedWriter(fw);
            StringBuilder log = new StringBuilder();
            log.append(name)
               .append(" (")
               .append(username)
               .append(" ")
               .append(position)
               .append(") logs into POS System. Time: ")
               .append(dateFormat.format(cal.getTime()));
            bw.write(log.toString());
            bw.newLine();
            bw.close();
        } catch (FileNotFoundException e) {
            System.out.println("Unable to open file Log File for logIn");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Check if temp file exists
    public boolean checkTemp() {
        String temp = "Database/temp.txt";
        File f = new File(temp);
        return f.exists() && !f.isDirectory();
    }

    // Continue from a temp file (Sale, Rental, or Return)
    public String continueFromTemp(long phone) {
        String temp = "Database/temp.txt";
        File f = new File(temp);
        try (BufferedReader textReader = new BufferedReader(new FileReader(temp))) {
            if (f.length() == 0) {
                System.out.println("The log file is not valid");
                f.delete();
                return "";
            } else {
                String type = textReader.readLine();
                if ("Sale".equals(type)) {
                    POS sale = new POS();
                    sale.retrieveTemp(itemDatabaseFile);
                    return "Sale";
                } else if ("Rental".equals(type)) {
                    POR rental = new POR(phone);
                    rental.retrieveTemp(rentalDatabaseFile);
                    return "Rental";
                } else if ("Return".equals(type)) {
                    POH returns = new POH(phone);
                    returns.retrieveTemp(rentalDatabaseFile);
                    return "Return";
                }
            }
        } catch (FileNotFoundException ex) {
            System.out.println("Unable to open file 'temp'");
        } catch (IOException ex) {
            System.out.println("Error reading file 'temp'");
        }
        return "";
    }

    // Log employee logout action to a file
    private void logOutToFile(String username, String name, String position, Calendar cal) {
        try {
            String temp = "Database/employeeLogfile.txt";
            FileWriter fw = new FileWriter(temp, true);
            BufferedWriter bw = new BufferedWriter(fw);
            StringBuilder log = new StringBuilder();
            log.append(name)
               .append(" (")
               .append(username)
               .append(" ")
               .append(position)
               .append(") logs out of POS System. Time: ")
               .append(dateFormat.format(cal.getTime()));
            bw.write(log.toString());
            bw.newLine();
            bw.close();
        } catch (FileNotFoundException e) {
            System.out.println("Unable to open file Log File for logout");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Log out the user and record the logout action
    public void logOut(String pos) {
        cal = Calendar.getInstance();
        logOutToFile(username, name, pos, cal);
    }

    // Log in method to authenticate user and set role (Cashier, Admin)
    public int logIn(String userAuth, String passAuth) {
        readFile();
        username = userAuth;
        Employee employee = findEmployeeByUsername(username);
        if (employee != null) {
            password = passAuth;
            if (isPasswordValid(employee)) {
                logEmployeeLogin(employee);
                return getRoleBasedOnPosition(employee);
            }
        }
        return 0; // Did not find employee or invalid password
    }

    // Helper method to find employee by username
    private Employee findEmployeeByUsername(String username) {
        for (Employee emp : employees) {
            if (emp.getUsername().equals(username)) {
                return emp;
            }
        }
        return null; // Employee not found
    }

    // Helper method to validate employee password
    private boolean isPasswordValid(Employee employee) {
        return password.equals(employee.getPassword());
    }

    // Log employee login action
    private void logEmployeeLogin(Employee employee) {
        cal = Calendar.getInstance();
        name = employee.getName();
        logInToFile(employee.getUsername(), name, employee.getPosition(), cal);
    }

    // Get role based on position
    private int getRoleBasedOnPosition(Employee employee) {
        if ("Cashier".equals(employee.getPosition())) {
            return 1;  // Cashier role
        } else if ("Admin".equals(employee.getPosition())) {
            return 2;  // Admin role
        }
        return 0; // Invalid role
    }
}
