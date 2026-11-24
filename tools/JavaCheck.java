/** Run by demo.cmd and demo.sh before they compile the demo. A single file, so it also starts on JDK 11 to 21. */
public class JavaCheck {
    public static void main(String[] args) {
        int found = Runtime.version().feature();
        if (found >= 22) {
            return;
        }
        System.out.println("This demo needs JDK 22 or newer, found " + found + ". With an older JDK run: "
                + "mvnw -B verify, then java -cp target/classes preflight.Main demo");
        System.exit(3);
    }
}
