import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
       private static final String DB_URL = "jdbc:mysql://localhost:3306/Employees";
       private static final String USER = "root";
       private static final String PASS = "root";
       
         private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
         private Connection connection;
         private Scanner scanner;

Main(){
     try {
            Class.forName(JDBC_DRIVER);
            System.out.println("Connecting to database...");
            connection = DriverManager.getConnection(DB_URL, USER, PASS);
            System.out.println("Connected to database successfully!");
            scanner = new Scanner(System.in);
        } catch (SQLException se) {
            se.printStackTrace();
            System.err.println("Database connection failed. Check your DB_URL, USER, PASS, and ensure MySQL is running.");
        } catch (ClassNotFoundException cnfe) {
            cnfe.printStackTrace();
            System.err.println("JDBC Driver not found. Make sure mysql-connector-j-x.x.x.jar is in your classpath.");
        }
}
     public void start(){
        if (connection==null) {
            System.out.println("Application cannot start without a valid database connection.");
            return;
        } 
        int choice;
        do{
            System.out.println("1. Add Employee");
            System.out.println("2. Update Employee");
            System.out.println("3. Delete Employee");
            System.out.println("4. View Employees");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");
            choice = scanner.nextInt();
            scanner.nextLine(); 

            switch (choice) {
                case 1:
                    addEmployee();
                    break;
                case 2:
                    updateEmployee();
                    break;
                case 3:
                    deleteEmployee();
                    break;
                case 4:
                    viewEmployees();
                    break;
                case 5:
                    System.out.println("Exiting...");
                    break;
                default:
                    System.out.println("Invalid choice, please try again.");
            }

        } while (choice != 5); 
        closeResources();
     }

     private void closeResources(){
        try{
            if(connection != null)
            {
                connection.close();
                System.out.println("Database connection closed.");
            }
            if (scanner != null) {
                scanner.close();
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error closing database connection.");
        }
     }
        private void addEmployee() {
        System.out.println("Enter employee ID to Add: ");
        int id = scanner.nextInt();
        scanner.nextLine();
        System.out.println("Enter employee name: ");
        String name = scanner.nextLine();
        System.out.println("Enter employee age: ");
        int age = scanner.nextInt();
        System.out.println("Enter employee department: ");
        scanner.nextLine(); 
        String department = scanner.next();
        System.out.println("Salary: ");
        double salary = scanner.nextDouble();

       String sql = "INSERT INTO employee (id,name,age,department,salary) VALUES (?,?, ?, ?,?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.setString(2, name);
            pstmt.setInt(3, age);
            pstmt.setString(4, department);
            pstmt.setDouble(5, salary);


            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Employee '" + name + "' added successfully.");
            } else {
                System.out.println("Failed to add Employee.");
            }
        } catch (SQLException se) {
            se.printStackTrace();
        }
    }

    private void updateEmployee() {
        System.out.println("Enter employee ID to update: ");
        int id = scanner.nextInt();
        scanner.nextLine(); 
        System.out.println("Enter new employee name: ");
        String name = scanner.nextLine();
        System.out.println("Enter new employee age: ");
        int age = scanner.nextInt();
        System.out.println("Enter new employee department: ");
        scanner.nextLine(); 
        String department = scanner.next();
        System.out.println("New Salary: ");
        double salary = scanner.nextDouble();

        String sql = "UPDATE employee SET name = ?, age = ?, department = ?, salary = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setInt(2, age);
            pstmt.setString(3, department);
            pstmt.setDouble(4, salary);
            pstmt.setInt(5, id);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Employee with ID " + id + " updated successfully.");
            } else {
                System.out.println("Failed to update Employee. Check if the ID exists.");
            }
        } catch (SQLException se) {
            se.printStackTrace();
        }
    }

    private void deleteEmployee() {
        System.out.print("Enter employee ID to delete: ");
        int id = scanner.nextInt();
        System.out.println("Employee with ID " + id + " deleted.");
        String sql = "DELETE FROM employee WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Employee with ID " + id + " deleted successfully.");
            } else {
                System.out.println("Failed to delete Employee. Check if the ID exists.");
            }
        } catch (SQLException se) {
            se.printStackTrace();
        }
    }

    private void viewEmployees() {
        System.out.println("Displaying all employees...");
        String sql = "SELECT * FROM employee";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            var rs = pstmt.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int age = rs.getInt("age");
                String department = rs.getString("department");
                double salary = rs.getDouble("salary");
                System.out.println("ID: " + id + ", Name: " + name + ", Age: " + age + ", Department: " + department + ", Salary: " + salary);
            }
        } catch (SQLException se) {
            se.printStackTrace();
        }    
    }
    public static void main(String[] args) {

        Main app = new Main();
        app.start();
        System.out.println("Application terminated.");
    }
}