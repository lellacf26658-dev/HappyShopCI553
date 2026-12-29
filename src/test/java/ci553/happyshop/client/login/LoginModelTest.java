package ci553.happyshop.client.login;

import ci553.happyshop.account.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Behaviour tests for {@link LoginModel}. The view and the account rules are Mockito mocks,
 * so no JavaFX window or database is needed.
 */
class LoginModelTest {
    private static final String PASSWORD = "test-password";

    private final Account anna = new Account("anna", "hash", "salt", Role.CUSTOMER);
    private AccountService mockService;
    private LoginView mockView;
    private Runnable mockOnSignedIn;
    private Session session;
    private LoginModel model;

    /** Creates a model whose collaborators are mocks, with a real, empty session. */
    @BeforeEach
    void setUp() {
        mockService = mock(AccountService.class);
        mockView = mock(LoginView.class);
        mockOnSignedIn = mock(Runnable.class);
        session = new Session();
        model = new LoginModel(mockService, session, mockOnSignedIn);
        model.loginView = mockView;
    }

    /** Checks that nobody was signed in and the user was shown the message. */
    private void assertRefusedWithMessage(String message) {
        verify(mockView).update(message);
        verify(mockOnSignedIn, never()).run();
        assertFalse(session.isSignedIn());
    }

    /** The right details start the session, clear old errors and open the next window. */
    @Test
    void signIn_correctDetails_startsSessionAndContinues() throws Exception {
        when(mockService.signIn("anna", PASSWORD)).thenReturn(anna);

        model.signIn("anna", PASSWORD);

        assertSame(anna, session.getAccount());
        verify(mockView).update("");
        verify(mockOnSignedIn).run();
    }

    /** Wrong details show the message and go no further. */
    @Test
    void signIn_wrongDetails_showsMessageAndStaysSignedOut() throws Exception {
        when(mockService.signIn(anyString(), anyString()))
                .thenThrow(new InvalidCredentialsException("Wrong username or password."));

        model.signIn("anna", "wrong-password");

        assertRefusedWithMessage("Wrong username or password.");
    }

    /** A new customer is signed in straight away. */
    @Test
    void createAccount_validDetails_signsNewCustomerIn() throws Exception {
        when(mockService.createAccount("anna", PASSWORD)).thenReturn(anna);

        model.createAccount("anna", PASSWORD);

        assertSame(anna, session.getAccount());
        verify(mockOnSignedIn).run();
    }

    /** The problems that sign-up can report. */
    static Stream<AccountException> signUpProblems() {
        return Stream.of(new UsernameTakenException("taken"),
                new InvalidUsernameException("bad username"),
                new InvalidPasswordException("bad password"));
    }

    /** Every sign-up problem is shown to the user, and nobody is signed in. */
    @ParameterizedTest
    @MethodSource("signUpProblems")
    void createAccount_refused_showsReasonAndStaysSignedOut(AccountException problem) throws Exception {
        when(mockService.createAccount(anyString(), anyString())).thenThrow(problem);

        model.createAccount("anna", PASSWORD);

        assertRefusedWithMessage(problem.getMessage());
    }

    /** A database failure is shown as our fault, not as a wrong password. */
    @Test
    void signIn_databaseFails_showsTryAgainMessage() throws Exception {
        when(mockService.signIn(anyString(), anyString()))
                .thenThrow(new AccountStorageException("database down", null));

        model.signIn("anna", PASSWORD);

        assertRefusedWithMessage("Accounts are unavailable. Please try again later.");
    }

    /** The same applies when creating an account. */
    @Test
    void createAccount_databaseFails_showsTryAgainMessage() throws Exception {
        when(mockService.createAccount(anyString(), anyString()))
                .thenThrow(new AccountStorageException("database down", null));

        model.createAccount("anna", PASSWORD);

        assertRefusedWithMessage("Accounts are unavailable. Please try again later.");
    }
}
