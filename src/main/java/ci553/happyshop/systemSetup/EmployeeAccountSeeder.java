package ci553.happyshop.systemSetup;

import ci553.happyshop.account.Account;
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

    private final AccountRW accountRW;
    private final PasswordHasher hasher;

    public EmployeeAccountSeeder(AccountRW accountRW, PasswordHasher hasher) {
        this.accountRW = accountRW;
        this.hasher = hasher;
    }

    /**
     * Saves the employee account.
     *
     * @param chosenPassword the password to use, or null or blank to generate a random one
     * @return the password that was set, so it can be shown once to whoever runs the setup
     */
    public String seed(String chosenPassword) {
        String password = chosenPassword;
        if (password == null || password.isBlank()) {
            byte[] random = new byte[12];
            new SecureRandom().nextBytes(random);
            password = Base64.getUrlEncoder().encodeToString(random); // 16 characters
        } else if (password.length() < 8 || password.length() > 64) {
            throw new IllegalArgumentException("The employee password must be 8 to 64 characters long.");
        }
        String salt = hasher.generateSalt();
        accountRW.insertAccount(new Account(USERNAME, hasher.hash(password, salt), salt, Role.EMPLOYEE));
        return password;
    }
}
