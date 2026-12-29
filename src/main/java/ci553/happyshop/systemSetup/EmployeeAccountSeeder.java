package ci553.happyshop.systemSetup;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.AccountRules;
import ci553.happyshop.account.InvalidPasswordException;
import ci553.happyshop.account.PasswordHasher;
import ci553.happyshop.account.Role;
import ci553.happyshop.storageAccess.AccountRW;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Creates the first EMPLOYEE account when the database is set up, because sign-up cannot.
 */
public class EmployeeAccountSeeder {
    public static final String USERNAME = "employee";
    private static final int GENERATED_PASSWORD_BYTES = 12; // becomes 16 characters of text

    private final AccountRW accountRW;
    private final PasswordHasher hasher;

    /**
     * @param accountRW where to save the account
     * @param hasher    turns the password into a salted hash
     */
    public EmployeeAccountSeeder(AccountRW accountRW, PasswordHasher hasher) {
        this.accountRW = accountRW;
        this.hasher = hasher;
    }

    /**
     * Saves the employee account.
     *
     * @param chosenPassword the password to use, or null or blank to generate a random one
     * @return the password that was set, so it can be shown once to whoever runs the setup
     * @throws IllegalArgumentException if the chosen password breaks the password rules
     */
    public String seed(String chosenPassword) {
        boolean noneChosen = chosenPassword == null || chosenPassword.isBlank();
        String password = noneChosen ? generatePassword() : chosenPassword;
        try {
            AccountRules.checkPassword(password);
        } catch (InvalidPasswordException e) {
            // Unchecked, because this is a mistake in the setup rather than something typed in the app
            throw new IllegalArgumentException("Employee account not created. " + e.getMessage(), e);
        }

        String salt = hasher.generateSalt();
        accountRW.insertAccount(new Account(USERNAME, hasher.hash(password, salt), salt, Role.EMPLOYEE));
        return password;
    }

    /** Creates a random password that is safe to copy: letters, digits, '-' and '_' only. */
    private static String generatePassword() {
        byte[] random = new byte[GENERATED_PASSWORD_BYTES];
        new SecureRandom().nextBytes(random);
        return Base64.getUrlEncoder().encodeToString(random);
    }
}
