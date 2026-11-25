import ulpgc.software.BookServer;

public class Main {
    public static void main() {
        BookServer s = new BookServer(8080);
        s.run();
    }
}
