public class Employee {

    // attributes
    private String username;
    private String name;
    private String position;
    private String password;

    // constructor
    public Employee(String username, String name, String position, String password) {
        this.username = username;
        this.name = name;
        this.position = position;
        this.password = password;
    }

    // getters
    public String getUsername() { return username; }
    public String getName() { return name; }
    public String getPosition() { return position; }
    public String getPassword() { return password; }

    // setters
    public void setName(String name) { this.name = name; }
    public void setPosition(String position) { this.position = position; }
    public void setPassword(String password) { this.password = password; }
}
