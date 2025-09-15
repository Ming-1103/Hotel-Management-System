package oop;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.*;

public class Employee_Schedule_System {
    private List<Employee> employees;
    private Map<LocalDate, List<Shift>> schedule;
    private Scanner scanner;
    private static final String EMPLOYEE_FILE = "employee_details.txt";
    private int nextEmployeeId;
    private String currentUserRole;
    private String currentUsername;

    public Employee_Schedule_System(String currentUserRole, String currentUsername) {
        this.employees = new ArrayList<>();
        this.schedule = new HashMap<>();
        this.scanner = new Scanner(System.in);
        this.currentUserRole = currentUserRole;
        this.currentUsername = currentUsername;
        loadEmployeesFromFile();
        initializeSampleShifts();
    }

    private static class Employee {
        private int id;
        private String name;
        private String position;
        private Set<DayOfWeek> availability;
        private double salary;

        public Employee(int id, String name, String position, double salary) {
            this.id = id;
            this.name = name;
            this.position = position;
            this.salary = salary;
            this.availability = new HashSet<>();
        }

        public void addAvailability(DayOfWeek day) {
            availability.add(day);
        }

        public void removeAvailability(DayOfWeek day) {
            availability.remove(day);
        }

        public boolean isAvailable(DayOfWeek day) {
            return availability.contains(day);
        }

        public String toString() {
            return String.format("ID: %d, Name: %s, Position: %s, Salary: $%.2f", 
                               id, name, position, salary);
        }

        public String toFileString() {
            return String.format("%d,%s,%s,%.2f,%s",
                    id,
                    name,
                    position,
                    salary,
                    availabilityToString());
        }

        private String availabilityToString() {
            StringBuilder sb = new StringBuilder();
            for (DayOfWeek day : availability) {
                sb.append(day.name()).append(";");
            }
            return sb.length() > 0 ? sb.substring(0, sb.length() - 1) : "";
        }

        public static Employee fromFileString(String line) {
            String[] parts = line.split(",");
            int id = Integer.parseInt(parts[0]);
            String name = parts[1];
            String position = parts[2];
            double salary = Double.parseDouble(parts[3]);
            
            Employee emp = new Employee(id, name, position, salary);
            
            if (parts.length > 4 && !parts[4].isEmpty()) {
                String[] days = parts[4].split(";");
                for (String day : days) {
                    emp.addAvailability(DayOfWeek.valueOf(day));
                }
            }
            
            return emp;
        }
    }

    private static class Shift {
        private Employee employee;
        private LocalTime startTime;
        private LocalTime endTime;
        private String role;

        public Shift(Employee employee, LocalTime startTime, LocalTime endTime, String role) {
            this.employee = employee;
            this.startTime = startTime;
            this.endTime = endTime;
            this.role = role;
        }

        public double getDuration() {
            return endTime.getHour() - startTime.getHour() + 
                  (endTime.getMinute() - startTime.getMinute()) / 60.0;
        }

        public double getCost() {
            return getDuration() * (employee.salary / 160); 
        }

        @Override
        public String toString() {
            return String.format("%s: %s - %s (%s) - $%.2f", 
                               employee.name, startTime, endTime, role, getCost());
        }
    }

    private void loadEmployeesFromFile() {
        try {
            if (!Files.exists(Paths.get(EMPLOYEE_FILE))) {
                Files.createFile(Paths.get(EMPLOYEE_FILE));
                nextEmployeeId = 1;
                return;
            }

            List<String> lines = Files.readAllLines(Paths.get(EMPLOYEE_FILE));
            for (String line : lines) {
                if (!line.trim().isEmpty()) {
                    Employee emp = Employee.fromFileString(line);
                    employees.add(emp);
                    if (emp.id >= nextEmployeeId) {
                        nextEmployeeId = emp.id + 1;
                    }
                }
            }
            
            if (employees.isEmpty()) {
                nextEmployeeId = 1;
            }
        } catch (IOException e) {
            System.out.println("Error loading employee data: " + e.getMessage());
            nextEmployeeId = 1;
        }
    }

    private void saveEmployeesToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(EMPLOYEE_FILE))) {
            for (Employee emp : employees) {
                writer.println(emp.toFileString());
            }
        } catch (IOException e) {
            System.out.println("Error saving employee data: " + e.getMessage());
        }
    }

    private void initializeSampleShifts() {
        if (employees.isEmpty()) return;
        
        LocalDate today = LocalDate.now();
        for (Employee emp : employees) {
            if (emp.isAvailable(today.getDayOfWeek())) {
                addShift(today, emp, LocalTime.of(9, 0), LocalTime.of(17, 0), emp.position);
            }
        }
    }

    public void employeeManagement() {
        System.out.println("\n=== Employee Schedule System ===");
        System.out.println("Logged in as: " + currentUsername + " (" + currentUserRole + ")");
        
        while (true) {
            System.out.println("\n1. Add Employee");
            System.out.println("2. Edit Employee");
            System.out.println("3. Remove Employee");
            System.out.println("4. Schedule Shift");
            System.out.println("5. View Schedule");
            System.out.println("6. View Employee Details");
            System.out.println("7. Back to Main Menu");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    if (!currentUserRole.equals("Manager")) {
                        System.out.println("Access denied! Only Managers can add employees.");
                        break;
                    }
                    addEmployee();
                    break;
                case 2:
                    if (!currentUserRole.equals("Manager")) {
                        System.out.println("Access denied! Only Managers can edit employees.");
                        break;
                    }
                    editEmployee();
                    break;
                case 3:
                    if (!currentUserRole.equals("Manager")) {
                        System.out.println("Access denied! Only Managers can remove employees.");
                        break;
                    }
                    removeEmployee();
                    break;
                case 4:
                    if (currentUserRole.equals("Guest")) {
                        System.out.println("Access denied! Guests cannot schedule shifts.");
                        break;
                    }
                    scheduleShift();
                    break;
                case 5:
                    viewSchedule();
                    break;
                case 6:
                    if (currentUserRole.equals("Guest")) {
                        System.out.println("Access denied! Guests cannot view employee details.");
                        break;
                    }
                    viewEmployeeDetails();
                    break;
                case 7:
                    return;
                case 0:
                    System.out.println("Exiting system. Goodbye!");
                    scanner.close();
                    System.exit(0);
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void addEmployee() {
        System.out.println("\n--- Add New Employee ---");
        
 String name = "";
while (true) {
    System.out.print("Enter employee name: ");
    name = scanner.nextLine().trim();
    
    if (name.isEmpty()) {
        System.out.println("Name cannot be empty. Please try again.");
        continue;
    }
    
    boolean valid = true;
    for (char c : name.toCharArray()) {
        if (!Character.isLetter(c) && !Character.isWhitespace(c)) {
            valid = false;
            break;
        }
    }
    
    if (!valid) {
        System.out.println("Name can only contain letters and spaces. Please try again.");
    } else {
        break;
    }
}
        
        String position = "";
        while (!position.equalsIgnoreCase("Manager") && 
               !position.equalsIgnoreCase("Staff") && 
               !position.equalsIgnoreCase("Guest")) {
            System.out.print("Enter position (Manager/Staff/Guest): ");
            position = scanner.nextLine();
            if (!position.equalsIgnoreCase("Manager") && 
                !position.equalsIgnoreCase("Staff") && 
                !position.equalsIgnoreCase("Guest")) {
                System.out.println("Invalid position. Please enter Manager, Staff, or Guest.");
            }
        }
        position = position.substring(0, 1).toUpperCase() + position.substring(1).toLowerCase();
        
        double salary = -1;
        while (salary < 0) {
            System.out.print("Enter monthly salary: ");
            try {
                salary = Double.parseDouble(scanner.nextLine());
                if (salary < 0) {
                    System.out.println("Salary cannot be negative. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid salary format. Please enter a number.");
            }
        }

        Employee emp = new Employee(nextEmployeeId++, name, position, salary);
        
        System.out.println("\nSet availability (select days, enter 0 when done):");
        System.out.println("1. Monday");
        System.out.println("2. Tuesday");
        System.out.println("3. Wednesday");
        System.out.println("4. Thursday");
        System.out.println("5. Friday");
        System.out.println("6. Saturday");
        System.out.println("7. Sunday");
        System.out.println("0. Done");
        
        Set<Integer> selectedDays = new HashSet<>();
        int dayChoice = -1;
        while (dayChoice != 0) {
            System.out.print("Enter day number (1-7) or 0 to finish: ");
            try {
                dayChoice = Integer.parseInt(scanner.nextLine());
                if (dayChoice == 0) {
                    if (selectedDays.isEmpty()) {
                        System.out.println("Employee must have at least one available day.");
                        dayChoice = -1;
                    }
                    continue;
                }
                if (dayChoice < 1 || dayChoice > 7) {
                    System.out.println("Please enter a number between 1 and 7.");
                    continue;
                }
                if (selectedDays.contains(dayChoice)) {
                    System.out.println("This day is already selected.");
                    continue;
                }
                selectedDays.add(dayChoice);
                emp.addAvailability(DayOfWeek.of(dayChoice));
                System.out.println("Added " + DayOfWeek.of(dayChoice));
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
        
        employees.add(emp);
        saveEmployeesToFile();
        System.out.println("Employee added successfully!");
    }

    private void editEmployee() {
        System.out.println("\n--- Edit Employee ---");
        if (employees.isEmpty()) {
            System.out.println("No employees to edit.");
            return;
        }
        
        viewEmployeeDetails();
        
        Employee emp = null;
        while (emp == null) {
            System.out.print("Enter employee ID to edit: ");
            try {
                int id = Integer.parseInt(scanner.nextLine());
                emp = findEmployeeById(id);
                if (emp == null) {
                    System.out.println("Employee not found! Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid ID format. Please enter a number.");
            }
        }
        
        System.out.println("\nCurrent details:");
        System.out.println(emp);
        System.out.print("Availability: ");
        emp.availability.forEach(day -> System.out.print(day + " "));
        System.out.println();
        
        int choice = -1;
        while (choice < 1 || choice > 5) {
            System.out.println("\nWhat would you like to edit?");
            System.out.println("1. Name");
            System.out.println("2. Position");
            System.out.println("3. Salary");
            System.out.println("4. Availability");
            System.out.println("5. Cancel");
            System.out.print("Enter choice (1-5): ");
            
            try {
                choice = Integer.parseInt(scanner.nextLine());
                if (choice < 1 || choice > 5) {
                    System.out.println("Please enter a number between 1 and 5.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
        
        switch (choice) {
            case 1:
                String newName = "";
                while (newName.trim().isEmpty()) {
                    System.out.print("Enter new name: ");
                    newName = scanner.nextLine();
                    if (newName.trim().isEmpty()) {
                        System.out.println("Name cannot be empty.");
                    }
                }
                emp.name = newName;
                break;
            case 2:
                String newPosition = "";
                while (!newPosition.equalsIgnoreCase("Manager") && 
                       !newPosition.equalsIgnoreCase("Staff") && 
                       !newPosition.equalsIgnoreCase("Guest")) {
                    System.out.print("Enter new position (Manager/Staff/Guest): ");
                    newPosition = scanner.nextLine();
                    if (!newPosition.equalsIgnoreCase("Manager") && 
                        !newPosition.equalsIgnoreCase("Staff") && 
                        !newPosition.equalsIgnoreCase("Guest")) {
                        System.out.println("Invalid position. Please enter Manager, Staff, or Guest.");
                    }
                }
                emp.position = newPosition.substring(0, 1).toUpperCase() + 
                             newPosition.substring(1).toLowerCase();
                break;
            case 3:
                double newSalary = -1;
                while (newSalary < 0) {
                    System.out.print("Enter new salary: ");
                    try {
                        newSalary = Double.parseDouble(scanner.nextLine());
                        if (newSalary < 0) {
                            System.out.println("Salary cannot be negative.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid salary format. Please enter a number.");
                    }
                }
                emp.salary = newSalary;
                break;
            case 4:
                editAvailability(emp);
                break;
            case 5:
                System.out.println("Edit cancelled.");
                return;
        }
        
        saveEmployeesToFile();
        System.out.println("Employee updated successfully!");
    }

    private void editAvailability(Employee emp) {
        System.out.println("\nCurrent availability:");
        emp.availability.forEach(day -> System.out.print(day + " "));
        System.out.println();
        
        int choice = -1;
        while (choice < 1 || choice > 3) {
            System.out.println("1. Add day");
            System.out.println("2. Remove day");
            System.out.println("3. Cancel");
            System.out.print("Enter choice (1-3): ");
            
            try {
                choice = Integer.parseInt(scanner.nextLine());
                if (choice < 1 || choice > 3) {
                    System.out.println("Please enter a number between 1 and 3.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
        
        if (choice == 3) return;
        
        int dayChoice = -1;
        while (dayChoice < 1 || dayChoice > 7) {
            System.out.println("\nSelect day:");
            System.out.println("1. Monday");
            System.out.println("2. Tuesday");
            System.out.println("3. Wednesday");
            System.out.println("4. Thursday");
            System.out.println("5. Friday");
            System.out.println("6. Saturday");
            System.out.println("7. Sunday");
            System.out.print("Enter day number (1-7): ");
            
            try {
                dayChoice = Integer.parseInt(scanner.nextLine());
                if (dayChoice < 1 || dayChoice > 7) {
                    System.out.println("Please enter a number between 1 and 7.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
        
        DayOfWeek day = DayOfWeek.of(dayChoice);
        
        if (choice == 1) {
            if (emp.availability.contains(day)) {
                System.out.println("This day is already in the availability list.");
            } else {
                emp.addAvailability(day);
                System.out.println("Added availability for " + day);
            }
        } else if (choice == 2) {
            if (!emp.availability.contains(day)) {
                System.out.println("This day is not in the availability list.");
            } else if (emp.availability.size() <= 1) {
                System.out.println("Cannot remove last available day. Employee must have at least one available day.");
            } else {
                emp.removeAvailability(day);
                System.out.println("Removed availability for " + day);
            }
        }
    }

    private void removeEmployee() {
        System.out.println("\n--- Remove Employee ---");
        if (employees.isEmpty()) {
            System.out.println("No employees to remove.");
            return;
        }
        
        viewEmployeeDetails();
        
        Employee emp = null;
        while (emp == null) {
            System.out.print("Enter employee ID to remove: ");
            try {
                int id = Integer.parseInt(scanner.nextLine());
                emp = findEmployeeById(id);
                if (emp == null) {
                    System.out.println("Employee not found! Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid ID format. Please enter a number.");
            }
        }
        
        System.out.println("\nYou are about to remove:");
        System.out.println(emp);
        System.out.print("Are you sure you want to proceed? (yes/no): ");
        String confirmation = scanner.nextLine().toLowerCase();
        
        if (!confirmation.equals("yes")) {
            System.out.println("Employee removal cancelled.");
            return;
        }
        
final Employee finalEmp = emp;

for (List<Shift> shifts : schedule.values()) {
    shifts.removeIf(shift -> shift.employee.id == finalEmp.id);
}

Iterator<Employee> iterator = employees.iterator();
while (iterator.hasNext()) {
    Employee e = iterator.next();
    if (e.id == emp.id) {
        iterator.remove();
        break;
    }
}
        
        saveEmployeesToFile();
        System.out.println("Employee removed successfully!");
    }

    private void reassignEmployeeIds() {
        Collections.sort(employees, Comparator.comparingInt(e -> e.id));
        nextEmployeeId = 1;
        for (Employee emp : employees) {
            emp.id = nextEmployeeId++;
        }
        nextEmployeeId = employees.isEmpty() ? 1 : employees.get(employees.size() - 1).id + 1;
    }

    private Employee findEmployeeById(int id) {
        for (Employee emp : employees) {
            if (emp.id == id) {
                return emp;
            }
        }
        return null;
    }

    public void addShift(LocalDate date, Employee emp, LocalTime start, LocalTime end, String role) {
        Shift shift = new Shift(emp, start, end, role);
        schedule.putIfAbsent(date, new ArrayList<>());
        schedule.get(date).add(shift);
    }

    public void scheduleShift() {
        System.out.println("\n--- Schedule New Shift ---");
        
        if (employees.isEmpty()) {
            System.out.println("No employees available. Please add employees first.");
            return;
        }
        
        LocalDate date = null;
        while (date == null) {
            System.out.print("Enter date (YYYY-MM-DD): ");
            try {
                date = LocalDate.parse(scanner.nextLine());
                if (date.isBefore(LocalDate.now())) {
                    System.out.println("Cannot schedule shifts in the past.");
                    date = null;
                }
            } catch (Exception e) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD format.");
            }
        }
        
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        List<Employee> availableEmployees = new ArrayList<>();
        
        System.out.println("\nAvailable Employees for " + dayOfWeek + ":");
        for (Employee emp : employees) {
            if (emp.isAvailable(dayOfWeek)) {
                availableEmployees.add(emp);
                System.out.println(emp);
            }
        }
        
        if (availableEmployees.isEmpty()) {
            System.out.println("No employees available on " + dayOfWeek);
            return;
        }
        
        Employee selectedEmp = null;
        while (selectedEmp == null) {
            System.out.print("Enter employee ID to schedule: ");
            try {
                int empId = Integer.parseInt(scanner.nextLine());
                selectedEmp = availableEmployees.stream()
                    .filter(e -> e.id == empId)
                    .findFirst()
                    .orElse(null);
                
                if (selectedEmp == null) {
                    System.out.println("Invalid employee ID or not available that day. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid ID format. Please enter a number.");
            }
        }
        
        LocalTime start = null;
        while (start == null) {
            System.out.print("Enter start time (HH:MM): ");
            try {
                start = LocalTime.parse(scanner.nextLine());
            } catch (Exception e) {
                System.out.println("Invalid time format. Please use HH:MM format.");
            }
        }
        
        LocalTime end = null;
        while (end == null) {
            System.out.print("Enter end time (HH:MM): ");
            try {
                end = LocalTime.parse(scanner.nextLine());
                if (end.isBefore(start)) {
                    System.out.println("End time cannot be before start time.");
                    end = null;
                }
            } catch (Exception e) {
                System.out.println("Invalid time format. Please use HH:MM format.");
            }
        }
        
        String role = "";
        while (role.trim().isEmpty()) {
            System.out.print("Enter role for this shift: ");
            role = scanner.nextLine();
            if (role.trim().isEmpty()) {
                System.out.println("Role cannot be empty.");
            }
        }
        
        addShift(date, selectedEmp, start, end, role);
        System.out.println("Shift scheduled successfully!");
    }

    public void viewSchedule() {
        System.out.println("\n--- Employee Schedule ---");
        
        if (schedule.isEmpty()) {
            System.out.println("No shifts scheduled yet.");
            return;
        }
        
        List<LocalDate> sortedDates = new ArrayList<>(schedule.keySet());
        Collections.sort(sortedDates);
        
        for (LocalDate date : sortedDates) {
            System.out.println("\n" + date.getDayOfWeek() + ", " + date);
            System.out.println("-------------------------");
            
            List<Shift> shifts = schedule.get(date);
            shifts.sort(Comparator.comparing(s -> s.startTime));
            
            for (Shift shift : shifts) {
                System.out.println(shift);
            }
            
            double dailyCost = shifts.stream().mapToDouble(Shift::getCost).sum();
            System.out.printf("Total cost for %s: $%.2f\n", date, dailyCost);
        }
    }

    public void viewEmployeeDetails() {
        System.out.println("\n--- Employee List ---");
        if (employees.isEmpty()) {
            System.out.println("No employees registered.");
            return;
        }
        
        for (Employee emp : employees) {
            System.out.println(emp.toString());
            System.out.print("Availability: ");
            emp.availability.forEach(day -> System.out.print(day + " "));
            System.out.println("\n");
        }
    }
}