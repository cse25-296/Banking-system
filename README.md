# Banking System

A desktop banking application for customer and bank-staff account management.

## Technologies Used

- Java 25
- JavaFX
- Maven
- SQLite
- JDBC

## Running the Application Using GitHub Codespaces

1. Open the [Banking System GitHub repository](https://github.com/cse25-296/Banking-system).
2. Select **Code**, then **Codespaces**.
3. Select **Create codespace on main**.
4. Wait for the development container to finish setting up.
5. Java 25, Maven, and the required JavaFX desktop and noVNC system dependencies are configured automatically.
6. Open the **Ports** tab.
7. Locate port **6080**.
8. Open port 6080 in a browser.
9. On the noVNC page, select **Connect**.
10. Open the Codespaces terminal.
11. From the repository directory, run:

    ```sh
    ./run-banking.sh
    ```

The Banking System JavaFX login window should appear in the remote desktop.

## Database

The application uses SQLite and the existing `banking.db` file. Sample records
are not automatically created each time the application starts.

## Presentation Accounts

The submitted demonstration database contains 10 fictional users (8 customers
and 2 bank staff), 10 linked accounts, and 21 transactions.

The demonstration login credentials are provided in
`presentation-demo-credentials.txt`.

## Testing

Run the project's automated tests with:

```sh
mvn clean test
```

## DAO Testing

The Data Access Object (DAO) layer is responsible for communicating with the SQLite database. DAO tests check that the application can save, retrieve, and update data correctly.

### Running DAO Tests

Run these commands from the project root directory:

**CustomerDAO Test**

```sh
mvn test -Dtest=CustomerDAOTest
```

**AccountDAO Test**

```sh
mvn test -Dtest=AccountDAOTest
```

**UserDAO Test**

```sh
mvn test -Dtest=UserDAOTest
```

**AuditDAO Test**

```sh
mvn test -Dtest=AuditDAOTest
```

**Run all DAO tests together**

```sh
mvn test -Dtest="*DAOTest"
```

**Run the complete test suite**

```sh
mvn clean test
```

### DAO Test Coverage

| Test class | What it checks |
| --- | --- |
| `CustomerDAOTest` | Saving, retrieving, updating, and handling a customer that does not exist |
| `AccountDAOTest` | Creating and retrieving accounts, updating balances and status, and retrieving accounts by customer |
| `UserDAOTest` | Saving and retrieving users, handling invalid usernames, verifying passwords, and ensuring passwords are not stored as plain text |
| `AuditDAOTest` | Saving and retrieving audit events and checking their recorded details |

The DAO tests use temporary SQLite test databases to isolate test data from the application's `banking.db` presentation database.

## System Testing

The Banking System was manually tested using the JavaFX graphical user interface. The following tests were performed:

| Test | Expected Result | Actual Result |

| Customer Login | Customer dashboard opens with valid credentials. | Tested successfully. |
| Staff Login | Staff dashboard opens with valid credentials. | Tested successfully. |
| Deposit | Account balance increases correctly. | Tested successfully. |
| Fund Transfer | Funds are transferred to the destination account. | Tested successfully. |
| Transaction History | Transaction records are displayed correctly. | Tested successfully. |
| Database Persistence | Changes remain saved after restarting the application. | Tested successfully. |