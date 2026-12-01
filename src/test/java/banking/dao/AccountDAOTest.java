package banking.dao;

import banking.Account;
import banking.RegularCustomer;
import banking.SavingsAccount;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@ResourceLock(Resources.SYSTEM_PROPERTIES)
class AccountDAOTest extends TemporaryDatabaseTestSupport {
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    @Test
    void createsAccountAndPersistsIt() throws Exception {
        customerDAO.saveCustomer(customer("CUST-ACCOUNT-SAVE"));
        SavingsAccount account = account("ACC-SAVE", "125.50");

        accountDAO.saveAccount(account, "CUST-ACCOUNT-SAVE");

        Account retrieved = accountDAO.findByAccountNumber("ACC-SAVE");
        assertNotNull(retrieved);
        assertEquals("ACC-SAVE", retrieved.getAccountNumber());
        assertEquals(0, new BigDecimal("125.50").compareTo(retrieved.getBalance()));
        assertEquals("ACTIVE", retrieved.getStatus());
    }

    @Test
    void retrievesAccountByAccountNumber() throws Exception {
        saveCustomerAndAccount("CUST-ACCOUNT-GET", "ACC-GET", "250.00");

        Account retrieved = accountDAO.findByAccountNumber("ACC-GET");

        assertNotNull(retrieved);
        assertEquals("ACC-GET", retrieved.getAccountNumber());
        assertEquals(0, new BigDecimal("250.00").compareTo(retrieved.getBalance()));
    }

    @Test
    void updatesAccountBalance() throws Exception {
        saveCustomerAndAccount("CUST-ACCOUNT-BALANCE", "ACC-BALANCE", "90.00");

        accountDAO.updateBalance("ACC-BALANCE", new BigDecimal("345.67"));

        Account retrieved = accountDAO.findByAccountNumber("ACC-BALANCE");
        assertNotNull(retrieved);
        assertEquals(0, new BigDecimal("345.67").compareTo(retrieved.getBalance()));
    }

    @Test
    void updatesAccountStatus() throws Exception {
        saveCustomerAndAccount("CUST-ACCOUNT-STATUS", "ACC-STATUS", "90.00");

        accountDAO.updateStatus("ACC-STATUS", "SUSPENDED");

        Account retrieved = accountDAO.findByAccountNumber("ACC-STATUS");
        assertNotNull(retrieved);
        assertEquals("SUSPENDED", retrieved.getStatus());
    }

    @Test
    void retrievesOnlyAccountsLinkedToRequestedCustomer() throws Exception {
        customerDAO.saveCustomer(customer("CUST-LINKED-A"));
        customerDAO.saveCustomer(customer("CUST-LINKED-B"));
        accountDAO.saveAccount(account("ACC-LINKED-A1", "10.00"), "CUST-LINKED-A");
        accountDAO.saveAccount(account("ACC-LINKED-A2", "20.00"), "CUST-LINKED-A");
        accountDAO.saveAccount(account("ACC-LINKED-B1", "30.00"), "CUST-LINKED-B");

        Set<String> accountNumbers = accountDAO.findByCustomerId("CUST-LINKED-A").stream()
                .map(Account::getAccountNumber)
                .collect(Collectors.toSet());

        assertEquals(Set.of("ACC-LINKED-A1", "ACC-LINKED-A2"), accountNumbers);
    }

    private void saveCustomerAndAccount(String customerId, String accountNumber, String balance)
            throws Exception {
        customerDAO.saveCustomer(customer(customerId));
        accountDAO.saveAccount(account(accountNumber, balance), customerId);
    }

    private static RegularCustomer customer(String id) {
        return new RegularCustomer(
                id, "Casey", "Taylor", "3 Test Avenue", "555-0110",
                "casey@example.test", "ID-" + id, "1988-02-02");
    }

    private static SavingsAccount account(String number, String balance) {
        return new SavingsAccount(number, new BigDecimal(balance), "Central");
    }
}
