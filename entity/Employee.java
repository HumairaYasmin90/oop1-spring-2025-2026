package entity;
public class Employee {

    private String id;
    private String name;
    private String designation;
    private String salary;


    public Employee(String id, String name, String designation, String salary) {
        this.id = id; 
        this.name = name; 
        this.designation = designation; 
        this.salary = salary; 
    }
    public String getId() {
        return id; 
    }

    public String getName() {
        return name; 
    }

    public String getDesignation() {
        return designation; 
    }

    public String getSalary() {
        return salary; 
    }

    public void setId(String id) {
        this.id = id; 
    }

    public void setName(String name) {
        this.name = name; 
    }

    public void setDesignation(String designation) {
        this.designation = designation; 
    }

    public void setSalary(String salary) {
        this.salary = salary; 
    }

    public String toLine() {
        return id + "," + name + "," + designation + "," + salary;
    }

    public static  Employee fromLine(String line) {
        if (line == null)
            return null;

        String[] data = line.split(",", -1);

        if (data.length != 4)
            return null;

        return new Employee(data[0], data[1], data[2], data[3]);
    }

    public Object[] toRow() {
        return new Object[] { id, name, designation, salary };
    }
}

