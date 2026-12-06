TRAVEL ITINERARY & TRIP PLANNER SYSTEM  (easy version, world-wide, console)

HOW TO RUN  (always compile ALL files together)
  javac *.java
  java Main        <- terminal version
  java GuiMain     <- GUI version (Swing, same data and same checks)
Data is saved automatically in the "data" folder (users.txt, trips.txt, items.txt).

HOW THE PROGRAM WORKS
  Main -> Auth (register / login / forgot password) -> Dashboard (trips) -> Feature classes (inside a trip)
  Feature.java is the PARENT of all trip features. It has the full CRUD code (View, Add, Edit, Delete).
  Every feature class only says its title, its field names and what kind of value each field is.

SIR'S 10 FEATURES -> EACH ONE HAS ITS OWN CLASS FILE
   1  Registration & Login .......... Auth.java
   2  Create and Manage Trips ....... Dashboard.java
   3  Add Multiple Destinations ..... DestinationMenu.java
   4  Day-Wise Travel Itinerary ..... ItineraryMenu.java
   5  Trip Budget Planning .......... BudgetMenu.java
   6  Expense Tracking .............. ExpenseMenu.java
   7  Accommodation & Transport ..... BookingMenu.java (used two times)
   8  Packing Checklist ............. PackingMenu.java
   9  Travel Notes & Reminders ...... NoteMenu.java
  10  Trip Summary & Expense Report . ReportMenu.java

REAL-LIFE FEATURES (compared with trip planner apps like Wanderlog and TripIt)
  Search my trips (name, city, country) ...... Dashboard.java  (Dashboard 5)
  Cost per person ............................ ExpenseMenu.java (Expense menu 6)
  Budget alert (80% / over budget) ........... Trip.java, ExpenseMenu.java
  Reminders shown after login ................ Dashboard.java, NoteMenu.java
  Day-wise plan sorted by time, report file .. ItineraryMenu.java, ReportMenu.java
  Guest mode, popular destinations, 12 currencies, international phone numbers

BOARD REQUIREMENTS -> WHERE
  Registration then Login ............ Auth.java (Home: 1 Register, 2 Login)
  Forgot password + OTP .............. Auth.java (OTP is shown on screen = demo)
  Email / Phone must be valid ........ Util.java (checkEmail, checkPhone)
  Password U, L, N, S ................ Util.java (checkPassword), saved as SHA-256 hash
  Create / Read / Update / Delete .... Feature.java (all trip features), Dashboard.java (trips, profile)
  File handle ........................ Data.java (txt files)
  Back option ........................ every menu has 0 = Back / Logout / Exit;
                                       in a form type 0 at the first question to go back
  Home page, Login as Guest, Logout .. Main.java, Dashboard.java (guest data is NOT saved)
  Terminal first, GUI later .......... Console.java + Main / Dashboard / Feature = screen part.
                                       Data, Trip, User, Auth logic, Util = reusable in GUI.

OTHER FILES
  Feature.java ... parent of all trip features (CRUD)     Trip.java ... trip data + money calculation
  User.java ...... user data (private fields)             Data.java ... load / save txt files
  Console.java ... keyboard input and menus               Util.java ... checks, hash, money + InvalidInputException

JAVA OOP CONCEPTS -> WHERE
  Loops ................ while(true) in menus and input, for / for-each everywhere
  Classes & Objects .... User, Trip (objects made with new), 9 feature objects in Dashboard
  Inheritance .......... DestinationMenu ... ReportMenu extends Feature
  Overriding ........... title(), type(), labels(), kinds(), check(), extra() in every feature class
  Polymorphism ......... Dashboard: FEATURES[i].run(trip) - the right feature class runs
  Abstraction .......... abstract class Feature (abstract title())
  Overloading .......... Console.text(prompt) / text(prompt, cur), User() / User(id, ...) constructors
  Encapsulation ........ User.java: private fields + getters / setters
  File handling ........ Data.java (Files.readAllLines, Files.write), ReportMenu (Files.writeString)
  Exception handling ... try/catch in Data, Console, Util, Auth, ReportMenu, Dashboard;
                         own exception InvalidInputException (thrown by Util.check..., caught in Auth / Feature)

BACK OPTION
  Every menu has "0. Back". At any question (register, login, forgot password, trips, features) you can type  back  to go to the previous menu.

GUI VERSION (Swing) - 3 extra files, nothing of the terminal version was changed
  GuiMain.java      window, Home, Register, Login, Forgot password
  GuiDashboard.java trips table (create / open / edit / delete / search), profile
  GuiFeature.java   one tab inside a trip. ONE class for all 9 features (uses labels() and kinds() of Feature)
  Back = the "Back" button on every screen, "Cancel" in every small window.
