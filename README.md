# Healthpims
HEALTHFIRST PHARMACY INVENTORY MANAGEMENT SYSTEM
================================================

This is a university project 


ABOUT MY PROJECT
----------------
I created HealthFirst PIMS to help a pharmacy manage medicines, suppliers,
cashiers and sales. I made the system using Java in NetBeans and used MySQL
for the database.

There are two types of users:
Admin: manages the pharmacy information and views reports.
 Cashier: sells medicines, checks stock and generates bills.


SOFTWARE NEEDED
---------------
Java JDK
 Apache NetBeans
MySQL Server
MySQL Workbench


HOW TO SET UP THE DATABASE
--------------------------
1. Start MySQL Server.
2. Open MySQL Workbench.
3. Open the database.sql file that is included in this project.
4. Run the whole script by clicking the lightning-bolt button.
5. Refresh the Schemas section.
6. Check that the healthfirst_pims database is there.

The database should have these five tables:

 users
 suppliers
 medicines
 sales
 sale_items


HOW TO CONNECT THE DATABASE
---------------------
Open DatabaseConnection.java and check these details:

URL: jdbc:mysql://localhost:3306/healthfirst_pims
Username: root
Password: busisql@2316

The MySQL password may be different on another computer, so it must be changed
before running the system.


HOW TO RUN MY PROJECT
---------------------
1. Start MySQL Server first.
2. Open NetBeans.
3. Click File, then Open Project.
4. Select the Healthfirstpims project folder.
5. Wait for the project to finish loading.
6. Run Healthfirstpims.java, or click Run Project.
7. The login screen will open.


DEFAULT LOGIN DETAILS
---------------------
Admin login:
Username: admin
Password: admin123

Cashier login:
Username: cashier
Password: cash123


WHAT THE ADMIN CAN DO
---------------------
After logging in as Admin, the Admin Dashboard opens. The admin can:

- Add, update, delete and view medicines.
- Add, update, delete and view suppliers.
- Add, update, delete and view cashier accounts.
- Check medicine stock.
- View all four reports.
- Log out and go back to the login screen.

The four reports are:

1. Sales Report
2. Item-Wise Report
3. Low Stock Report
4. Expiry Report


WHAT THE CASHIER CAN DO
-----------------------
After logging in as Cashier, the Cashier Dashboard opens. The cashier can:

- View available medicines.
- Check medicine stock.
- Add medicines to the cart.
- Remove an item from the cart.
- Clear the whole cart.
- Complete a sale.
- Generate a customer bill.
- Log out and go back to the login screen.


HOW TO MAKE A SALE
------------------
1. Log in using the cashier details.
2. Open the Point of Sale screen.
3. Select a medicine.
4. Enter or select the quantity.
5. Click Add to Cart.
6. Add more medicines if needed.
7. Check the total amount.
8. Click Checkout.
9. The sale will be saved, the stock will be updated and the bill will show.


IMPORTANT NOTES
---------------
 All fields must be filled in before saving information.
 A cashier cannot use the Admin pages.
 The system will not sell more stock than what is available.
 Suppliers or users linked to other records may not be deleted.
 The Sales and Item-Wise reports need completed sales before they show data.
 Password hashing was not required for this assignment, so the sample login
  details are stored as normal text in the database.


COMMON ERRORS
-------------
Unknown database:
Make sure database.sql was run and the database is called healthfirst_pims.

Access denied for user root:
Check the MySQL username and password in DatabaseConnection.java.

Communications link failure:
Make sure MySQL Server is running and the port is 3306.

MySQL driver not found:
Check that mysql-connector-j is included in the pom.xml file, then reload the
Maven project.

Report is empty:
Add test data or complete a sale first. For the Low Stock Report, add a
medicine with low quantity. For the Expiry Report, add a medicine that expires
soon.



SCREENSHOTS INCLUDED
 Login Screen
 Admin Dashboard showing the tabs
 Manage Medicines screen with data
 Cashier POS screen with items in the cart
 Generated Bill window
 Sales Report
 Item-Wise Report
 Low Stock Report
 Expiry Report



