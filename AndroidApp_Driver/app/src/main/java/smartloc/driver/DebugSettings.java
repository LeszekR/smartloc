package smartloc.driver;

import android.util.Log;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import smartloc.driver.order.Order;
import smartloc.driver.order.Status;
import smartloc.driver.order.entries.Entry;
import smartloc.driver.order.entries.Loading;
import smartloc.driver.persistentData.PersistentData;

public class DebugSettings {
    public static final boolean USE_SMS = false;
    public static final boolean USE_FAKE_PHONE_NUMBER = true;
    public static final String FAKE_PHONE_NUMBER = "692704802";

    public static void doDebugInit() {
        addExampleOrder();
    }

    private static void addExampleOrder() {
        PersistentData persistentData = Main.getInstance().getPersistentData();

        Set<Order> orders = new HashSet<>();//persistentData.getOrders();

        if( !orders.isEmpty() )
            return;

        List<Entry> entries = new ArrayList<>();

        Loading loading1 = new Loading(new Date(),
                true,
                new Date(),
                true,
                "Fabryka mebli skórzanych \"Fotelik\"",
                "Miasto jakieś",
                "80",
                "307",
                "Prosty Zakręt",
                8,
                40,
                90.349f,
                -39.12f);

        entries.add(loading1);

        Loading loading2 = new Loading(new Date(),
                true,
                new Date(),
                true,
                "Fabryka jakaśtam",
                "Jakieś miasto",
                "30",
                "100",
                "Ulica ABC",
                1,
                2,
                -35.859f,
                71.94f);

        entries.add(loading2);

        Order order = new Order(0,
                "16000286",
                Status.CURRENT,
                "plandeka",
                "neutralny, środki chemiczne, blacha w rolkach",
                "8165A/900-300/400m/632a/924c",
                "",
                entries);

        orders.add(order);
        persistentData.setOrders(orders);
    }
}
