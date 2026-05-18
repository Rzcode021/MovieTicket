# Movie Ticket Booking System

A robust, premium-designed desktop Java application for managing and booking movie tickets. Built with a focus on clean architecture, the system provides separate dedicated portals for Administrators (theater staff) and Users (customers).

---

## 💻 What We Use & Why We Use It

### **Core Technologies**
* **Java (JDK 21):** Used as the core programming language for its robust object-oriented features, platform independence, and strong type safety.
* **Java Swing & AWT:** Used for building the Graphical User Interface (GUI). While older than JavaFX, Swing remains a highly reliable, standard part of the JDK that requires no external heavy dependencies, making it perfect for lightweight desktop applications.
* **MySQL 8.0:** Chosen as the relational database. It is highly reliable, supports complex joins, and enforces ACID compliance—which is critical when handling financial transactions and preventing double-booking of seats.
* **JDBC (Java Database Connectivity):** The standard Java API for connecting to the database. We use `PreparedStatement` interfaces to prevent SQL injection attacks.

### **Design Patterns (The Logic)**
1. **DAO (Data Access Object) Pattern:** 
   * **Why we use it:** It separates the UI (views) from the database queries. Instead of putting `SELECT *` inside a button click, the button calls `MovieDao.getAllMovies()`. This makes the code highly modular, easy to read, and allows us to swap databases in the future without rewriting the UI.
2. **MVC (Model-View-Controller) Architecture:**
   * **Model:** The plain Java objects (POJOs) like `Movie.java`, `User.java`, `Show.java`. They hold the data structure.
   * **View:** The Swing GUI panels (`LoginUI`, `SeatSelectionUI`).
   * **Controller/Logic:** Handled by the DAOs and ActionListeners that bridge the Views to the Models.
3. **Singleton Pattern:**
   * **Why we use it:** Used in `DatabaseConnection.java` to ensure that only *one* single database connection instance is created and shared across the entire application, preventing memory leaks and database connection limits.

---

## 🔄 Page Navigation & Connection Flow

The application is built using a **CardLayout** system inside a main `JFrame`. Instead of opening dozens of multiple windows (which is bad for UX), the system dynamically swaps "Panels" inside a single main window to simulate a modern web-app experience.

### 1. Authentication Flow
* **`Main.java`** launches the app and immediately displays **`LoginUI`**.
* **`LoginUI`** checks credentials via `UserDao`. 
  * If the user is an `ADMIN`, it routes to **`AdminDashboardUI`**.
  * If the user is a `USER`, it routes to **`UserDashboardUI`**.
* *Side Routes:* From `LoginUI`, users can navigate to **`RegisterUI`** (to create an account) or **`ForgotPasswordUI`** (to reset passwords), both of which route back to `LoginUI` upon completion.

### 2. Admin Flow (`AdminDashboardUI`)
The Admin Dashboard contains a persistent left-side navigation menu. Clicking a menu item swaps the main content panel to one of the following:
* **`ManageMoviesUI`**: CRUD operations for the movie catalog.
* **`ManageTheatersUI`**: Add and manage theaters and their physical screens/seating capacity.
* **`ManageShowsUI`**: The core logic center for admins. Maps a `Movie` to a `Screen` at a specific `Date/Time` with a set `Ticket Price`.
* **`ViewBookingsUI`**: A master table displaying every ticket booked across the entire system.
* **`AnalyticsUI`**: Calculates total revenue, tickets sold, and active bookings.

### 3. User Booking Flow (`UserDashboardUI`)
The User Dashboard follows a linear, step-by-step transaction flow:
1. **`BrowseMoviesUI`**: The default screen. Shows all movies currently playing. Clicking a movie passes the `Movie` object to...
2. **`SelectShowUI`**: Displays all scheduled shows for the selected movie. Users can filter by date. Selecting a show passes the `Show` object to...
3. **`SeatSelectionUI`**: Generates a dynamic visual grid of seats based on the Screen's capacity. Queries `BookingDao` to lock out already booked seats. Selecting seats passes the `selectedSeats` array and calculated total to...
4. **`PaymentUI`**: Simulates a payment gateway. Upon clicking "Pay", it triggers the `BookingDao` transaction to insert the booking into the database. Upon success, routes to...
5. **`BookingConfirmationUI`**: Displays the final ticket details and uses `PDFGenerator.java` to export a `.txt` receipt to the local disk.
* *Side Routes:* Users can use the side menu to visit **`MyBookingsUI`** (to view/cancel their history) or **`UserProfileUI`** (to update passwords/names).

---

## ⚙️ Core Logic Highlights
* **Concurrency / Double Booking Prevention:** Handled at the database level. During payment, `BookingDao.createBooking()` uses a SQL Transaction (`conn.setAutoCommit(false)`). It inserts the booking and the selected seats. If another user booked the exact same seat a millisecond earlier, the database throws an error, the transaction rolls back, and the user is safely returned to the seat selection screen.
* **UI Theming:** Centralized in `UITheme.java`. Every single component references this file. This allowed us to instantly switch from a Dark Theme to a Premium Light Theme simply by changing the RGB values in one single file.

---

## 🚀 How to Run
1. Ensure **MySQL** is running and execute the provided `database.sql` script to create the schema.
2. Ensure you are using **JDK 21**.
3. Compile the project with the `mysql-connector-java.jar` in your classpath.
4. Run `com.moviebooking.Main`.
