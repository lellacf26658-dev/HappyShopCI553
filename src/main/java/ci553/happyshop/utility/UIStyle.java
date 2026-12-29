package ci553.happyshop.utility;

/**
 * UIStyle is a centralized Java final class that holds all JavaFX UI-related style and size constants
 * used across all client views in the system.
 *
 * These values are grouped here rather than being hardcoded throughout the codebase:
 * - improves maintainability, ensures style consistency,
 * - avoids hardcoded values scattered across the codebase.
 *
 * Example usages:
 * - UIStyle.HistoryWinHeight for setting the height of the order history window
 * - UIStyle.labelStyle for applying consistent styling to labels
 *
 * Design rationale:
 * - Declared as a final class: prevents inheritance and misuse
 * - Private constructor: prevents instantiation (this is a static-only utility class)
 * - Holds only static constants: ensures minimal memory usage and clean syntax
 *
 *  Why a Record is NOT appropriate:
 * - Records are intended for immutable instance data (e.g., DTOs), not static constants
 * - This class has no record components — everything is static
 * - We're using this as a utility container, not a data model
 *
 *  Reminder:
 *  Just because a class has no behavior and only data does NOT mean it should be a record.
 *  If all members are static constants, use a final utility class like this one.
 */

public final class UIStyle {

    //private constructor prevents instantiation
    private UIStyle() {
        throw new UnsupportedOperationException("UIStyle is a utility class");
    }

    //size of all UI windows
    public static final int customerWinWidth = 610;
    public static final int customerWinHeight = 460; // taller to fit the search results list
    public static final int removeProNotifierWinWidth = customerWinWidth / 2 + 160;
    public static final int removeProNotifierWinHeight = 230;

    public static final int pickerWinWidth = 310;
    public static final int pickerWinHeight = 300;

    public static final int orderDashBoardWinWidth = 210;
    public static final int orderDashBoardWinHeight = 300;

    public static final int warehouseWinWidth = 610;
    public static final int warehouseWinHeight = 300;
    public static final int AlertSimulatorWinWidth = 300;
    public static final int AlertSimulatorWinHeight = 170;
    public static final int HistoryWinWidth = 300;
    public static final int HistoryWinHeight = 140;

    public static final int EmergencyExitWinWidth = 200;
    public static final int EmergencyExitWinHeight = 300;

    public static final int loginWinWidth = 610; // same width as the customer window that replaces it
    public static final int loginWinHeight = 500;
    public static final int staffBarWinWidth = 530; // picker + gap + order dashboard
    public static final int userBarHeight = 44; // the "Signed in as ..." bar

    //Login client styles: greyscale, following the wireframe
    private static final String loginBorder = "-fx-border-color: #bdbdbd; -fx-border-width: 1; ";
    private static final String loginSquareCorners = "-fx-background-radius: 0; -fx-border-radius: 0; ";
    public static final String loginPageStyle = "-fx-background-color: #f9f9f9;";
    public static final String loginCardStyle = "-fx-background-color: white; " + loginBorder;
    public static final String loginShopNameStyle = "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2b2b2b;";
    public static final String loginTitleStyle = "-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2b2b2b;";
    public static final String loginHintStyle = "-fx-font-size: 13px; -fx-text-fill: #5f5f5f;";
    public static final String loginLabelStyle = "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #2b2b2b;";
    public static final String loginFieldStyle = "-fx-font-size: 13px; -fx-padding: 9 11 9 11; " +
            "-fx-background-color: #efefef; -fx-prompt-text-fill: #666666; " + loginBorder + loginSquareCorners;
    public static final String loginMessageStyle = "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #2b2b2b; " +
            "-fx-padding: 9 11 9 11; -fx-background-color: #f3f3f3; " + loginBorder;
    private static final String loginBtnStyle = "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 10; " + loginSquareCorners;
    public static final String loginPrimaryBtnStyle = loginBtnStyle +
            "-fx-background-color: #3d3d3d; -fx-text-fill: white; -fx-border-color: #3d3d3d;";
    public static final String loginSecondaryBtnStyle = loginBtnStyle +
            "-fx-background-color: white; -fx-text-fill: #2b2b2b; " + loginBorder;
    public static final String userBarStyle = "-fx-background-color: #f3f3f3; -fx-padding: 4 12 4 12;";

    //Account window styles, matching the login screen
    public static final int accountWinWidth = 800;
    public static final int accountWinHeight = 600;
    public static final String accountPageStyle = "-fx-background-color: white;";
    public static final String accountScrollStyle = "-fx-background-color: white; -fx-background: white;";
    public static final String accountSectionTitleStyle = "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2b2b2b;";
    public static final String accountTableStyle = loginBorder;
    private static final String accountRowLayout = "-fx-padding: 11 14 11 14; -fx-font-size: 13px; " +
            "-fx-border-color: transparent transparent #e0e0e0 transparent; ";
    public static final String accountRowStyle = accountRowLayout + "-fx-background-color: white;";
    public static final String accountHeaderRowStyle = accountRowLayout + "-fx-background-color: #f3f3f3; -fx-font-weight: bold;";
    public static final String heartBtnStyle = "-fx-background-color: white; -fx-padding: 6; " + loginBorder;

    //A heart, drawn rather than typed because fonts show the heart character differently
    public static final String heartShape =
            "M8 14 L2 8 C-1 5 1 1 4.5 1 C6.3 1 7.4 2 8 3 C8.6 2 9.7 1 11.5 1 C15 1 17 5 14 8 Z";

    //Main window (AppShell) styles, following the wireframes
    public static final int shellWinWidth = 1100;
    public static final int shellWinHeight = 720;
    public static final int shellWinMinWidth = 860;
    public static final int shellWinMinHeight = 620; // tall enough for every sidebar item
    public static final int shellSidebarWidth = 260;
    public static final int shellPageMaxWidth = 760; // stops lines becoming too long to read comfortably
    public static final String shellDarkColour = "#2b2b2b";
    public static final String shellHeaderStyle = "-fx-background-color: white; -fx-padding: 12 20 12 20; " +
            "-fx-border-color: transparent transparent #bdbdbd transparent; -fx-border-width: 1;";
    public static final String shellShopNameStyle = "-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2b2b2b;";
    public static final String shellBadgeStyle = "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: white; " +
            "-fx-background-color: #3d3d3d; -fx-background-radius: 9; -fx-padding: 1 6 1 6;";
    public static final String shellShadeStyle = "-fx-background-color: rgba(0, 0, 0, 0.35);";
    public static final String shellSidebarStyle = "-fx-background-color: white; -fx-padding: 16; " +
            "-fx-border-color: transparent #bdbdbd transparent transparent; -fx-border-width: 1;";
    public static final String shellDividerStyle = "-fx-background-color: #d5d5d5;";
    public static final String shellItemStyle = "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #2b2b2b; " +
            "-fx-padding: 10 12 10 12; -fx-background-color: #f3f3f3; " + loginBorder + loginSquareCorners;
    public static final String shellQuietItemStyle = "-fx-font-size: 11px; -fx-underline: true; " +
            "-fx-text-fill: #666666; -fx-background-color: transparent; -fx-padding: 4 0 0 0;";

    //Button styles
    public static final String buttonStyle = "-fx-font-size: 15";
    public static final String greenFillBtnStyle = "-fx-background-color: green; " +
            "-fx-text-fill: white; -fx-font-size: 14px;";
    public static final String grayFillBtnStyle = "-fx-background-color: gray; " +
            "-fx-text-fill: white; -fx-font-size: 14px; ";
    public static final String blueFillBtnStyle = "-fx-background-color: blue; " +
            "-fx-text-fill: white; -fx-font-size: 14px;";
    public static final String redFillBtnStyle = "-fx-background-color: red; " +
            "-fx-text-fill: white; -fx-font-size: 14px; ";
    public static final String boldPurpleFillBtnStyle = "-fx-background-color: purple; " +
            "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;";

    //Label styles
    public static final String labelStyle = "-fx-font-weight: bold; " +
            "-fx-font-size: 14px; " +
            "-fx-text-fill: black; " +
            "-fx-background-color: lightblue;";
    public static final String labelTitleStyle = "-fx-font-weight: bold; " +
            "-fx-font-size: 16px; -fx-text-fill: purple;";
    public static final String labelMulLineStyle = "-fx-font-size: 16px; " +
            "-fx-background-color: lightpink";
    public static final String labelPriceStyle = "-fx-font-size: 16px; " +
            "-fx-background-color: lightyellow";
    public static final String labelLowStockStyle =
            "-fx-font-size: 12px; -fx-text-fill: red;";

    //TextField styles
    public static final String textFieldStyle = "-fx-font-size: 16";
    public static final String customerTextFieldStyle = "-fx-font-size: 14px; -fx-pref-width: 175px;";
    public static final String warehouseProductFormTextFieldStyle = "-fx-font-size: 14px; -fx-pref-width: 80px;";
    public static final String smallTextFieldStyle = "-fx-font-size: 14";
    public static final String tinyTextFieldStyle = "-fx-font-size: 12";

    //Styles for AlertSimulator
    public static final String alertBtnStyle = "-fx-background-color: green; " +
            "-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;";
    public static final String alertTitleLabelStyle = "-fx-font-size: 16px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: red; " + "-fx-background-color: lightblue;";
    public static final String alertContentTextAreaStyle = "-fx-font-size: 14px;" +
            "-fx-font-weight: normal;-fx-control-inner-background: lightyellow; -fx-text-fill: darkblue;";
    public static final String alertContentUserActionStyle = "-fx-font-size: 14px;" +
            "-fx-font-weight: normal; -fx-text-fill: green;";

    //ListView, used in warehouse search page, display a list of products
    public static final String listViewStyle = "-fx-border-color: #ccc; " +
            "-fx-border-width: 1px; -fx-background-color: white; -fx-font-size: 14px;";

    //combobox style, used in warehouse stock management page
    public static final String comboBoxStyle = "-fx-font-weight: bold; " +
            "-fx-font-size: 14px;";

    public static final String manageStockEditChildStyle = "-fx-background-color: lightgrey; " +
            "-fx-border-color: lightgrey; " +
            "-fx-border-width: 1px; " +
            "-fx-padding: 5px;";

    public static final String manageStockNewChildStyle = "-fx-background-color: lightyellow; " +
            "-fx-border-color: lightyellow; " +
            "-fx-border-width: 1px; " +
            "-fx-padding: 5px;";

    //Root styles
    public static final String rootStyleGreen = "-fx-padding: 8px; " +
            "-fx-background-color: lightgreen";
    public static final String rootStyleBlue = "-fx-padding: 8px; " +
            "-fx-background-color: lightblue";
    public static final String rootStyleGray = "-fx-padding: 8px; " +
            "-fx-background-color: lightgray";
    public static final String rootStyleYellow = "-fx-padding: 8px; " +
            "-fx-background-color: lightyellow";
    public static final String rootStylePink = "-fx-padding: 8px; " +
            "-fx-background-color: lightpink";

    //Other styles for future use
    public static final String tooltipStyle = "-fx-background-color: lightyellow; -fx-text-fill: red;";
    public static final String rootVipCustomerStyle = "-fx-padding: 8px; " +
            "-fx-background-color: burlywood";
    public static final String spinnerArrowStyle = "-fx-font-size: 12px; -fx-padding: 0;";
}