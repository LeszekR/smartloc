package smartloc.truckPhone.utils.debugTools;

import android.support.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import smartloc.truckPhone.communication.packet.Packet;
import smartloc.truckPhone.config.Config;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.order.Order;
import smartloc.truckPhone.order.Status;
import smartloc.truckPhone.order.entries.Entry;
import smartloc.truckPhone.order.entries.FinalCustoms;
import smartloc.truckPhone.order.entries.Loading;
import smartloc.truckPhone.persistentData.PersistentData;
import smartloc.truckPhone.utils.MyLog;


//==================================================================================================
public class DebugSettings {

    public static final boolean USE_LAN_SERVER = false;
    public static final boolean USE_FAKE_PHONE_NUMBER = false;
    public static final boolean USE_FAKE_LOCATIONS = false;
    public static final boolean USE_SMS = false;
    public static final boolean SKIP_GOOGLE_PLAY_SERVICES_CHECK = false;
    public static final boolean ADD_DEBUG_BUTTON = true;

    public static final String SERVER_LAN_IP = Config.SERVER_IP_LAN_LR;
    public static final String FAKE_PHONE_NUMBER = "607572007";

    @NonNull
    public static HashMap<String, Boolean> debugConf = new HashMap<String, Boolean>();


    // PUBLIC
    //==============================================================================================
    public static void doDebugInit() {
        setDebugConf();
        clearPacketsToSend();
        //addExampleOrder();
    }

    //----------------------------------------------------------------------------------------------
    public static void doDebugLateInit() {
    }


    // PRIVATE
    //==============================================================================================
    private static void setDebugConf() {

        setConf("CHECK", true);

        setConf("AllErrors", true);
        setConf("Everything", false);
        setConf("DebugActivity", true);

        setConf("Main", false);

        setConf("AskPermissions_DIALOG", true);

        setConf("AllOrdersActivity", false);
        setConf("BaseActivity", false);
        setConf("CurrentOrderActivity", false);
        setConf("DrivingStyleActivity", false);
        setConf("LogActivity", false);
        setConf("MainActivity", false);
        setConf("QuickMessagesActivity", false);
        setConf("TextMessagesActivity", false);

        setConf("AsyncHttpRequest", true);
        setConf("AuthenticationChecker", false);
        setConf("MyInstanceIDService", false);
        setConf("TextMessage", false);
        setConf("TextMessageUtility", false);
        setConf("TrackingOnOff", false);
        setConf("Util", false);

        setConf("COMPRESSOR", true);
        setConf("COMPOSITE", true);
        setConf("PacketHandler_TO", false);
        setConf("PacketHandler_FROM", false);

        setConf("Scheduler", true);

        setConf("Sender", true);
        setConf("RawSender", true);
        setConf("RawSender_HTTP", true);
        setConf("RawSender_SMS", true);

        setConf("Receiver", false);
        setConf("RawReceiver", false);
        setConf("RawReceiver_PUSH", false);
        setConf("RawReceiver_SMS", false);
        setConf("RawReceiver_SMS", false);

        setConf("LocationReadSave_REC", true);
        setConf("LocationReadSave_SERV", true);
        setConf("LocationSend_REC", true);
        setConf("LocationSend_SERV", true);
    }

    //----------------------------------------------------------------------------------------------
    private static void setConf(@NonNull String key, boolean value) {
        debugConf.put(key, Boolean.valueOf(value));
    }

    //----------------------------------------------------------------------------------------------
    private static void clearPacketsToSend() {
        Main.getInstance().getPersistentData().setPacketsToSend(new HashSet<Packet>());
    }

    //----------------------------------------------------------------------------------------------
    public static void logAllPacketsInList(@NonNull Set<Packet> packets, boolean sort) {
        logAllPacketsInList(new ArrayList<Packet>(packets), sort);
    }

    //----------------------------------------------------------------------------------------------
    private static void logAllPacketsInList(@NonNull List<Packet> packets, boolean sort) {
        if (sort) Collections.sort(packets, new PacketCompareByTime());
        List<String> vars;

        MyLog.d("CHECK", "PACKETS TO SEND contain now:--------------------------------");

        String logText, beingSent;
        char symbol;
        for (Packet packet : packets) {
            symbol = packet.getPacketTypeToServer().getSymbol();
            if (symbol == 'p') {
                vars = packet.getVars();
                logText = " => n pozycji = " + vars.size() / 3 + ", time: " + vars.get(0) + ", lng: " + vars.get(1) + ", lat: " + vars.get(2);
            }
            else
                logText = " other - type: " + Character.valueOf(symbol).toString();

            beingSent = Main.getInstance()
                        .getSender()
                        .getRawSender()
                        .getHttpRawSender().getPacketsBeingSent().contains(packet) ? " (busy) " : " (FREE) ";
            MyLog.d("CHECK", "------------ ID: " + packet.hashCode() + beingSent + logText);
        }
        MyLog.d("CHECK", "------------------------------------------------------------");
    }

    //----------------------------------------------------------------------------------------------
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
