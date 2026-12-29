package ci553.happyshop.account;

/**
 * The kinds of user in HappyShop. The role decides which clients a signed-in user can open.
 */
public enum Role {

    /** Shops in the customer client. Every account made on the sign-up screen has this role. */
    CUSTOMER,

    /** Works in the staff clients. Only created by SetDatabase, never by sign-up. */
    EMPLOYEE
}
