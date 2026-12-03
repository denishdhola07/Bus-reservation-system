import java.util.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * MYBUS - Bus Reservation System (console application)
 *
 * Features: sign in (email / phone), book an express bus ticket with seat
 * selection and payment, cancel a ticket, buy a local ticket and view a ticket.
 *
 * Compile: javac BRS.java
 * Run:     java BRS
 */
public class BRS {
    Scanner sc = new Scanner(System.in);
    LocalDate date0 = LocalDate.now();
    LocalTime time0 = LocalTime.now();

    String[][] route_name = {
            { "kutch", "banaskantha", "sabarkantha", "aravalli", "mahisagar", "dahod", "chota_udaipur", "narmada",
                    "tapi", "dang", "valsad" },
            { "kutch", "patan", "mehsana", "gandhinagar", "ahmedabad", "kheda", "panchmahal", "dahod" },
            { "kutch", "gandhidham", "morbi", "rajkot", "amreli", "bhavnagar" },
            { "kutch", "gandhidham", "morbi", "jamnagar", "porbandar" },
            { "devbhoomi_dwarka", "jamnagar", "rajkot", "amreli", "botad", "ahmedabad", "anand", "vadodara", "bharuch",
                    "surat", "bardoli", "navsari", "valsad" },
            { "devbhoomi_dwarka", "porbandar", "junagadh", "gir_somnath", "amreli", "bhavnagar", "botad", "ahmedabad",
                    "gandhinagar", "sabarkantha" },
            { "bhavnagar", "botad", "ahmedabad", "kheda", "anand", "vadodara", "bharuch", "surat", "bardoli", "navsari",
                    "valsad" },
            { "sabarkantha", "gandhinagar", "ahmedabad", "kheda", "anand", "vadodara", "narmada", "tapi", "dang",
                    "valsad" },
            { "banaskantha", "mehsana", "gandhinagar", "ahmedabad", "kheda", "panchmahal", "vadodara", "narmada",
                    "surat" },
            { "patan", "surendranagar", "botad", "bhavnagar" },
            { "surat", "bharuch", "narmada", "chota_udaipur", "panchmahal", "mahisagar" },
            { "valsad", "navsari", "tapi", "narmada", "vadodara" },
            { "kutch", "patan", "surendranagar", "morbi", "rajkot", "amreli", "gir_somnath" } };
    int[][] route_km = { { 0, 268, 441, 521, 586, 707, 798, 894, 1013, 1082, 1193 },
            { 0, 287, 342, 401, 421, 459, 572, 655 }, { 0, 126, 250, 316, 427, 546 }, { 0, 126, 250, 353, 427 },
            { 0, 89, 180, 291, 384, 535, 612, 656, 738, 814, 852, 886, 942 },
            { 0, 79, 184, 291, 399, 518, 619, 769, 789, 891 }, { 0, 101, 252, 290, 330, 377, 456, 532, 570, 604, 660 },
            { 0, 102, 122, 160, 200, 247, 339, 458, 527, 638 }, { 0, 142, 219, 239, 277, 390, 476, 568, 706 },
            { 0, 170, 256, 357 }, { 0, 76, 151, 247, 347, 404 }, { 0, 56, 157, 276, 368 },
            { 0, 287, 457, 584, 650, 761, 869 } };
    // {driver, conductor, bus number, route no, class, trip code}
    String[][] detail = { { "Driver1", "Conductor1", "GJ18Z1234", "1", "EXPRESS", "D89TYU4GH4" },
            { "Driver2", "Conductor2", "GJ18Z4567", "2", "EXPRESS", "GH8J5I456R" },
            { "Driver3", "Conductor3", "GJ18Z7895", "3", "EXPRESS", "TR5H65G5FH" },
            { "Driver4", "Conductor4", "GJ18Z7946", "4", "EXPRESS", "GNF34T514G" },
            { "Driver5", "Conductor5", "GJ18Z1346", "5", "EXPRESS", "TV4154G5T7" },
            { "Driver6", "Conductor6", "GJ18Z1441", "6", "EXPRESS", "V43RD2H435" },
            { "Driver7", "Conductor7", "GJ18Z8989", "7", "EXPRESS", "31V42F8TY8" },
            { "Driver8", "Conductor8", "GJ18Z6565", "8", "EXPRESS", "7RV1T8D54Y" },
            { "Driver9", "Conductor9", "GJ18Z3663", "9", "EXPRESS", "VNTBD54CVS" },
            { "Driver10", "Conductor10", "GJ18Z3232", "10", "EXPRESS", "H8CBDG4V78" },
            { "Driver11", "Conductor11", "GJ18Z7878", "11", "EXPRESS", "NTBCF4VB5P" },
            { "Driver12", "Conductor12", "GJ18Z5225", "12", "EXPRESS", "U4I51JNHB4" },
            { "Driver13", "Conductor13", "GJ18Z9999", "13", "EXPRESS", "U4BNY5H7T9" } };
    // departure times from the first stop, in minutes after midnight
    int[][] base_timing = { { 100, 400, 600 }, { 120, 360, 540 }, { 100, 220, 540 }, { 60, 240, 600 },
            { 60, 420, 720 }, { 300, 720 }, { 0, 600, 900 }, { 180, 720, 900 }, { 360, 660, 960 }, { 420, 960 },
            { 0, 420, 720 }, { 420, 720 }, { 180, 540, 810 } };
    // minutes taken to reach each stop from the first stop
    int[][] base_route_time = { { 0, 370, 660, 780, 880, 1060, 1200, 1341, 1500, 1630, 1710 },
            { 0, 420, 510, 600, 630, 690, 860, 980 }, { 0, 190, 375, 475, 640, 820 }, { 0, 190, 375, 530, 640 },
            { 0, 130, 270, 430, 575, 800, 915, 985, 1100, 1220, 1280, 1300, 1355 },
            { 0, 120, 270, 430, 600, 775, 930, 1000, 1040, 1200 },
            { 0, 150, 378, 435, 500, 560, 680, 800, 850, 900, 990 },
            { 0, 150, 180, 240, 300, 370, 510, 680, 790, 960 },
            { 0, 210, 330, 360, 415, 580, 715, 852, 1060 }, { 0, 250, 384, 530 }, { 0, 115, 230, 375, 525, 600 },
            { 0, 75, 230, 415, 550 }, { 0, 415, 870, 975, 1140, 1300, 1450 } };

    // seat_position[route][bus timing][stop][month offset 0..2][day 0..30][seat layout]
    String[][][][][][] seat_position;
    String[] seat = { " ", "1", "", "2", "    ", "3", "", "4", "", "5", "\n ", "6", "", "7", "    ", "8", "", "9", "10",
            "\n", "11", "12", "   ", "13", "14", "15", "\n", "16", "17", "   ", "18", "19", "20", "\n", "21", "22",
            "   ", "23", "24", "25", "\n", "26", "27", "   ", "28", "29", "30", "\n", "31", "32", "   ", "33", "34",
            "35", "\n", "36", "37", "   ", "38", "39", "40", "\n", "41", "42", "   ", "43", "44", "45", "\n", "46",
            "47", "   ", "48", "49", "50", "\n" };
    static final int BOOKING_MONTHS = 3; // current month + next 2 months
    static final int MAX_PASSENGERS = 6;

    String seat_h = "";
    String sn = "";
    int nPNR = 977;
    String PNR = "G972338";
    boolean homeloop = true;
    int km, nsn;
    double prize;
    int ticket_no = 2911;
    String travel_bus;
    String depot_name = " ";
    String pw = "";
    String userPhone = "";

    // history columns
    static final int H_FROM = 0, H_TO = 1, H_PNR = 2, H_TRIP = 3, H_MOBILE = 4, H_CLASS = 5, H_SEATS = 6,
            H_PERSONS = 7, H_MONEY = 8, H_DATE = 9, H_STATUS = 10,
            // hidden columns used to free the seats when a ticket is cancelled
            H_ROUTE = 11, H_BUS = 12, H_A = 13, H_B = 14, H_M = 15, H_D = 16;
    static final int H_COLS = 17;
    String[][] histry = { { "From", "To", "PNR", "TRIPCODE", "Mobile no", "Class", "Seat no", "Persons", "Money",
            "Date", "Status", "", "", "", "", "", "" } };

    int m0 = date0.getMonthValue();
    int d0 = date0.getDayOfMonth();

    void seat_set() {
        seat_position = new String[route_name.length][][][][][];
        for (int i = 0; i < route_name.length; i++) {
            seat_position[i] = new String[base_timing[i].length][][][][];
            for (int j = 0; j < base_timing[i].length; j++) {
                seat_position[i][j] = new String[route_name[i].length][][][];
                for (int k = 0; k < route_name[i].length; k++) {
                    seat_position[i][j][k] = new String[BOOKING_MONTHS][31][];
                    for (int l = 0; l < BOOKING_MONTHS; l++) {
                        for (int m = 0; m < 31; m++) {
                            seat_position[i][j][k][l][m] = seat.clone();
                        }
                    }
                }
            }
        }
    }

    void centerprinter(String p) {
        int co = (30 - p.length()) / 2;
        for (int i = 0; i < co; i++)
            System.out.print(" ");
        System.out.println(p.toUpperCase());
    }

    static boolean isDigits(String s) {
        if (s == null || s.isEmpty())
            return false;
        for (int i = 0; i < s.length(); i++)
            if (s.charAt(i) < '0' || s.charAt(i) > '9')
                return false;
        return true;
    }

    /**
     * Reads one word from the user and turns it into a number.
     * Returns -1 for "back", -2 for "exit" and -3 for invalid input.
     */
    int s_to_i() {
        String n = sc.next();
        if (n.equalsIgnoreCase("back"))
            return -1;
        if (n.equalsIgnoreCase("exit"))
            return -2;
        if (!isDigits(n) || n.length() > 9) {
            System.out.println("Enter only number.");
            return -3;
        }
        return Integer.parseInt(n);
    }

    String readPassword() {
        while (true) {
            System.out.println("ENTER YOUR PASSWORD (4-6 DIGITS, ALSO USED AS YOUR UPI PIN)");
            String s = sc.next();
            if (isDigits(s) && s.length() >= 4 && s.length() <= 6)
                return s;
            System.out.println("ENTER ONLY NUMBER (4-6 DIGITS)");
        }
    }

    static boolean validPhone(String no) {
        return isDigits(no) && no.length() == 10 && no.charAt(0) >= '6';
    }

    void entry() {
        System.out.println("########################################### ");
        System.out.println("#                                         #");
        System.out.println("#  *************************************  #");
        System.out.println("# |                  |                  | #");
        System.out.println("# |   Enter 1 for    |    Enter 2 for   | #");
        System.out.println("# |     SIGNIN       |      SIGNIN      | #");
        System.out.println("# |                  |                  | #");
        System.out.println("# |      To          |       To         | #");
        System.out.println("# |     Email ID     |   Phone Number   | #");
        System.out.println("# |                  |                  | #");
        System.out.println("# |                  |                  | #");
        System.out.println("#  *************************************  #");
        System.out.println("#                                         #");
        System.out.println("###########################################\n");
        while (true) {
            System.out.print("Enter No: ");
            String n = sc.next();
            if (n.equals("1")) {
                while (true) {
                    System.out.println("ENTER YOUR EMAIL ID");
                    String Eid = sc.next().toLowerCase();
                    boolean domainOk = Eid.endsWith("@gmail.com") || Eid.endsWith("@yahoo.com")
                            || Eid.endsWith("@mail.com") || Eid.endsWith("@edu.in.com");
                    if (domainOk && Eid.indexOf('@') > 0)
                        break;
                    System.out.println("ENTER THE VALID EMAIL ID");
                }
                pw = readPassword();
                break;
            } else if (n.equals("2")) {
                while (true) {
                    System.out.println("ENTER YOUR PHONE NUMBER");
                    String no = sc.next();
                    if (validPhone(no)) {
                        userPhone = no;
                        break;
                    }
                    System.out.println("enter valid number (10 digits, starting with 6-9)");
                }
                pw = readPassword();
                break;
            } else if (isDigits(n)) {
                System.out.println("INVALID ENTRY");
            } else {
                System.out.println("ENTER ONLY NUMBER!");
            }
        }
        System.out.println("SIGNED IN SUCCESSFULLY");
        home();
    }

    /**
     * Payment screen. Returns the payment status, or null if the payment failed.
     */
    String design(int total) {
        System.out.println("##############################################################");
        System.out.println("--------------------------------------------------------------");
        System.out.println("                    SELECT PAYMENT METHOD                     ");
        System.out.println("--------------------------------------------------------------");
        System.out.println("##############################################################");
        System.out.println(" ____________________________________________________________ ");
        System.out.println("|  ________________________________________________________  |");
        System.out.println("| |                  |                  |                  | |");
        System.out.println("| |   1:             |   2:             |   3:             | |");
        System.out.println("| |      PAYMENT     |      ONLINE      |      PAYMENT     | |");
        System.out.println("| |        IN        |      PAYMENT     |        FOR       | |");
        System.out.println("| |        BUS       |      WITH        |      CREDIT/     | |");
        System.out.println("| |                  |      UPI-ID      |      DEBIT       | |");
        System.out.println("| |                  |                  |      CARD        | |");
        System.out.println("| |__________________|__________________|__________________| |");
        System.out.println("|____________________________________________________________|\n");
        while (true) {
            System.out.print("Enter No: ");
            String n = sc.next();
            if (n.equals("1")) {
                System.out.println("PLEASE PAY RS. " + total + " TO THE CONDUCTOR IN THE BUS");
                return "CONFIRMED (PAY IN BUS)";
            } else if (n.equals("2")) {
                return upiPayment(total) ? "CONFIRMED (PAID BY UPI)" : null;
            } else if (n.equals("3")) {
                return cardPayment(total) ? "CONFIRMED (PAID BY CARD)" : null;
            } else {
                System.out.println("Invalid input");
            }
        }
    }

    boolean upiPayment(int total) {
        String[] handles = { "@oksbi", "@ybl", "@okaxis", "@okicici", "@fam", "@ptyes", "@okhdfc", "@paytm" };
        while (true) {
            System.out.println("enter UPI ID");
            String UID = sc.next().toLowerCase();
            boolean ok = false;
            for (String h : handles)
                if (UID.endsWith(h) && UID.length() > h.length())
                    ok = true;
            if (ok)
                break;
            System.out.println("enter valid UPI ID");
        }
        System.out.println("SCANNER FOR ONLINE PAYMENT");
        System.out.println(" ____. . .. . .      .____");
        System.out.println("| :: |  ::   :  : ::| :: |");
        System.out.println("| :: |::  :: :: :: :| :: |");
        System.out.println("|____|: ::: : ::  ::|____|");
        System.out.println(":: ::: :  :::: :  :     ::");
        System.out.println(": ::::    ::::  :: ::   ::");
        System.out.println(":  :  :: : :: ::  :::    :");
        System.out.println(" ::::: :  :: ::: :   :::::");
        System.out.println(":::  :::  ::: : ::  :: :::");
        System.out.println("::::::  :: :::  ::::::: ::");
        System.out.println(" ____::: :: ::  : : : : ::");
        System.out.println("| :: |  ::  ::  :::::  :::");
        System.out.println("| :: | :::  ::: ::  :::: .");
        System.out.println("|____|     ::   :    ::..:\n\n");

        System.out.println(" ________________________");
        System.out.println("|#                       |");
        System.out.println("|                        |");
        System.out.println(String.format("|%-24s|", "      RS. " + total));
        System.out.println("|                        |");
        System.out.println("|    TO SMIT GONDALIYA   |");
        System.out.println("|                        |");
        System.out.println("|                        |");
        System.out.println("|                        |");
        System.out.println("|                        |");
        System.out.println("|________________________|");
        System.out.println("|       |        |       |");
        System.out.println("|   1   |    2   |   3   |");
        System.out.println("|_______|________|_______|");
        System.out.println("|       |        |       |");
        System.out.println("|   4   |    5   |   6   |");
        System.out.println("|_______|________|_______|");
        System.out.println("|       |        |       |");
        System.out.println("|   7   |    8   |   9   |");
        System.out.println("|_______|________|_______|");
        System.out.println("|       |        |       |");
        System.out.println("|   .   |    0   |   <   |");
        System.out.println("|_______|________|_______|");
        System.out.println("|    From famX Account   |");
        System.out.println("|________________________|");
        System.out.println("|                        |");
        System.out.println("|          PAY           |");
        System.out.println("|________________________|");
        while (true) {
            System.out.println("ENTER THE PAY OF AMOUNT :");
            String amount = sc.next();
            if (!isDigits(amount))
                System.out.println("ENTER ONLY NUMBER!");
            else if (!amount.replaceFirst("^0+(?=.)", "").equals("" + total))
                System.out.println("ENTER THE VALID AMOUNT! (RS. " + total + ")");
            else
                break;
        }
        System.out.println(" ________________________");
        System.out.println("|#                       |");
        System.out.println("|                        |");
        System.out.println("|                        |");
        System.out.println("|                        |");
        System.out.println("|                        |");
        System.out.println("|   ___  ___  ___  ___   |");
        System.out.println("|                        |");
        System.out.println("|                        |");
        System.out.println("|                        |");
        System.out.println("|_______ ________ _______|");
        System.out.println("|       |        |       |");
        System.out.println("|   1   |    2   |   3   |");
        System.out.println("|_______|________|_______|");
        System.out.println("|       |        |       |");
        System.out.println("|   4   |    5   |   6   |");
        System.out.println("|_______|________|_______|");
        System.out.println("|       |        |       |");
        System.out.println("|   7   |    8   |   9   |");
        System.out.println("|_______|________|_______|");
        System.out.println("|       |        |       |");
        System.out.println("|   .   |    0   |   <   |");
        System.out.println("|_______|________|_______|");
        System.out.println("|                        |");
        System.out.println("|     ENTER THE PIN      |");
        System.out.println("|________________________|");
        System.out.println("|                        |");
        System.out.println("|     FROM FAM PAYY      |");
        System.out.println("|________________________|");
        System.out.println("|                        |");
        System.out.println("|         ENTER          |");
        System.out.println("|________________________|");
        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.println("ENTER THE PIN :");
            String pin = sc.next();
            if (pin.equals(pw)) {
                System.out.println("OK DONE PAYMENT");
                return true;
            }
            if (attempt < 3)
                System.out.println("WRONG PIN! " + (3 - attempt) + " ATTEMPT(S) LEFT");
        }
        System.out.println("PAYMENT DECLINED \n TOO MANY ATTEMPTS!!!");
        return false;
    }

    boolean cardPayment(int total) {
        System.out.println("YOU PAY RUPEES  " + total);
        sc.nextLine(); // clear the rest of the previous line
        while (true) {
            System.out.println("enter credit/debit card number (16 digits)");
            String num = sc.nextLine().trim();
            boolean ok = false;
            if (num.length() == 19 && num.charAt(4) == ' ' && num.charAt(9) == ' ' && num.charAt(14) == ' ')
                ok = isDigits(num.replace(" ", ""));
            else if (num.length() == 16)
                ok = isDigits(num);
            if (ok) {
                System.out.println("OK DONE PAYMENT");
                return true;
            }
            System.out.println("enter valid Card number");
        }
    }

    void book() {
        System.out.println("##################################################################");
        System.out.println("#                                                                #");
        System.out.println("#  ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~  #");
        System.out.println("#                                                                #");
        System.out.println("#    |------------|                            |------------|    #");
        System.out.println("#    |  Enter 1   |                            |   Enter 2  |    #");
        System.out.println("#    |   for      |                            |    for     |    #");
        System.out.println("#    | Booking    |                            |Cancellation|    #");
        System.out.println("#    |------------|       |------------|       |------------|    #");
        System.out.println("#                         |  Enter 4   |                         #");
        System.out.println("#                         |   for      |                         #");
        System.out.println("#                         | View Ticket|                         #");
        System.out.println("#    |------------|       |------------|       |------------|    #");
        System.out.println("#    |   Enter 3  |                            |   Enter 5  |    #");
        System.out.println("#    |    for     |                            |    for     |    #");
        System.out.println("#    |local Ticket|                            |    EXIT    |    #");
        System.out.println("#    |------------|                            |------------|    #");
        System.out.println("#                                                                #");
        System.out.println("#  ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~  #");
        System.out.println("#                                                                #");
        System.out.println("##################################################################");
    }

    void home() {
        while (homeloop) {
            book();
            System.out.println("(Type 'back' to go back or 'exit' to quit at any prompt)");
            System.out.print("Enter No:");
            int p = s_to_i();
            switch (p) {
                case -1:
                case -2:
                case 5:
                    homeloop = false;
                    break;
                case 1:
                    booking();
                    break;
                case 2:
                    cancellation();
                    break;
                case 3:
                    System.out.print("From: ");
                    String pickup = sc.next().toLowerCase();
                    if (pickup.equals("exit")) {
                        homeloop = false;
                    } else if (!pickup.equals("back")) {
                        System.out.print("To: ");
                        String drop = sc.next().toLowerCase();
                        if (drop.equals("exit"))
                            homeloop = false;
                        else if (!drop.equals("back"))
                            bookticket(pickup, drop);
                    }
                    break;
                case 4:
                    viewticket();
                    break;
                case -3:
                    break;
                default:
                    System.out.println("Invalid input");
                    break;
            }
        }
        System.out.println("\nThank you for using MYBUS!");
    }

    boolean stationExists(String s) {
        for (String[] route : route_name)
            for (String st : route)
                if (st.equals(s))
                    return true;
        return false;
    }

    /** Asks for a station name. Returns "back", "exit" or a valid station. */
    String readStation(String label) {
        while (true) {
            System.out.print(label);
            String s = sc.next().toLowerCase();
            if (s.equals("back") || s.equals("exit") || stationExists(s))
                return s;
            System.out.println("No station found");
        }
    }

    static int indexOf(String[] arr, String s) {
        for (int i = 0; i < arr.length; i++)
            if (arr[i].equals(s))
                return i;
        return -1;
    }

    double fare(int km) {
        if (km <= 100)
            return km * 1;
        else if (km <= 250)
            return km * 0.90;
        else if (km <= 400)
            return km * 0.80;
        else if (km <= 600)
            return km * 0.70;
        else if (km <= 800)
            return km * 0.65;
        else
            return km * 0.60;
    }

    void booking() {
        String From = readStation("From: ");
        if (From.equals("back"))
            return;
        if (From.equals("exit")) {
            homeloop = false;
            return;
        }
        String To = readStation("To: ");
        if (To.equals("back"))
            return;
        if (To.equals("exit")) {
            homeloop = false;
            return;
        }
        if (From.equals(To)) {
            System.out.println("From and To can not be same");
            return;
        }

        // ---- month ----
        int[] allowed = new int[BOOKING_MONTHS];
        String allowedText = "";
        for (int i = 0; i < BOOKING_MONTHS; i++) {
            allowed[i] = (m0 - 1 + i) % 12 + 1;
            allowedText += (i == 0 ? "" : ", ") + allowed[i];
        }
        int m, mIdx;
        while (true) {
            System.out.println("Enter month (" + allowedText + ")");
            m = s_to_i();
            if (m == -1)
                return;
            if (m == -2) {
                homeloop = false;
                return;
            }
            mIdx = -1;
            for (int i = 0; i < BOOKING_MONTHS; i++)
                if (allowed[i] == m)
                    mIdx = i;
            if (mIdx >= 0)
                break;
            if (m != -3)
                System.out.println("You can only book tickets for months " + allowedText);
        }
        int year = date0.getYear() + (m < m0 ? 1 : 0);
        int daysInMonth = YearMonth.of(year, m).lengthOfMonth();

        // ---- date ----
        int d;
        while (true) {
            System.out.println("Enter date");
            d = s_to_i();
            if (d == -1)
                return;
            if (d == -2) {
                homeloop = false;
                return;
            }
            if (d == -3)
                continue;
            if (d < 1 || d > daysInMonth)
                System.out.println("Enter valid date (1-" + daysInMonth + ")");
            else if (mIdx == 0 && d < d0)
                System.out.println("You can not book in past");
            else
                break;
        }

        // ---- find buses on every route that goes From -> To ----
        List<int[]> buses = new ArrayList<>(); // {route, timing, fromIndex, toIndex}
        for (int i = 0; i < route_name.length; i++) {
            int a = indexOf(route_name[i], From);
            int b = indexOf(route_name[i], To);
            if (a >= 0 && b >= 0 && a < b) {
                for (int l = 0; l < base_timing[i].length; l++)
                    buses.add(new int[] { i, l, a, b });
            }
        }
        if (buses.isEmpty()) {
            System.out.println("Sorry, no bus service is available for your selection");
            return;
        }
        for (int k = 0; k < buses.size(); k++) {
            int i = buses.get(k)[0], l = buses.get(k)[1], a = buses.get(k)[2], b = buses.get(k)[3];
            int busFare = (int) fare(route_km[i][b] - route_km[i][a]);
            System.out.println("Bus " + (k + 1));
            System.out.println(" ________________________________________");
            System.out.println(String.format("|%-30s%10s|", detail[i][4], "INR " + busFare));
            System.out.println(String.format("|%-40s|",
                    route_name[i][0] + " - " + route_name[i][route_name[i].length - 1]));
            System.out.print("|");
            time_printer(base_timing[i][l] + base_route_time[i][a]);
            System.out.print(" ------");
            time_printer(base_route_time[i][b] - base_route_time[i][a]);
            System.out.print("------ ");
            time_printer(base_timing[i][l] + base_route_time[i][b]);
            System.out.println("  |");
            System.out.println(String.format("|%-40s|", "Tripcode : " + detail[i][5]));
            System.out.println("|________________________________________|");
        }
        int bn;
        while (true) {
            System.out.print("Enter bus No: ");
            bn = s_to_i();
            if (bn == -1)
                return;
            if (bn == -2) {
                homeloop = false;
                return;
            }
            if (bn >= 1 && bn <= buses.size())
                break;
            if (bn != -3)
                System.out.println("Enter bus No between 1 and " + buses.size());
        }
        int[] sel = buses.get(bn - 1);
        int c = sel[0], n = sel[1], a = sel[2], b = sel[3];
        km = route_km[c][b] - route_km[c][a];
        prize = fare(km);

        // ---- mobile number (needed for cancellation) ----
        String mobile = userPhone;
        while (mobile.isEmpty()) {
            System.out.print("Enter mobile no: ");
            String mo = sc.next();
            if (mo.equalsIgnoreCase("back"))
                return;
            if (mo.equalsIgnoreCase("exit")) {
                homeloop = false;
                return;
            }
            if (validPhone(mo))
                mobile = mo;
            else
                System.out.println("enter valid number (10 digits, starting with 6-9)");
        }

        if (!seat(c, n, a, b, mIdx, d - 1))
            return;

        int total = (int) prize * nsn;
        String[] row = new String[H_COLS];
        row[H_FROM] = From;
        row[H_TO] = To;
        row[H_PNR] = PNR + nPNR++;
        row[H_TRIP] = detail[c][5];
        row[H_MOBILE] = mobile;
        row[H_CLASS] = detail[c][4];
        row[H_SEATS] = seat_h;
        row[H_PERSONS] = sn;
        row[H_MONEY] = "" + total;
        row[H_DATE] = d + " / " + m + " / " + year;
        row[H_STATUS] = "PAYMENT PENDING";
        row[H_ROUTE] = "" + c;
        row[H_BUS] = "" + n;
        row[H_A] = "" + a;
        row[H_B] = "" + b;
        row[H_M] = "" + mIdx;
        row[H_D] = "" + (d - 1);
        histry = Arrays.copyOf(histry, histry.length + 1);
        histry[histry.length - 1] = row;

        System.out.println();
        System.out.println("     Ticket details");
        System.out.println();
        printTicket(row);
        String status = design(total);
        if (status == null) {
            releaseSeats(row);
            row[H_STATUS] = "PAYMENT FAILED - TICKET NOT BOOKED";
        } else {
            row[H_STATUS] = status;
        }
        System.out.println("TICKET STATUS: " + row[H_STATUS]);
        System.out.println("Your PNR No is " + row[H_PNR] + " (keep it for view / cancel)");
    }

    void printTicket(String[] row) {
        System.out.println("PNR No: " + row[H_PNR]);
        System.out.println("Trip code: " + row[H_TRIP]);
        System.out.println("Class: " + row[H_CLASS]);
        System.out.println("Date: " + row[H_DATE]);
        System.out.println("From: " + row[H_FROM]);
        System.out.println("To: " + row[H_TO]);
        System.out.println("Seat No: " + row[H_SEATS]);
        System.out.println("Passengers: " + row[H_PERSONS]);
        System.out.println("Mobile No: " + row[H_MOBILE]);
        System.out.println("Total money: " + row[H_MONEY]);
    }

    boolean isSeat(int v) {
        return isDigits(seat[v]);
    }

    /** true if the seat is booked on any part of the journey a -> b */
    boolean seatTaken(int c, int n, int a, int b, int m, int d, int v) {
        for (int x = a; x < b; x++)
            if (seat_position[c][n][x][m][d][v].equals("*"))
                return true;
        return false;
    }

    int freeSeats(int c, int n, int a, int b, int m, int d) {
        int free = 0;
        for (int v = 0; v < seat.length; v++)
            if (isSeat(v) && !seatTaken(c, n, a, b, m, d, v))
                free++;
        return free;
    }

    void printSeats(int c, int n, int a, int b, int m, int d) {
        for (int v = 0; v < seat.length; v++) {
            if (isSeat(v) && seatTaken(c, n, a, b, m, d, v))
                System.out.print(String.format("%" + seat[v].length() + "s ", "*"));
            else
                System.out.print(seat[v] + " ");
        }
        System.out.println();
    }

    void setSeat(int c, int n, int a, int b, int m, int d, int v, String value) {
        for (int x = a; x < b; x++)
            seat_position[c][n][x][m][d][v] = value;
    }

    void releaseSeats(String[] row) {
        if (row[H_SEATS] == null || row[H_SEATS].isEmpty())
            return;
        int c = Integer.parseInt(row[H_ROUTE]), n = Integer.parseInt(row[H_BUS]);
        int a = Integer.parseInt(row[H_A]), b = Integer.parseInt(row[H_B]);
        int m = Integer.parseInt(row[H_M]), d = Integer.parseInt(row[H_D]);
        for (String s : row[H_SEATS].split(", ")) {
            int v = indexOf(seat, s);
            if (v >= 0)
                setSeat(c, n, a, b, m, d, v, seat[v]);
        }
    }

    /** Seat selection. Returns false if the user went back / exited. */
    boolean seat(int c, int n, int a, int b, int m, int d) {
        int ts;
        while (true) {
            System.out.print("Enter total No. of Passengers: ");
            ts = s_to_i();
            if (ts == -1)
                return false;
            if (ts == -2) {
                homeloop = false;
                return false;
            }
            if (ts == -3)
                continue;
            int free = freeSeats(c, n, a, b, m, d);
            if (ts == 0)
                System.out.println("No. of passengers can not be Zero");
            else if (ts > MAX_PASSENGERS)
                System.out.println("No. of passengers can not be greater than " + MAX_PASSENGERS);
            else if (ts > free) {
                System.out.println("Available seats are less than requested seats. Only " + free + " seat(s) left.");
                if (free == 0)
                    return false;
            } else
                break;
        }
        List<Integer> chosen = new ArrayList<>();
        seat_h = "";
        for (int i = 1; i <= ts; i++) {
            while (true) {
                printSeats(c, n, a, b, m, d);
                System.out.println("Enter passenger " + i + " seat no:");
                String psn = sc.next();
                if (psn.equalsIgnoreCase("back") || psn.equalsIgnoreCase("exit")) {
                    for (int v : chosen) // undo seats chosen so far
                        setSeat(c, n, a, b, m, d, v, seat[v]);
                    if (psn.equalsIgnoreCase("exit"))
                        homeloop = false;
                    return false;
                }
                int v = indexOf(seat, psn);
                if (!isDigits(psn) || v < 0)
                    System.out.println("No seat found");
                else if (seatTaken(c, n, a, b, m, d, v))
                    System.out.println("Seat already booked, choose another seat");
                else {
                    setSeat(c, n, a, b, m, d, v, "*");
                    chosen.add(v);
                    System.out.println("Seat selected");
                    seat_h += (i < ts) ? psn + ", " : psn;
                    break;
                }
            }
        }
        nsn = ts;
        sn = "" + ts;
        return true;
    }

    void time_printer(int m) {
        m = ((m % 1440) + 1440) % 1440;
        System.out.print(String.format("%02d:%02d:00", m / 60, m % 60));
    }

    void cancellation() {
        while (true) {
            System.out.print("Enter PNR no:");
            String p = sc.next();
            if (p.equalsIgnoreCase("back"))
                return;
            if (p.equalsIgnoreCase("exit")) {
                homeloop = false;
                return;
            }
            int idx = -1;
            for (int i = 1; i < histry.length; i++)
                if (p.equalsIgnoreCase(histry[i][H_PNR]))
                    idx = i;
            if (idx == -1) {
                System.out.println("Invalid PNR No.");
                continue;
            }
            String[] row = histry[idx];
            if (!row[H_STATUS].startsWith("CONFIRMED")) {
                System.out.println("This ticket is not active (" + row[H_STATUS] + ")");
                return;
            }
            while (true) {
                System.out.print("Enter mobile no:");
                String m = sc.next();
                if (m.equalsIgnoreCase("back"))
                    return;
                if (m.equalsIgnoreCase("exit")) {
                    homeloop = false;
                    return;
                }
                if (m.equals(row[H_MOBILE])) {
                    releaseSeats(row);
                    row[H_STATUS] = "TICKET CANCELLED";
                    System.out.println();
                    System.out.println("Ticket Cancelled.");
                    System.out.println();
                    return;
                }
                System.out.println("Invalid mobile No. (it must match the number used for booking)");
            }
        }
    }

    void viewticket() {
        System.out.println("    Track Ticket");
        System.out.print("Enter PNR No: ");
        String pnr = sc.next();
        boolean found = false;
        for (int i = 1; i < histry.length; i++) {
            if (histry[i][H_PNR].equalsIgnoreCase(pnr)) {
                found = true;
                System.out.println("     Ticket details");
                printTicket(histry[i]);
                System.out.println("Status: " + histry[i][H_STATUS]);
            }
        }
        if (!found)
            System.out.println("No ticket found with PNR No " + pnr);
        System.out.println("Enter any for back");
        sc.next();
    }

    void bookticket(String pickup, String drop) {
        km = 0;
        for (int i = 0; i < route_name.length; i++) {
            int a = indexOf(route_name[i], pickup);
            int b = indexOf(route_name[i], drop);
            if (a < 0 || b < 0 || a == b)
                continue;
            int dist = Math.abs(route_km[i][b] - route_km[i][a]);
            if (km == 0 || dist < km) {
                km = dist;
                travel_bus = detail[i][2];
                if (route_km[i][a] > route_km[i][b])
                    depot_name = route_name[i][0].toUpperCase() + " DEPOT";
                else
                    depot_name = route_name[i][route_name[i].length - 1].toUpperCase() + " DEPOT";
            }
        }
        time0 = LocalTime.now();
        String time2 = time0.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        double localFare;
        if (km <= 100)
            localFare = km * 1;
        else if (km <= 250)
            localFare = km * 0.95;
        else if (km <= 400)
            localFare = km * 0.90;
        else if (km <= 600)
            localFare = km * 0.80;
        else if (km <= 800)
            localFare = km * 0.75;
        else
            localFare = km * 0.70;
        System.out.println();
        if (km != 0) {
            System.out.println("            MYBUS             ");
            centerprinter(depot_name);
            System.out.println("NO:00" + ticket_no + "            " + travel_bus);
            System.out.println(date0 + "            " + time2);
            ticket_no++;
            centerprinter(pickup + " -- " + drop);
            System.out.println("   TOT. DISTANCE :   " + km + " KMS");
            System.out.println("TCLL:0.00   INS:0.00   HR:0.00");
            System.out.println("          " + (int) localFare + " RUPEES");
            km = 0;
        } else
            System.out.println("No such route found for " + pickup + " to " + drop);
        System.out.println("\nEnter any for back");
        sc.next();
    }

    public static void main(String[] args) {
        System.out.println();
        System.out.println("      Welcome To MYBUS");
        BRS obj = new BRS();
        obj.seat_set();
        try {
            obj.entry();
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Goodbye!");
        }
    }
}
