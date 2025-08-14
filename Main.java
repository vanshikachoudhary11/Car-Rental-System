import java.util.*;

// ------------------- Abstract Car Class -------------------
abstract class Car {
    private String carId;
    private String brand;
    private String model;
    private double rentalRatePerDay;
    private boolean isAvailable;

    public Car(String carId, String brand, String model, double rate) {
        this.carId = carId;
        this.brand = brand;
        this.model = model;
        this.rentalRatePerDay = rate;
        this.isAvailable = true;
    }

    public String getCarId() {
        return carId;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public double getRentalRatePerDay() {
        return rentalRatePerDay;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailability(boolean status) {
        this.isAvailable = status;
    }

    public abstract void displayInfo();
}

// ------------------- EconomyCar -------------------
class EconomyCar extends Car {
    public EconomyCar(String carId, String brand, String model, double rate) {
        super(carId, brand, model, rate);
    }

    @Override
    public void displayInfo() {
        System.out.println("[Economy] ID: " + getCarId() + " | " + getBrand() + " " + getModel() + " - $" + getRentalRatePerDay() + "/day");
    }
}

// ------------------- LuxuryCar -------------------
class LuxuryCar extends Car {
    public LuxuryCar(String carId, String brand, String model, double rate) {
        super(carId, brand, model, rate);
    }

    @Override
    public void displayInfo() {
        System.out.println("[Luxury] ID: " + getCarId() + " | " + getBrand() + " " + getModel() + " - $" + getRentalRatePerDay() + "/day");
    }
}

// ------------------- Customer -------------------
class Customer {
    private String customerId;
    private String name;
    private String licenseNumber;

    public Customer(String customerId, String name, String licenseNumber) {
        this.customerId = customerId;
        this.name = name;
        this.licenseNumber = licenseNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }
}

// ------------------- Rental -------------------
class Rental {
    private Car car;
    private Customer customer;
    private int numberOfDays;

    public Rental(Car car, Customer customer, int numberOfDays) {
        this.car = car;
        this.customer = customer;
        this.numberOfDays = numberOfDays;
        this.car.setAvailability(false);
    }

    public Car getCar() {
        return car;
    }

    public Customer getCustomer() {
        return customer;
    }

    public int getNumberOfDays() {
        return numberOfDays;
    }

    public double calculateRentalCharge() {
        return car.getRentalRatePerDay() * numberOfDays;
    }

    public void printInvoice() {
        System.out.println("\n--- Rental Invoice ---");
        System.out.println("Customer: " + customer.getName());
        System.out.println("Car: " + car.getBrand() + " " + car.getModel());
        System.out.println("Days: " + numberOfDays);
        System.out.printf("Total Charge: $%.2f\n", calculateRentalCharge());
    }

    public void returnCar() {
        car.setAvailability(true);
    }
}

// ------------------- CarRentalSystem -------------------
class CarRentalSystem {
    private List<Car> cars;
    private List<Customer> customers;
    private List<Rental> rentals;

    public CarRentalSystem() {
        cars = new ArrayList<>();
        customers = new ArrayList<>();
        rentals = new ArrayList<>();
    }

    public void addCar(Car car) {
        cars.add(car);
    }

    public void addCustomer(Customer customer) {
        customers.add(customer);
    }

    public void listAvailableCars() {
        System.out.println("\n--- Available Cars ---");
        boolean found = false;
        for (Car car : cars) {
            if (car.isAvailable()) {
                car.displayInfo();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No cars are currently available.");
        }
    }

    public void listCustomerIds() {
        System.out.println("\n--- Registered Customers ---");
        for (Customer cust : customers) {
            System.out.println("ID: " + cust.getCustomerId() + " | Name: " + cust.getName());
        }
    }

    public Car getCarById(String carId) {
        for (Car car : cars) {
            if (car.getCarId().equalsIgnoreCase(carId)) {
                return car;
            }
        }
        return null;
    }

    public Customer getCustomerById(String customerId) {
        for (Customer cust : customers) {
            if (cust.getCustomerId().equalsIgnoreCase(customerId)) {
                return cust;
            }
        }
        return null;
    }

    public void rentCar(Scanner scanner) {
        // Filter available cars first
        List<Car> availableCars = new ArrayList<>();
        for (Car car : cars) {
            if (car.isAvailable()) {
                availableCars.add(car);
            }
        }

        System.out.println("\n--- Available Cars ---");
        if (availableCars.isEmpty()) {
            System.out.println("No cars are currently available.");
            return;
        }

        for (Car car : availableCars) {
            car.displayInfo();
        }

        System.out.print("Enter Car ID to Rent: ");
        String carId = scanner.next();

        Car selectedCar = getCarById(carId);
        if (selectedCar == null) {
            System.out.println("❌ Car ID not found.");
            return;
        }

        if (!selectedCar.isAvailable()) {
            System.out.println("❌ Car ID " + carId + " is already rented.");
            return;
        }

        listCustomerIds();
        System.out.print("Enter Customer ID: ");
        String customerId = scanner.next();
        Customer customer = getCustomerById(customerId);

        if (customer == null) {
            System.out.println("❌ Customer ID not found.");
            return;
        }

        System.out.print("Enter Number of Days: ");
        int days = scanner.nextInt();

        Rental rental = new Rental(selectedCar, customer, days);
        rentals.add(rental);
        rental.printInvoice();
    }

    public void returnCar(String carId) {
        for (Rental rental : rentals) {
            if (rental.getCar().getCarId().equalsIgnoreCase(carId)) {
                if (!rental.getCar().isAvailable()) {
                    rental.returnCar();
                    System.out.println("✅ Car " + carId + " returned successfully.");
                    rental.printInvoice();
                } else {
                    System.out.println("⚠️ Car " + carId + " has already been returned.");
                }
                return;
            }
        }
        System.out.println("❌ Rental not found for Car ID: " + carId);
    }
}

// ------------------- Main -------------------
public class Main {
    public static void main(String[] args) {
        CarRentalSystem system = new CarRentalSystem();

        // Add sample cars
        system.addCar(new EconomyCar("1", "Toyota", "Yaris", 40));
        system.addCar(new LuxuryCar("2", "BMW", "X5", 120));
        system.addCar(new EconomyCar("3", "Honda", "Civic", 50));
        system.addCar(new LuxuryCar("4", "Mercedes", "E-Class", 150));

        // Add sample customers
        system.addCustomer(new Customer("1", "Alice", "DL12345"));
        system.addCustomer(new Customer("2", "Bob", "DL67890"));

        Scanner scanner = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n=== Car Rental Menu ===");
            System.out.println("1. List Available Cars");
            System.out.println("2. Rent a Car");
            System.out.println("3. Return a Car");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    system.listAvailableCars();
                    break;
                case 2:
                    system.rentCar(scanner);
                    break;
                case 3:
                    System.out.print("Enter Car ID to Return: ");
                    String returnId = scanner.next();
                    system.returnCar(returnId);
                    break;
                case 4:
                    System.out.println("✅ Thank you for using the Car Rental System!");
                    break;
                default:
                    System.out.println("❌ Invalid choice. Please try again.");
            }
        } while (choice != 4);

        scanner.close();
    }
}
