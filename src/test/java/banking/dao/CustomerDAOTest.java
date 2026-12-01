package banking.dao;

import banking.Customer;
import banking.RegularCustomer;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.*;

@ResourceLock(Resources.SYSTEM_PROPERTIES)
class CustomerDAOTest extends TemporaryDatabaseTestSupport {
    private final CustomerDAO customerDAO = new CustomerDAO();

    @Test
    void savesCustomerToTemporaryDatabase() throws Exception {
        Customer customer = customer("CUST-SAVE");

        customerDAO.saveCustomer(customer);

        try (Connection connection = openDatabase();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT first_name, surname, id_or_reg_number, address, phone, email "
                             + "FROM customers WHERE customer_id = ?")) {
            statement.setString(1, customer.getCustomerId());
            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next());
                assertEquals("Alex", result.getString("first_name"));
                assertEquals("Morgan", result.getString("surname"));
                assertEquals("ID-SAVE", result.getString("id_or_reg_number"));
                assertEquals("1 Example Road", result.getString("address"));
                assertEquals("555-0101", result.getString("phone"));
                assertEquals("alex.save@example.test", result.getString("email"));
            }
        }
    }

    @Test
    void retrievesCustomerById() throws Exception {
        customerDAO.saveCustomer(customer("CUST-RETRIEVE"));

        Customer retrieved = customerDAO.findByIdOrFirstName("CUST-RETRIEVE");

        assertNotNull(retrieved);
        assertEquals("CUST-RETRIEVE", retrieved.getCustomerId());
        assertEquals("Alex", retrieved.getFirstName());
        assertEquals("Morgan", retrieved.getSurname());
    }

    @Test
    void updatesCustomerContactInformation() throws Exception {
        customerDAO.saveCustomer(customer("CUST-UPDATE"));

        customerDAO.updateCustomerDetails(
                "CUST-UPDATE", "2 New Street", "555-0199", "alex.updated@example.test");

        Customer retrieved = customerDAO.findByIdOrFirstName("CUST-UPDATE");
        assertNotNull(retrieved);
        assertEquals("2 New Street", retrieved.getAddress());
        assertEquals("555-0199", retrieved.getPhone());
        assertEquals("alex.updated@example.test", retrieved.getEmail());
    }

    @Test
    void returnsNullWhenCustomerDoesNotExist() throws Exception {
        assertNull(customerDAO.findByIdOrFirstName("CUST-MISSING"));
    }

    private static Customer customer(String id) {
        return new RegularCustomer(
                id, "Alex", "Morgan", "1 Example Road", "555-0101",
                "alex.save@example.test", "ID-SAVE", "1990-01-01");
    }
}
