import service.*;
import ui.*;

public class Main {

    public static void main(String[] args) {

        ScholarService service = new ScholarService();

        DataLoader.load(service);

        new ScholarGUI(service);
    }
}