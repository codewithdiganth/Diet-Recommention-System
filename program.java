import java.util.ArrayList;
import java.util.Scanner;

enum Gender { MALE, FEMALE }

enum ActivityLevel {
    SEDENTARY(1.2), MODERATE(1.55), ACTIVE(1.725);

    private final double factor;
    ActivityLevel(double factor) { this.factor = factor; }
    public double getFactor() { return factor; }
}

enum BMICategory { UNDERWEIGHT, NORMAL, OVERWEIGHT, OBESE }

/** Module 2 & 3: parent class holding basic details. */
class Person {
    protected int userId;
    protected String name;
    protected int age;
    protected Gender gender;

    public Person() {                       // default constructor
        this(0, "Unknown", 18, Gender.MALE);
    }

    public Person(int userId, String name, int age, Gender gender) {
        this.userId = userId;
        this.name = name;
        this.age = age;
        this.gender = gender;
    }

    public int getUserId() { return userId; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public Gender getGender() { return gender; }

    public void displayDetails() {          // overridden in User
        System.out.println("ID: " + userId + " | Name: " + name + " | Age: " + age + " | " + gender);
    }
}

/** Child class: adds health data to Person. */
class User extends Person {
    public static final Scanner INPUT = new Scanner(System.in);

    private double height;                  // cm
    private double weight;                  // kg
    private ActivityLevel activity = ActivityLevel.SEDENTARY;
    private Double bmiValue;                // wrapper class
    private BMICategory category;
    private DietPlan dietPlan;

    public User() {
        super();
    }

    public User(int userId, String name, int age, Gender gender) {
        super(userId, name, age, gender);
    }

    public void inputHealthDetails() {
        System.out.print("Height (cm): ");
        height = Double.parseDouble(INPUT.nextLine().trim());
        System.out.print("Weight (kg): ");
        weight = Double.parseDouble(INPUT.nextLine().trim());
        System.out.print("Activity (1-Sedentary 2-Moderate 3-Active): ");
        int a = Integer.parseInt(INPUT.nextLine().trim());
        if (a < 1 || a > 3) {
            throw new IllegalArgumentException("Activity must be 1, 2 or 3");
        }
        activity = ActivityLevel.values()[a - 1];
    }

    /** BMI = weight(kg) / height(m)^2 */
    public double calculateBMI() {
        double metres = height / 100;
        return weight / (metres * metres);
    }

    public double getHeight() { return height; }
    public double getWeight() { return weight; }
    public ActivityLevel getActivity() { return activity; }
    public Double getBmiValue() { return bmiValue; }
    public BMICategory getCategory() { return category; }
    public DietPlan getDietPlan() { return dietPlan; }

    public void setBmi(Double bmi, BMICategory category) {
        this.bmiValue = bmi;
        this.category = category;
    }

    public void setDietPlan(DietPlan plan) { this.dietPlan = plan; }

    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Height: " + height + " cm | Weight: " + weight + " kg | Activity: " + activity);
    }
}

/** Stores one diet recommendation. */
class DietPlan {
    private Integer calorieRequirement;     // wrapper class
    private String breakfast, lunch, dinner;

    public DietPlan() {
        this(0, "-", "-", "-");
    }

    public DietPlan(Integer calories, String breakfast, String lunch, String dinner) {
        this.calorieRequirement = calories;
        this.breakfast = breakfast;
        this.lunch = lunch;
        this.dinner = dinner;
    }

    public Integer getCalorieRequirement() { return calorieRequirement; }

    public void displayDietPlan() {
        System.out.println("Daily calories : " + calorieRequirement + " kcal");
        System.out.println("Breakfast      : " + breakfast);
        System.out.println("Lunch          : " + lunch);
        System.out.println("Dinner         : " + dinner);
    }
}

/** Checked custom exception. */
class InvalidHealthDataException extends Exception {
    public InvalidHealthDataException(String message) {
        super(message);
    }
}

interface DietOperations {
    void analyzeHealth();
    void recommendDiet();
}

/** Core logic. Implements the interface. */
class DietAnalyzer implements DietOperations {
    private User user;

    public void setUser(User user) { this.user = user; }

    public void validateHealthData(double height, double weight) throws InvalidHealthDataException {
        // "!(in range)" also rejects NaN
        if (!(height >= 50 && height <= 250)) {
            throw new InvalidHealthDataException("Height must be 50-250 cm");
        }
        if (!(weight >= 20 && weight <= 300)) {
            throw new InvalidHealthDataException("Weight must be 20-300 kg");
        }
    }

    @Override
    public void analyzeHealth() {
        Double bmi = user.calculateBMI();       // autoboxing: double -> Double
        double value = bmi;                     // unboxing: Double -> double
        BMICategory category;
        if (value < 18.5) category = BMICategory.UNDERWEIGHT;
        else if (value < 25) category = BMICategory.NORMAL;
        else if (value < 30) category = BMICategory.OVERWEIGHT;
        else category = BMICategory.OBESE;
        user.setBmi(bmi, category);
    }

    @Override
    public void recommendDiet() {
        // Mifflin-St Jeor formula (for adults)
        double bmr = 10 * user.getWeight() + 6.25 * user.getHeight() - 5 * user.getAge()
                + (user.getGender() == Gender.MALE ? 5 : -161);
        int calories = (int) Math.round(bmr * user.getActivity().getFactor());
        DietPlan plan;
        switch (user.getCategory()) {
            case UNDERWEIGHT:
                plan = new DietPlan(calories + 300, "Paratha, milk, banana",
                        "Rice, dal, paneer, curd", "Roti, vegetable curry, nuts");
                break;
            case NORMAL:
                plan = new DietPlan(calories, "Idli/dosa, sambar, fruit",
                        "Rice, roti, dal, vegetables", "Roti, sabzi, curd");
                break;
            case OVERWEIGHT:
                plan = new DietPlan(calories - 300, "Oats upma, fruit",
                        "Roti, dal, salad, vegetables", "Vegetable soup, roti, sprouts");
                break;
            default:
                plan = new DietPlan(calories - 500, "Ragi porridge, sprouts",
                        "Millet, dal, large salad", "Soup, vegetables, paneer/egg");
        }
        user.setDietPlan(plan);
    }
}

class BMICalculationThread implements Runnable {
    private final DietOperations operations;

    public BMICalculationThread(DietOperations operations) { this.operations = operations; }

    @Override
    public void run() {
        System.out.println("[" + Thread.currentThread().getName() + "] calculating BMI...");
        operations.analyzeHealth();
    }
}

class DietRecommendationThread implements Runnable {
    private final DietOperations operations;
    private final Thread bmiThread;

    public DietRecommendationThread(DietOperations operations, Thread bmiThread) {
        this.operations = operations;
        this.bmiThread = bmiThread;
    }

    @Override
    public void run() {
        try {
            System.out.println("[" + Thread.currentThread().getName() + "] waiting for BMI...");
            bmiThread.join();                    // diet depends on BMI
            operations.recommendDiet();
            System.out.println("[" + Thread.currentThread().getName() + "] diet plan ready");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

class Program {
    private static final ArrayList<User> users = new ArrayList<>();
    private static boolean running = true;

    public static void main(String[] args) {
        System.out.println("Default constructor demo:");
        new User().displayDetails();
        while (running) {
            showMenu();
            try {
                handleMenuChoice(Integer.parseInt(User.INPUT.nextLine().trim()));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    static void showMenu() {
        System.out.println("\n===== DIET RECOMMENDATION SYSTEM =====");
        System.out.println("1. Add user\n2. Individual diet report\n3. Summary of all users\n4. Exit");
        System.out.print("Choice: ");
    }

    static void handleMenuChoice(int choice) {
        switch (choice) {
            case 1: addUser(); break;
            case 2: showReport(); break;
            case 3: showSummary(); break;
            case 4: running = false; System.out.println("Goodbye!"); break;
            default: System.out.println("Invalid choice.");
        }
    }

    private static User findUser(int id) {
        for (User u : users) {
            if (u.getUserId() == id) return u;
        }
        return null;
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        return User.INPUT.nextLine().trim();
    }

    private static void addUser() {
        try {
            int id = Integer.parseInt(ask("User ID: "));
            if (findUser(id) != null) {
                System.out.println("ID already exists.");
                return;
            }
            String name = ask("Name: ");
            int age = Integer.parseInt(ask("Age (18-100): "));
            if (age < 18 || age > 100) {
                System.out.println("This system supports adults aged 18-100.");
                return;
            }
            Gender gender = Gender.valueOf(ask("Gender (male/female): ").toUpperCase());

            User user = new User(id, name, age, gender);
            user.inputHealthDetails();

            DietAnalyzer analyzer = new DietAnalyzer();
            analyzer.validateHealthData(user.getHeight(), user.getWeight());
            analyzer.setUser(user);

            DietOperations operations = analyzer;    // interface reference
            Thread bmiCalculationThread =
                    new Thread(new BMICalculationThread(operations), "BMI-Thread");
            Thread dietRecommendationThread =
                    new Thread(new DietRecommendationThread(operations, bmiCalculationThread), "Diet-Thread");
            bmiCalculationThread.start();
            dietRecommendationThread.start();
            dietRecommendationThread.join();         // main waits for result

            users.add(user);
            System.out.println("User added successfully.");
        } catch (InvalidHealthDataException e) {
            System.out.println("Invalid health data: " + e.getMessage());
        } catch (IllegalArgumentException e) {       // also covers NumberFormatException
            System.out.println("Invalid input, user not added.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            System.out.println("(finally) Add-user operation finished.");
        }
    }

    private static void showReport() {
        try {
            User user = findUser(Integer.parseInt(ask("User ID: ")));
            if (user == null) {
                System.out.println("User not found.");
                return;
            }
            Person person = user;                    // parent reference
            person.displayDetails();                 // runs User's version
            System.out.printf("BMI: %.2f (%s)%n", user.getBmiValue(), user.getCategory());
            user.getDietPlan().displayDietPlan();
        } catch (NumberFormatException e) {
            System.out.println("ID must be a number.");
        }
    }

    private static void showSummary() {
        if (users.isEmpty()) {
            System.out.println("No users yet.");
            return;
        }
        System.out.printf("%-6s%-15s%-8s%-14s%s%n", "ID", "Name", "BMI", "Category", "kcal");
        for (User u : users) {
            System.out.printf("%-6d%-15s%-8.2f%-14s%d%n", u.getUserId(), u.getName(),
                    u.getBmiValue(), u.getCategory(), u.getDietPlan().getCalorieRequirement());
        }
    }
}
