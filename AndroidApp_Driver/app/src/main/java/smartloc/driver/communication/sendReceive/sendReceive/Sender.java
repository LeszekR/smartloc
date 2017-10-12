package smartloc.driver.communication.sendReceive.sendReceive;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import smartloc.driver.communication.compression.Compressor;
import smartloc.driver.communication.compression.PacketCompareByTime;
import smartloc.driver.communication.packetToServerHandlers.PacketToServerHandler_ReportPosition;
import smartloc.driver.communication.sendReceive.raw.RawSendMethod;
import smartloc.driver.communication.sendReceive.raw.RawSender;
import smartloc.driver.main.Main;
import smartloc.driver.utils.DebugSettings;
import smartloc.driver.utils.MyLog;
import smartloc.driver.utils.Util;
import smartloc.driver.communication.packet.CompositePacket;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.sendReceive.rawNetwork.RawSender_Http;


/**
 * Sends recorded messages and locations to the server.
 */
//==================================================================================================
public class Sender {

    private static final String LOG_TAG = "Sender";

    //Constants
    private static final int MS_BETWEEN_TRY_SEND = 1000 * 5;
    private static final long MS_UNTIL_TRY_SEND_BY_SMS = 1000L * 60L * 60L * 24L * 2L; // 2 days

    //Data
    private int msUntilTrySend;


    // PUBLIC
    //==============================================================================================
    public void update() {
        msUntilTrySend -= Main.UPDATE_DELTA_MS;

        if (msUntilTrySend <= 0)
            trySendScheduledPackets();
    }


    //----------------------------------------------------------------------------------------------
    /**
     * Tries to send all packets recorded in SharedPreferences, which ar not yet being sent.
     * First will try to send them via network, if that fails - via sms.
     */
    public void trySendScheduledPackets() {
        msUntilTrySend = MS_BETWEEN_TRY_SEND;

        Set<Packet> packetsToSend;

        packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();
        if (packetsToSend.isEmpty())
            return;

        trySendScheduledPackets_network(packetsToSend);


        // Sending via network will have removed all successfully sent packets,
        // hence we need to get new packetsToSend and check if there are any left.
        // See : RawSender_Http.handleAsyncHttpRequestResponse()
        packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();
        if (packetsToSend.isEmpty())
            return;

        // check if any of the unsent packets have waited long enough to be sent via sms
        if (!isTimeForSms(packetsToSend))
            return;

        trySendScheduledPackets_sms(packetsToSend);
    }


    // PRIVATE
    //==============================================================================================
    private void trySendScheduledPackets_network(Set<Packet> packetsToSend) {

        if (!Util.isNetworkConnected())
            return;

        RawSender rawSender = Main.getInstance().getScheduler().getRawSender();
        RawSender_Http httpRawSender = rawSender.getHttpRawSender();


        // leave only those which are not being sent by the http sender right now
        List<Packet> allPacketsNotBeingSent = new ArrayList<>();
        for (Packet packet : packetsToSend)
            if (!httpRawSender.isBeingSent(packet))
                allPacketsNotBeingSent.add(packet);

        // TODO usunąć logi po testach
        MyLog.d(LOG_TAG, "******************************");
        MyLog.d(LOG_TAG, " preparing to send some packets.");
        DebugSettings.logAllPacketsInList(httpRawSender.getPacketsBeingSent(), false);
        List<Packet> packsToSend = new ArrayList<Packet>(packetsToSend);
        Collections.sort(packsToSend, new PacketCompareByTime());
        for (Packet packet : packsToSend) {
            if (httpRawSender.isBeingSent(packet)) {
                List<String> vars = packet.getVars();
                MyLog.d(LOG_TAG, "********* BEING SENT: time: " + vars.get(0) + ", lng: " + vars.get(1) + ", lat: " + vars.get(2));
            }
        }
        MyLog.d(LOG_TAG, "******************************");

        if (allPacketsNotBeingSent.isEmpty())
            return;

        List<CompositePacket> compositePackets = mergeIntoCompositePackets(allPacketsNotBeingSent);

        for (CompositePacket compositePacket : compositePackets)
            rawSender.trySend(compositePacket, RawSendMethod.NETWORK);
    }

    //----------------------------------------------------------------------------------------------
    private void trySendScheduledPackets_sms(Set<Packet> packetsToSend) {

        RawSender rawSender = Main.getInstance().getScheduler().getRawSender();
        if (!rawSender.getSmsRawSender().canSendSmsNow())
            return;

        List<Packet> packetsToSendAllowedForSms = new ArrayList<>();
        for (Packet packet : packetsToSend)
            if (packet.getPacketTypeToServer().getCanBeSentViaSms())
                packetsToSendAllowedForSms.add(packet);

        if (packetsToSendAllowedForSms.isEmpty())
            return;


        List<CompositePacket> compositePackets = mergeIntoCompositePackets(packetsToSendAllowedForSms);

        for (CompositePacket compositePacket : compositePackets)
            rawSender.trySend(compositePacket, RawSendMethod.SMS);
    }

//    //----------------------------------------------------------------------------------------------
//    private void mergeIntoComposites_ThenSend(RawSender rawSender, List<Packet> packets, RawSendMethod method) {
//        List<CompositePacket> compositePackets = mergeIntoCompositePackets(packets);
//        for (CompositePacket compositePacket : compositePackets)
//            rawSender.trySend(compositePacket, method);
//    }

    //----------------------------------------------------------------------------------------------
    /**
     * Checks if there's at least 1 packet which can be sent via sms
     * and which we first tried to send a long enough time ago.
     *
     * @param packetsToSend
     * @return
     */
    private boolean isTimeForSms(Set<Packet> packetsToSend) {

        long timeNow = System.currentTimeMillis();

        for (Packet packet : packetsToSend) {
            if (packet.getPacketTypeToServer().getCanBeSentViaSms())
                if (timeNow - packet.getTimeWhenFirstScheduledToSend() >= MS_UNTIL_TRY_SEND_BY_SMS)
                    return true;
        }
        return false;
    }

    //----------------------------------------------------------------------------------------------
    // note that normally we could just merge them into a single CompositePacket which would be trivial,
    // however some packets have to be sent individually like the authorization packet
    //
    private List<CompositePacket> mergeIntoCompositePackets(List<Packet> packets) {

        List<CompositePacket> compositePackets = new ArrayList<>();
        List<Packet> locations = new ArrayList<>();
        List<Packet> remainingPackets = new ArrayList<>();

        for (Packet packet : packets) {

            // ... first, get all the packets which have to be sent individually
            if (packet.getPacketTypeToServer().getHasToBeSentIndividually())
                compositePackets.add(new CompositePacket(packet));

//            // ... second, separate locations into their own composite packet
//            else if (packet.getPacketTypeToServer().getSymbol() == 'p')
//                locations.add(packet);

            // ... then, merge the rest into one single composite packet
            else
                remainingPackets.add(packet);
        }


//        if (!locations.isEmpty())
//            remainingPackets.add(PacketToServerHandler_ReportPosition.build(locations));

        if (!remainingPackets.isEmpty())
            compositePackets.add(new CompositePacket(remainingPackets));

        return compositePackets;
    }
}
