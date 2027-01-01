package com.gautam.bank.security;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.gautam.bank.model.Account;
import com.gautam.bank.model.AccountStatus;
import com.gautam.bank.model.AccountType;
import com.gautam.bank.model.AppUser;
import com.gautam.bank.model.Customer;
import com.gautam.bank.model.UserRole;
import com.gautam.bank.repository.AccountRepository;
import com.gautam.bank.repository.AppUserRepository;
import com.gautam.bank.repository.CustomerRepository;
import com.gautam.bank.service.TransactionService;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.Filter;


@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:securitytestdb",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class SecurityAccessTest {

    private static final String PASSWORD = "correct-password";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    @Qualifier("springSecurityFilterChain")
    private Filter springSecurityFilterChain;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionService transactionService;

    @Value("${jwt.secret}")
    private String jwtSecret;

    private MockMvc mockMvc;

    private Customer bobCustomer;
    private Account aliceAccount;
    private Account bobAccount;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(springSecurityFilterChain)
                .build();

        Customer aliceCustomer = createCustomer("Alice");
        bobCustomer = createCustomer("Bob");

        aliceAccount = createAccount("1000000001", aliceCustomer, "100.00");
        bobAccount = createAccount("1000000002", bobCustomer, "5000.00");

        createUser("admin", UserRole.ADMIN, null);
        createUser("employee", UserRole.EMPLOYEE, null);
        createUser("alice", UserRole.CUSTOMER, aliceCustomer);
        createUser("bob", UserRole.CUSTOMER, null); // registered, but not linked yet
    }

    // ---------- Role rules ----------

    @ParameterizedTest
    @ValueSource(strings = {
        "/api/customers",
        "/api/customers/1",
        "/api/customers/1/accounts",
        "/api/accounts",
        "/api/accounts/1",
        "/api/accounts/by-number/1000000002",
        "/api/transactions/account/1",
        "/api/transactions/account/1/statement",
        "/api/employee/customers",
        "/api/employee/reports/account-balances",
        "/api/admin/audit-logs"
    })
    void customerCannotReadStaffEndpoints(String url) throws Exception {
        mockMvc.perform(get(url).header("Authorization", bearer("alice")))
                .andExpect(status().isForbidden());
    }

    @Test
    void customerCannotWithdrawFromAnotherAccount() throws Exception {

        mockMvc.perform(post("/api/transactions/withdraw")
                        .header("Authorization", bearer("alice"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\": " + bobAccount.getId() + ", \"amount\": 50}"))
                .andExpect(status().isForbidden());

        assertEquals(0, new BigDecimal("5000.00").compareTo(bobAccount.getBalance()));
    }

    @Test
    void customerCannotTransferFromAnotherAccount() throws Exception {

        mockMvc.perform(post("/api/transactions/transfer")
                        .header("Authorization", bearer("alice"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sourceAccountId\": " + bobAccount.getId()
                                + ", \"destinationAccountId\": " + aliceAccount.getId()
                                + ", \"amount\": 50}"))
                .andExpect(status().isForbidden());

        assertEquals(0, new BigDecimal("5000.00").compareTo(bobAccount.getBalance()));
    }

    @Test
    void customerCannotFreezeAccounts() throws Exception {

        mockMvc.perform(put("/api/accounts/" + bobAccount.getId() + "/freeze")
                        .header("Authorization", bearer("alice")))
                .andExpect(status().isForbidden());

        assertEquals(AccountStatus.ACTIVE, bobAccount.getStatus());
    }

    @ParameterizedTest
    @ValueSource(strings = {"employee", "admin"})
    void staffCanStillUseStaffEndpoints(String username) throws Exception {
        mockMvc.perform(get("/api/accounts").header("Authorization", bearer(username)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void employeeCannotUseAdminEndpoints() throws Exception {
        mockMvc.perform(get("/api/admin/audit-logs").header("Authorization", bearer("employee")))
                .andExpect(status().isForbidden());
    }

    // ---------- Ownership rules ----------

    @Test
    void customerSeesOnlyOwnAccounts() throws Exception {
        mockMvc.perform(get("/api/customer/accounts").header("Authorization", bearer("alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].accountNumber").value("1000000001"));
    }

    @Test
    void customerCanOpenOwnAccount() throws Exception {
        mockMvc.perform(get("/api/customer/accounts/" + aliceAccount.getId())
                        .header("Authorization", bearer("alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("1000000001"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "/transactions"})
    void customerCannotOpenAnotherCustomersAccount(String suffix) throws Exception {
        mockMvc.perform(get("/api/customer/accounts/" + bobAccount.getId() + suffix)
                        .header("Authorization", bearer("alice")))
                .andExpect(status().isNotFound());
    }

    @Test
    void transferHistoryHidesTheOtherAccountsBalance() throws Exception {

        transactionService.transfer(
                aliceAccount.getId(), bobAccount.getId(), new BigDecimal("30.00"));

        mockMvc.perform(get("/api/customer/accounts/" + aliceAccount.getId() + "/transactions")
                        .header("Authorization", bearer("alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].balanceAfter").value(70.0))
                .andExpect(content().string(not(containsString("5030."))));
    }

    @Test
    void customerCanTransferFromOwnAccount() throws Exception {

        transferAsAlice(aliceAccount, "1000000002", "30.00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balanceAfter").value(70.0))
                .andExpect(content().string(not(containsString("5030."))));

        assertEquals(0, new BigDecimal("70.00").compareTo(aliceAccount.getBalance()));
        assertEquals(0, new BigDecimal("5030.00").compareTo(bobAccount.getBalance()));
    }

    @Test
    void customerCannotUseTransfersToTakeAnotherCustomersMoney() throws Exception {

        transferAsAlice(bobAccount, "1000000001", "30.00")
                .andExpect(status().isNotFound());

        assertEquals(0, new BigDecimal("5000.00").compareTo(bobAccount.getBalance()));
    }

    @Test
    void transferToUnknownAccountNumberIsNotFound() throws Exception {
        transferAsAlice(aliceAccount, "9999999999", "30.00")
                .andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5", "1.005"})
    void invalidTransferAmountsAreRejected(String amount) throws Exception {

        transferAsAlice(aliceAccount, "1000000002", amount)
                .andExpect(status().isBadRequest());

        assertEquals(0, new BigDecimal("100.00").compareTo(aliceAccount.getBalance()));
    }

    @Test
    void employeeCanFindAccountByNumber() throws Exception {
        mockMvc.perform(get("/api/accounts/by-number/1000000002")
                        .header("Authorization", bearer("employee")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bobAccount.getId()));
    }

    @Test
    void auditLogShowsWhoMovedTheMoney() throws Exception {

        transferAsAlice(aliceAccount, "1000000002", "30.00").andExpect(status().isCreated());

        mockMvc.perform(get("/api/admin/audit-logs").header("Authorization", bearer("admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].username").value("alice"))
                .andExpect(jsonPath("$.content[0].action").value("TRANSFER"));
    }

    @Test
    void unlinkedCustomerSeesNoAccounts() throws Exception {
        mockMvc.perform(get("/api/customer/accounts").header("Authorization", bearer("bob")))
                .andExpect(status().isNotFound());
    }

    // ---------- Linking logins ----------

    @Test
    void employeeCanLinkAndUnlinkCustomerLogin() throws Exception {

        link("employee", "bob").andExpect(status().isNoContent());

        mockMvc.perform(get("/api/customer/accounts").header("Authorization", bearer("bob")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accountNumber").value("1000000002"));

        mockMvc.perform(delete("/api/employee/customers/" + bobCustomer.getId() + "/login")
                        .header("Authorization", bearer("employee")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/customer/accounts").header("Authorization", bearer("bob")))
                .andExpect(status().isNotFound());
    }

    @Test
    void employeeCanSeeWhichLoginIsLinked() throws Exception {

        String url = "/api/employee/customers/" + bobCustomer.getId() + "/login";

        mockMvc.perform(get(url).header("Authorization", bearer("employee")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").isEmpty());

        link("employee", "bob").andExpect(status().isNoContent());

        mockMvc.perform(get(url).header("Authorization", bearer("employee")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("bob"));
    }

    @Test
    void customerCannotLinkLogins() throws Exception {
        link("bob", "bob").andExpect(status().isForbidden());
    }

    @Test
    void staffLoginCannotBeLinkedToCustomer() throws Exception {
        link("employee", "employee").andExpect(status().isBadRequest());
    }

    @Test
    void loginAlreadyLinkedElsewhereIsRejected() throws Exception {
        link("employee", "alice").andExpect(status().isConflict());
    }

    @Test
    void customerCannotHaveTwoLogins() throws Exception {

        createUser("bob2", UserRole.CUSTOMER, null);

        link("employee", "bob").andExpect(status().isNoContent());
        link("employee", "bob2").andExpect(status().isConflict());
    }

    // ---------- Public and closed endpoints ----------

    @Test
    void healthCheckNeedsNoLogin() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("up"));
    }

    @Test
    void databaseConsoleIsClosedOutsideDevelopment() throws Exception {
        mockMvc.perform(get("/h2-console"))
                .andExpect(status().isUnauthorized());
    }

    // ---------- Tokens ----------

    @Test
    void requestWithoutTokenIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredTokenIsUnauthorized() throws Exception {
        String token = signedToken("employee", jwtSecret, -60_000);

        mockMvc.perform(get("/api/accounts").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenSignedWithAnotherKeyIsUnauthorized() throws Exception {
        String token = signedToken(
                "admin", "a-different-secret-key-that-is-long-enough-to-sign-with", 60_000);

        mockMvc.perform(get("/api/accounts").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void malformedTokenIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/accounts").header("Authorization", "Bearer not-a-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenOfDeletedUserIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/accounts").header("Authorization", bearer("deleted-user")))
                .andExpect(status().isUnauthorized());
    }

    // ---------- Login and registration ----------

    @Test
    void loginReturnsTokenAndRole() throws Exception {
        login("employee", PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.username").value("employee"))
                .andExpect(jsonPath("$.role").value("EMPLOYEE"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"employee", "no-such-user"})
    void failedLoginDoesNotRevealWhetherUserExists(String username) throws Exception {
        login(username, "wrong-password")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void duplicateUsernameIsConflict() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"alice\", \"email\": \"new@example.com\","
                                + " \"password\": \"some-password\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Username already exists"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "        ", "short"})
    void registrationRejectsWeakPasswords(String password) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"newuser\", \"email\": \"newuser@example.com\","
                                + " \"password\": \"" + password + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Password")));
    }

    @Test
    void adminCannotCreateEmployeeWithBlankPassword() throws Exception {
        mockMvc.perform(post("/api/admin/employees")
                        .header("Authorization", bearer("admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"newemployee\","
                                + " \"email\": \"newemployee@example.com\","
                                + " \"password\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Password")));
    }

    @Test
    void employeeCannotSaveCustomerWithoutName() throws Exception {
        mockMvc.perform(put("/api/employee/customers/" + bobCustomer.getId())
                        .header("Authorization", bearer("employee"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\": \"\", \"lastName\": \"Test\","
                                + " \"email\": \"bob@customer.example.com\","
                                + " \"phoneNumber\": \"0000000000\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("First name is required"));
    }

    // ---------- Helpers ----------

    private ResultActions transferAsAlice(
            Account from, String toAccountNumber, String amount) throws Exception {

        return mockMvc.perform(post("/api/customer/accounts/" + from.getId() + "/transfers")
                .header("Authorization", bearer("alice"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"destinationAccountNumber\": \"" + toAccountNumber
                        + "\", \"amount\": " + amount + "}"));
    }

    private ResultActions link(
            String actingUser, String usernameToLink) throws Exception {

        return mockMvc.perform(put("/api/employee/customers/" + bobCustomer.getId() + "/login")
                .header("Authorization", bearer(actingUser))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"" + usernameToLink + "\"}"));
    }

    private ResultActions login(
            String username, String password) throws Exception {

        return mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"" + username
                        + "\", \"password\": \"" + password + "\"}"));
    }

    private String bearer(String username) {
        return "Bearer " + jwtService.generateToken(username);
    }

    private String signedToken(String username, String secret, long validForMillis) {
        return Jwts.builder()
                .subject(username)
                .expiration(new Date(System.currentTimeMillis() + validForMillis))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }

    private Customer createCustomer(String firstName) {
        Customer customer = new Customer(
                firstName, "Test", firstName.toLowerCase() + "@customer.example.com");
        customer.setPhoneNumber("0000000000");
        return customerRepository.save(customer);
    }

    private Account createAccount(String accountNumber, Customer customer, String balance) {
        Account account = new Account(accountNumber, AccountType.values()[0], customer);
        account.deposit(new BigDecimal(balance));
        return accountRepository.save(account);
    }

    private void createUser(String username, UserRole role, Customer customer) {
        AppUser appUser = new AppUser(
                username,
                username + "@login.example.com",
                passwordEncoder.encode(PASSWORD),
                role);
        appUser.setCustomer(customer);
        appUserRepository.save(appUser);
    }
}
