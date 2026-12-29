package ci553.happyshop.account;

import ci553.happyshop.storageAccess.AccountRW;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static ci553.happyshop.account.AccountService.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests for the sign-up and sign-in rules in {@link AccountService}.
 * Accounts are kept in memory by {@link FakeAccountRW}, so no database is needed.
 */
class AccountServiceTest {
    private static final String PASSWORD = "test-password";

    private final PasswordHasher hasher = new PasswordHasher(1_000);
    private FakeAccountRW accountRW;
    private AccountService service;

    /** Starts every test with no accounts. */
    @BeforeEach
    void setUp() {
        accountRW = new FakeAccountRW();
        service = new AccountService(accountRW, hasher);
    }

    // ---------------------------------------------------------------------------------
    // Sign-up. Technique: EQUIVALENCE PARTITIONING (valid input, taken username)
    // ---------------------------------------------------------------------------------

    /** A valid sign-up is saved, so it can be found again. */
    @Test
    void createAccount_validDetails_savesAccount() throws Exception {
        Account created = service.createAccount("anna", PASSWORD);

        assertEquals("anna", created.getUsername());
        assertSame(created, accountRW.findByUsername("anna"));
    }

    /** The saved hash is not the password, but does match it. */
    @Test
    void createAccount_storesSaltedHashNotPlainPassword() throws Exception {
        Account created = service.createAccount("anna", PASSWORD);

        assertNotEquals(PASSWORD, created.getPasswordHash());
        assertTrue(hasher.matches(PASSWORD, created.getSalt(), created.getPasswordHash()));
    }

    /** Each account gets its own salt, so equal passwords have different hashes. */
    @Test
    void createAccount_samePasswordTwice_storesDifferentHashes() throws Exception {
        Account anna = service.createAccount("anna", PASSWORD);
        Account ben = service.createAccount("ben", PASSWORD);

        assertNotEquals(anna.getSalt(), ben.getSalt());
        assertNotEquals(anna.getPasswordHash(), ben.getPasswordHash());
    }

    /** Sign-up can never create an EMPLOYEE, even with a username that sounds like staff. */
    @ParameterizedTest(name = "\"{0}\" becomes a CUSTOMER")
    @ValueSource(strings = {"anna", "employee", "EMPLOYEE", "admin", "role_employee"})
    void createAccount_alwaysCreatesCustomer(String username) throws Exception {
        Account created = service.createAccount(username, PASSWORD);

        assertEquals(Role.CUSTOMER, created.getRole());
        assertEquals(Role.CUSTOMER, accountRW.findByUsername(created.getUsername()).getRole());
    }

    /** A taken username is refused, also with different case or outside spaces. */
    @ParameterizedTest(name = "\"{0}\" is taken when \"anna\" exists")
    @ValueSource(strings = {"anna", "Anna", "ANNA", " anna "})
    void createAccount_usernameTaken_throwsAndKeepsOriginal(String duplicate) throws Exception {
        Account original = service.createAccount("anna", PASSWORD);

        assertThrows(UsernameTakenException.class, () -> service.createAccount(duplicate, "another-password"));

        assertEquals(1, accountRW.size());
        assertSame(original, accountRW.findByUsername("anna"));
    }

    /** Another window may take the username first, so a refused save also counts as taken. */
    @Test
    void createAccount_usernameTakenDuringSave_throwsUsernameTaken() {
        AccountRW busyStore = mock(AccountRW.class);
        when(busyStore.findByUsername("anna")).thenReturn(null);
        when(busyStore.insertAccount(any())).thenReturn(false);
        AccountService busyService = new AccountService(busyStore, hasher);

        assertThrows(UsernameTakenException.class, () -> busyService.createAccount("anna", PASSWORD));
    }

    // ---------------------------------------------------------------------------------
    // Sign-up. Technique: BOUNDARY VALUE ANALYSIS (just outside and on each length limit)
    // ---------------------------------------------------------------------------------

    /** Passwords of exactly min and max length are accepted. */
    @ParameterizedTest(name = "password length {0} is accepted")
    @ValueSource(ints = {MIN_PASSWORD_LENGTH, MAX_PASSWORD_LENGTH})
    void createAccount_passwordLengthOnLimit_isAccepted(int length) {
        assertDoesNotThrow(() -> service.createAccount("anna", "x".repeat(length)));
    }

    /** Passwords of min-1 and max+1 are refused, and the message states the limits. */
    @ParameterizedTest(name = "password length {0} is refused")
    @ValueSource(ints = {MIN_PASSWORD_LENGTH - 1, MAX_PASSWORD_LENGTH + 1})
    void createAccount_passwordLengthOutsideLimit_isRefused(int length) {
        InvalidPasswordException e = assertThrows(InvalidPasswordException.class,
                () -> service.createAccount("anna", "x".repeat(length)));

        assertEquals("Password must be 8 to 64 characters long.", e.getMessage());
        assertEquals(0, accountRW.size());
    }

    /** Usernames of exactly min and max length are accepted. */
    @ParameterizedTest(name = "username length {0} is accepted")
    @ValueSource(ints = {MIN_USERNAME_LENGTH, MAX_USERNAME_LENGTH})
    void createAccount_usernameLengthOnLimit_isAccepted(int length) {
        assertDoesNotThrow(() -> service.createAccount("a".repeat(length), PASSWORD));
    }

    /** Usernames of min-1 and max+1 are refused, and the message states the rule. */
    @ParameterizedTest(name = "username length {0} is refused")
    @ValueSource(ints = {MIN_USERNAME_LENGTH - 1, MAX_USERNAME_LENGTH + 1})
    void createAccount_usernameLengthOutsideLimit_isRefused(int length) {
        InvalidUsernameException e = assertThrows(InvalidUsernameException.class,
                () -> service.createAccount("a".repeat(length), PASSWORD));

        assertEquals("Username must be 3 to 20 letters, numbers or underscores.", e.getMessage());
        assertEquals(0, accountRW.size());
    }

    // ---------------------------------------------------------------------------------
    // Sign-up. Technique: ERROR GUESSING (blank, missing and unusual input)
    // ---------------------------------------------------------------------------------

    /** Empty, whitespace-only and missing usernames get their own clear message. */
    @ParameterizedTest(name = "blank username \"{0}\" is refused")
    @NullSource
    @ValueSource(strings = {"", " ", "     ", "\t"})
    void createAccount_blankUsername_isRefused(String blank) {
        InvalidUsernameException e = assertThrows(InvalidUsernameException.class,
                () -> service.createAccount(blank, PASSWORD));

        assertEquals("Please enter a username.", e.getMessage());
    }

    /** Only letters, digits and underscores are allowed. */
    @ParameterizedTest(name = "username \"{0}\" is refused")
    @ValueSource(strings = {"anna smith", "anna;--", "anna@home", "ann\u00e4"})
    void createAccount_usernameWithOtherCharacters_isRefused(String username) {
        assertThrows(InvalidUsernameException.class, () -> service.createAccount(username, PASSWORD));
    }

    /** Missing passwords are refused, and so are passwords made only of spaces. */
    @ParameterizedTest(name = "blank password \"{0}\" is refused")
    @NullSource
    @ValueSource(strings = {"", "          "})
    void createAccount_blankPassword_isRefused(String blank) {
        InvalidPasswordException e = assertThrows(InvalidPasswordException.class,
                () -> service.createAccount("anna", blank));

        assertEquals("Please enter a password.", e.getMessage());
    }

    // ---------------------------------------------------------------------------------
    // Sign-in. Techniques: EQUIVALENCE PARTITIONING (right, wrong and unknown details)
    // and ERROR GUESSING (case, spaces and missing input)
    // ---------------------------------------------------------------------------------

    /** The right details return the account. Username case and outside spaces are ignored. */
    @ParameterizedTest(name = "\"{0}\" signs in as anna")
    @ValueSource(strings = {"anna", "Anna", " anna "})
    void signIn_correctDetails_returnsAccount(String username) throws Exception {
        Account created = service.createAccount("anna", PASSWORD);

        assertSame(created, service.signIn(username, PASSWORD));
    }

    /** Wrong passwords are refused. Passwords are case-sensitive and are not trimmed. */
    @ParameterizedTest(name = "password \"{0}\" is refused")
    @NullSource
    @ValueSource(strings = {"wrong-password", "TEST-PASSWORD", " test-password ", ""})
    void signIn_wrongPassword_isRefused(String wrong) throws Exception {
        service.createAccount("anna", PASSWORD);

        assertThrows(InvalidCredentialsException.class, () -> service.signIn("anna", wrong));
    }

    /** A username that does not exist, or is missing, is refused. */
    @ParameterizedTest(name = "unknown username \"{0}\" is refused")
    @NullSource
    @ValueSource(strings = {"nobody", ""})
    void signIn_unknownUsername_isRefused(String username) {
        assertThrows(InvalidCredentialsException.class, () -> service.signIn(username, PASSWORD));
    }

    /** The message must not reveal whether the username exists. */
    @Test
    void signIn_wrongPasswordAndUnknownUser_giveSameMessage() throws Exception {
        service.createAccount("anna", PASSWORD);

        String wrongPassword = assertThrows(InvalidCredentialsException.class,
                () -> service.signIn("anna", "wrong-password")).getMessage();
        String unknownUser = assertThrows(InvalidCredentialsException.class,
                () -> service.signIn("nobody", PASSWORD)).getMessage();

        assertEquals("Wrong username or password.", wrongPassword);
        assertEquals(wrongPassword, unknownUser);
    }
}
