package ci553.happyshop.systemSetup;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.AccountService;
import ci553.happyshop.account.FakeAccountRW;
import ci553.happyshop.account.PasswordHasher;
import ci553.happyshop.account.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for {@link EmployeeAccountSeeder}, the only way an EMPLOYEE account is created. */
class EmployeeAccountSeederTest {
    private final PasswordHasher hasher = new PasswordHasher();
    private final FakeAccountRW accountRW = new FakeAccountRW();
    private final EmployeeAccountSeeder seeder = new EmployeeAccountSeeder(accountRW, hasher);

    /** A chosen password is used, and only its hash is saved. */
    @Test
    void seed_chosenPassword_savesEmployeeWithThatPassword() {
        assertEquals("chosen-for-test", seeder.seed("chosen-for-test"));

        Account saved = accountRW.findByUsername("employee");
        assertEquals(Role.EMPLOYEE, saved.getRole());
        assertNotEquals("chosen-for-test", saved.getPasswordHash());
        assertTrue(hasher.matches("chosen-for-test", saved.getSalt(), saved.getPasswordHash()));
    }

    /** With no chosen password, a random one is generated that works for signing in. */
    @ParameterizedTest(name = "chosen password \"{0}\"")
    @NullSource
    @ValueSource(strings = {"", "   "})
    void seed_noChosenPassword_generatesWorkingPassword(String none) throws Exception {
        String generated = seeder.seed(none);

        assertTrue(generated.length() >= 12);
        assertEquals(Role.EMPLOYEE, new AccountService(accountRW, hasher).signIn("employee", generated).getRole());
    }

    /** Generated passwords are random, not a fixed default. */
    @Test
    void seed_generatedPasswords_areDifferentEachTime() {
        String first = seeder.seed(null);
        String second = new EmployeeAccountSeeder(new FakeAccountRW(), hasher).seed(null);

        assertNotEquals(first, second);
    }

    /** A chosen password must follow the sign-up length rule; nothing is saved if it does not. */
    @Test
    void seed_chosenPasswordTooShort_isRefused() {
        assertThrows(IllegalArgumentException.class, () -> seeder.seed("short"));

        assertEquals(0, accountRW.size());
    }
}
