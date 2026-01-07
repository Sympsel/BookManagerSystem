package prev.sympsel;

import com.formdev.flatlaf.FlatLightLaf;
import prev.sympsel.ui.SelectView;

public class Main {
    static {
        FlatLightLaf.setup();
    }
    public static void main(String[] args) {
        new SelectView();
//        new QuerySetView(new ArrayList<>(), new HashMap<>());
    }
}
