package android.util;

// Found this Stack Overflow thread for mocking Log.e/d/i/w
// https://stackoverflow.com/questions/36787449/how-to-mock-method-e-in-log
public class Log {
    public static int d(String tag, String msg) {
        System.out.println("DEBUG: " + tag + ": " + msg);
        return 0;
    }

    public static int i(String tag, String msg) {
        System.out.println("INFO: " + tag + ": " + msg);
        return 0;
    }

    public static int w(String tag, String msg) {
        System.out.println("WARN: " + tag + ": " + msg);
        return 0;
    }

    public static int e(String tag, String msg) {
        System.out.println("ERROR: " + tag + ": " + msg);
        return 0;
    }

    public static int e(String tag, String msg, Throwable tr) {
        System.out.println("ERROR: " + tag + ": " + msg);
        if (tr != null) {
            System.out.println("Throwable: " + tr.getMessage());
            tr.printStackTrace(System.out);
        }
        return 0;
    }

    // add other methods if required...
}