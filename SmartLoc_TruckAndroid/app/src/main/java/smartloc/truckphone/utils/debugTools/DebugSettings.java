package smartloc.truckphone.utils.debugTools;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.orders.model.Order;
import smartloc.truckphone.features.orders.model.OrderStatus;
import smartloc.truckphone.features.orders.model.OrdersStorage;
import smartloc.truckphone.features.orders.model.orderElements.Entry;
import smartloc.truckphone.features.orders.model.orderElements.FinalCustoms;
import smartloc.truckphone.features.orders.model.orderElements.Loading;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;

@Singleton
public class DebugSettings {

    // TODO preferably - remove DEBUG_SETTINGS from everywhere here after tests

    private final String TAG = getClass().getSimpleName();

    // not final FOR TESTS and ActvDebug to access and set it
    // ...........................................................
    public static boolean DEBUG_SESSION = false;
    public static boolean NO_PROBLEMS;      // this is set from storage in init
    public static long SERVER_LONG_OUT;


    // ...........................................................
    public final boolean USE_LAN_SERVER = false;
    public final boolean USE_FAKE_PHONE_NUMBER = false;
    public final boolean USE_FAKE_LOCATIONS = false;
    public final boolean USE_SMS = false;
    public final boolean SKIP_GOOGLE_PLAY_SERVICES_CHECK = false;
    public final boolean ADD_DEBUG_BUTTON = true;

    public final String SERVER_LAN_IP;
    public final String FAKE_PHONE_NUMBER = "607572007";

    @NonNull
    public static HashMap<String, Boolean> debugConf = new HashMap<String, Boolean>();

    private final Config config;
    private final ReqsStorage reqsStorage;
    private final SendStorage sendStorage;
    private final OrdersStorage ordersStorage;



    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public DebugSettings(
            @NonNull Config config,
            @NonNull ReqsStorage reqsStorage,
            @NonNull SendStorage sendStorage,
            @NonNull OrdersStorage ordersStorage) {

        this.config = config;
        this.reqsStorage = reqsStorage;
        this.sendStorage = sendStorage;
        this.ordersStorage = ordersStorage;

        SERVER_LAN_IP = config.SERVER_IP_LAN_LR;
    }


    // PUBLIC
    //==============================================================================================
    public void doDebugInit() {
        setDebugConf();
        clearPacketsToSend();
        readIsNoProblems();
        //addExampleOrder();
    }

    public void doDebugLateInit() {
    }


    // PRIVATE
    //==============================================================================================
    private void readIsNoProblems() {
        NO_PROBLEMS = reqsStorage.isNoProblems();
        MyLog.d(TAG, "....> After read from storage: NO_PROBLEMS=" + NO_PROBLEMS);
        reqsStorage.setNoProblems(false);
    }

    private void setDebugConf() {

        setConf("CHECK", true);

        setConf("AllErrors", true);
        setConf("Everything", true);
        setConf("ActvDebug", true);
        setConf("WaitingUtils", true);

        setConf("Main", false);

        setConf("AskPermissions_DIALOG", true);

        setConf("ActvOrdersAll", false);
        setConf("BaseActivity", false);
        setConf("ActvOrderCurrent", false);
        setConf("ActvDrivingStyle", false);
        setConf("ActvLog", false);
        setConf("ActvMain", false);
        setConf("ActvMessagesQuick", false);
        setConf("ActvMessages", false);

        setConf("AsyncHttpRequest", true);
        setConf("AuthenticationChecker", false);
        setConf("MyInstanceIDService", false);
        setConf("TextMessage", false);
        setConf("Messages", false);
        setConf("LocActivator", false);
        setConf("Util", false);

        setConf("COMPRESSOR", true);
        setConf("COMPOSITE", true);
        setConf("PacketHandler_TO", false);
        setConf("PacketHandler_FROM", false);

        setConf("SchedulerOutbox", true);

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

    private void setConf(@NonNull String key, boolean value) {
        debugConf.put(key, Boolean.valueOf(value));
    }

    private void clearPacketsToSend() {
        sendStorage.setPacketsToSend(new HashSet<PacketToServer>());
    }

//    //    public void logAllPacketsInList(@NonNull Set<Packet> packets, boolean sort) {
//        logAllPacketsInList(new ArrayList<Packet>(packets), sort);
//    }
//
//    //    private void logAllPacketsInList(@NonNull List<Packet> packets, boolean sort) {
//        if (sort) Collections.sort(packets, new PacketCompareByTime());
//        List<String> vars;
//
//        MyLog.d("CHECK", "PACKETS TO SEND contain now:--------------------------------");
//
//        String logText, beingSent;
//        char symbol;
//        for (Packet packet : packets) {
//            symbol = packet.getEPacketTypeToServer().getSymbol();
//            if (symbol == 'p') {
//                vars = packet.getVars();
//                logText = " => n pozycji = " + vars.size() / 3 + ", time: " + vars.get(0) + ", lng: " + vars.get(1) + ", lat: " + vars.get(2);
//            }
//            else
//                logText = " other - type: " + Character.valueOf(symbol).toString();
//
//            beingSent = rawSenderHttp.getPacketsBeingSent().contains(packet) ? " (busy) " : " (FREE) ";
//            MyLog.d("CHECK", "------------ ID: " + packet.hashCode() + beingSent + logText);
//        }
//        MyLog.d("CHECK", "------------------------------------------------------------");
//    }

    private void addExampleOrder() {

        Set<Order> orders = new HashSet<>();//ordersStorage.getOrdersAll();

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
                    OrderStatus.CURRENT,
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
                    OrderStatus.FOR_LATER,
                    "cośtam",
                    "jakiś opis",
                    "3333/4444-300/5555/aaaa/gggg",
                    "",
                    entries);
        }

        orders.add(order1);
        orders.add(order2);
        ordersStorage.setOrders(orders);
    }
}
