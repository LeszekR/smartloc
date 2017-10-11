package smartloc.driver.communication.sendReceive.sendReceive;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import smartloc.driver.communication.compression.PacketCompareByTime;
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
    private static final long MS_UNTIL_TRY_TO_SEND_VIA_SMS = 1000L * 60L * 60L * 24L * 2L; // 2 days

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

        trySendScheduledPackets_network();
        trySendScheduledPackets_sms();
    }


    // PRIVATE
    //==============================================================================================
    private void trySendScheduledPackets_network() {

        if (!Util.isNetworkConnected())
            return;

        Set<Packet> packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();

        // if there are any packets...
        if (!packetsToSend.isEmpty()) {

            RawSender rawSender = Main.getInstance().getScheduler().getRawSender();
            RawSender_Http httpRawSender = rawSender.getHttpRawSender();

            List<Packet> packetsWaitingForSending = new ArrayList<>();

            // leave only those which are not being sent by the http sender right now
            for (Packet packet : packetsToSend)
                if (!httpRawSender.isBeingSent(packet))
                    packetsWaitingForSending.add(packet);

            // TODO usunąć logi po testach
            MyLog.d(LOG_TAG, "******************************");
            MyLog.d(LOG_TAG, " preparing to send some packets.");
            DebugSettings.logAllPacketsInList(httpRawSender.getPacketsBeingSent());
            List<Packet> packsToSend = new ArrayList<Packet>(packetsToSend);
            Collections.sort(packsToSend, new PacketCompareByTime());
            for (Packet packet : packsToSend) {
                if (httpRawSender.isBeingSent(packet)) {
                    List<String> vars = packet.getVars();
                    MyLog.d(LOG_TAG, "********* BEING SENT: time: " + vars.get(0) + ", lng: " + vars.get(1) + ", lat: " + vars.get(2));
                }
            }
            MyLog.d(LOG_TAG, "******************************");

            // try send if there are any
            if (!packetsWaitingForSending.isEmpty()) {
                List<CompositePacket> compositePackets = mergeIntoCompositePackets(packetsWaitingForSending);

                for (CompositePacket compositePacket : compositePackets)
                    rawSender.trySend(compositePacket, RawSendMethod.NETWORK);
            }
        }
    }

    //----------------------------------------------------------------------------------------------
    private void trySendScheduledPackets_sms() {
        RawSender rawSender = Main.getInstance().getScheduler().getRawSender();

        if (!rawSender.getSmsRawSender().canSendSmsNow())
            return;

        Set<Packet> packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();

        // if there are any packets...
        if (!packetsToSend.isEmpty()) {

            // let's see if there's at least 1 packet which can be sent via sms
            // and which we first tried to send a long time ago
            boolean anyLongTimeAgo = false;
            for (Packet packet : packetsToSend) {
                if (packet.getPacketTypeToServer().getCanBeSentViaSms()
                        && System.currentTimeMillis() - packet.getTimestampWhenFirstScheduledToSend() >= MS_UNTIL_TRY_TO_SEND_VIA_SMS) {
                    anyLongTimeAgo = true;
                    break;
                }
            }

            // no need to send sms
            if (!anyLongTimeAgo)
                return;

            List<Packet> filteredPacketsToSend = new ArrayList<>();
            for (Packet packet : packetsToSend)
                if (packet.getPacketTypeToServer().getCanBeSentViaSms())
                    filteredPacketsToSend.add(packet);

            // try send if there are any
            if (!filteredPacketsToSend.isEmpty()) {
                List<CompositePacket> compositePackets = mergeIntoCompositePackets(filteredPacketsToSend);

                for (CompositePacket compositePacket : compositePackets)
                    rawSender.trySend(compositePacket, RawSendMethod.SMS);
            }
        }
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

                // ... separate locations into their own composite packet
            else if (packet.getPacketTypeToServer().getSymbol() == 'p')
                locations.add(packet);

                // ... then, merge the rest into one single composite packet,
            else
                remainingPackets.add(packet);
        }


        if (!locations.isEmpty())
            compositePackets.add(new CompositePacket(locations));

        if (!remainingPackets.isEmpty())
            compositePackets.add(new CompositePacket(remainingPackets));

        return compositePackets;
    }
}
