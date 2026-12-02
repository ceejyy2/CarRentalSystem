# WheelsGo - Car Rental Transaction Processing System

A desktop car rental system built with Java Swing (IntelliJ GUI Designer) for the CSOP01 final project at MSEUF, College of Informatics and Computing Studies. It has two roles, Admin and Cashier, that share one window but see different tabs.

## Features

### Admin
- **Car Information:** add cars (plate, brand, model, type, seats, transmission, rate per day) with a table of all cars. A plate number can only belong to one car.
- **Customers:** view all bookings and renters, total cars and total renters, and cancel a booking.
- **Payment Record:** view each renter's total, paid amount, balance and status (UNPAID, PARTIAL or PAID).

### Cashier
- **Bookings:** choose a car, enter renter details, pick the dates and extras, compute a quotation, and book. A car cannot be booked on overlapping dates.
- **Payments:** pay a renter's balance in full or in parts and get a payment receipt.
- **Customers:** view bookings and renters.

### Pricing
- Rental = rate per day x number of days
- Extras per day: Driver 1,000, Child Seat 100, GPS 150
- Cash payment gets a 10% discount

## Login

| Role    | Username | Password |
|---------|----------|----------|
| Admin   | admin    | 123      |
| Cashier | cashier  | 123      |

## OOP Concepts Used

- **Classes and objects:** Vehicle, Person, Renter, Booking, Payment, DataStore, Admin, LogIn
- **Constructors:** used to set up every model class and the GUI windows
- **Encapsulation:** private fields with getters
- **Inheritance:** Sedan, SUV, PickUp and SportsCar extend Vehicle; Renter extends Person
- **Abstraction:** abstract classes Vehicle and Person
- **Polymorphism:** each Vehicle subclass overrides getCarType(), and Renter overrides getDetails()

## GUI Components
Labels, text fields, password fields, text area, combo boxes, radio buttons, check boxes, tabbed pane, tables and dialog boxes (JOptionPane).

## Project Structure

| File | Purpose |
|------|---------|
| LogIn.java / LogIn.form | Login screen |
| Admin.java / Admin.form | Main window for Admin and Cashier |
| User.java | Opens the Cashier view |
| DataStore.java | Stores cars, bookings and payments while the program runs |
| Vehicle.java | Abstract Vehicle and its subclasses |
| Person.java | Abstract Person and Renter |
| Booking.java | Booking details, total computation, balance and status |
| Payment.java | Payment record |

## How to Run
1. Open the project in IntelliJ IDEA.
2. Run `LogIn.java`.
3. Log in as admin or cashier.

Note: data is stored in memory only, so it resets when the program is closed.

## Author
Clent Jyan Cantillana
Manuel S. Enverga University Foundation - College of Informatics and Computing Studies
