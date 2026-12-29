package ci553.happyshop.systemSetup;

import ci553.happyshop.account.PasswordHasher;
import ci553.happyshop.storageAccess.AccountRW;

/**
 * Creates the first EMPLOYEE account when the database is set up, because sign-up cannot.
 * SKELETON for the Red stage of TDD.
 */
public class EmployeeAccountSeeder {
    public static final String USERNAME = "employee";

    public EmployeeAccountSeeder(AccountRW accountRW, PasswordHasher hasher) {
    }

    /**
     * Saves the employee account.
     *
     * @param chosenPassword the password to use, or null or blank to generate a random one
     * @return the password that was set, so it can be shown once to whoever runs the setup
     */
    public String seed(String chosenPassword) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
