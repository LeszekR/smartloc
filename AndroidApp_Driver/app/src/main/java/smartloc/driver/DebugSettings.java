package smartloc.driver;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import smartloc.driver.order.Order;
import smartloc.driver.order.Status;
import smartloc.driver.order.entries.Entry;
import smartloc.driver.order.entries.FinalCustoms;
import smartloc.driver.order.entries.Loading;
import smartloc.driver.persistentData.PersistentData;

public class DebugSettings {
    public static final boolean USE_SMS = false;
    public static final boolean USE_FAKE_PHONE_NUMBER = false;
    public static final String FAKE_PHONE_NUMBER = "123456789";
    public static final boolean SKIP_GOOGLE_PLAY_SERVICES_CHECK = false;
    public static final boolean ADD_DEBUG_BUTTON = true;

    public static void doDebugInit() {
        //addExampleOrder();
    }

    public static void doDebugLateInit() {
    }

    private static void addExampleOrder() {
        PersistentData persistentData = Main.getInstance().getPersistentData();

        Set<Order> orders = new HashSet<>();//persistentData.getOrders();

        if (!orders.isEmpty())
            return;

        Order order1;
        {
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
                    "8",
                    "40",
                    true,
                    90.349f,
                    -39.12f);

            entries.add(loading1);

            Loading loading2 = new Loading(new Date(),
                    true,
                    null,
                    true,
                    "Fabryka jakaśtam",
                    "Jakieś miasto",
                    "30",
                    "100",
                    "Ulica ABC",
                    "1",
                    "2",
                    true,
                    -35.859f,
                    71.94f);

            entries.add(loading2);

            FinalCustoms finalCustoms = new FinalCustoms(new Date(),
                    true,
                    new Date(),
                    true,
                    "Fabryka jakaśtam",
                    "Jakieś miasto",
                    "30",
                    "100",
                    "Ulica ABC",
                    "1",
                    "2",
                    true,
                    -35.859f,
                    71.94f);

            entries.add(finalCustoms);

            order1 = new Order(0,
                    "16000286",
                    Status.CURRENT,
                    "plandeka",
                    "neutralny, środki chemiczne, blacha w rolkach",
                    "8165A/900-300/400m/632a/924c",
                    "",
                    entries);
        }

        Order order2;
        {
            List<Entry> entries = new ArrayList<>();

            Loading loading1 = new Loading(new Date(),
                    true,
                    new Date(),
                    true,
                    "ABC \"BBB\"",
                    "Miasto jakieś",
                    "80",
                    "307",
                    "Prosty Zakręt",
                    "8",
                    "40",
                    true,
                    90.349f,
                    -39.12f);

            entries.add(loading1);

            Loading loading2 = new Loading(new Date(),
                    true,
                    new Date(),
                    true,
                    "A B C",
                    "Miasto",
                    "30",
                    "100",
                    "Ulica ABC",
                    "1",
                    "2",
                    true,
                    -35.859f,
                    71.94f);

            entries.add(loading2);

            order2 = new Order(1,
                    "194871",
                    Status.FOR_LATER,
                    "cośtam",
                    "jakiś opis",
                    "3333/4444-300/5555/aaaa/gggg",
                    "",
                    entries);
        }

        orders.add(order1);
        orders.add(order2);
        persistentData.setOrders(orders);
    }
}
