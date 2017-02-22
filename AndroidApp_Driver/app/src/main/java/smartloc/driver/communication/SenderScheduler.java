package smartloc.driver.communication;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.Util;
import smartloc.driver.communication.raw.RawSendMethod;
import smartloc.driver.communication.raw.RawSender;
import smartloc.driver.communication.raw.network.RawSender_Http;

class SenderScheduler {
    //Data
    private int msUntilTrySend;

    //Constants
    private static final int MS_BETWEEN_TRY_SEND = 1000 * 5;
    private static final int MS_UNTIL_TRY_TO_SEND_VIA_SMS = 1000 * 60;

    void update() {
        msUntilTrySend -= Main.UPDATE_DELTA_MS;

        if( msUntilTrySend <= 0 )
            trySendScheduledPackets();
    }

    void schedule(CompositePacket compositePacket, boolean tryToSendImmediately) {
        // we need to split them anyway, because we may want to send all other scheduled
        // packets in one composite packet
        for(Packet packet : compositePacket.getPackets()) {
            schedule(packet, false);
        }

        if( tryToSendImmediately )
            trySendScheduledPackets();
    }

    void schedule(Packet packet, boolean tryToSendImmediately) {
        PersistentData data = Main.getInstance().getPersistentData();
        Set<Packet> packetsToSend = data.getPacketsToSend();

        packet.setTimestampWhenFirstScheduledToSend(System.currentTimeMillis());
        packetsToSend.add(packet);
        data.setPacketsToSend(packetsToSend);

        if( tryToSendImmediately )
            trySendScheduledPackets();
    }

    private void trySendScheduledPackets() {
        msUntilTrySend = MS_BETWEEN_TRY_SEND;

        trySendScheduledPackets_network();
        trySendScheduledPackets_sms();
    }

    private void trySendScheduledPackets_network() {
        if( !Util.isNetworkConnected() )
            return;

        Set<Packet> packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();

        // if there are any packets...
        if (!packetsToSend.isEmpty()) {
            RawSender rawSender = Main.getInstance().getSender().getRawSender();
            RawSender_Http httpRawSender = rawSender.getHttpRawSender();

            // leave only those which are not being sent by the http sender right now
            List<Packet> filteredPacketsToSend = new ArrayList<>();
            for(Packet packet : packetsToSend) {
                if( !httpRawSender.isBeingSent(packet) )
                    filteredPacketsToSend.add(packet);
            }

            // try send if there are any
            if( !filteredPacketsToSend.isEmpty() ) {
                CompositePacket compositePacket = new CompositePacket(filteredPacketsToSend);
                rawSender.trySend(compositePacket, RawSendMethod.NETWORK);
            }
        }
    }

    private void trySendScheduledPackets_sms() {
        RawSender rawSender = Main.getInstance().getSender().getRawSender();

        if( !rawSender.getSmsRawSender().canSendSmsNow() )
            return;

        Set<Packet> packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();

        // if there are any packets...
        if( !packetsToSend.isEmpty() ) {
            // let's see if is at least 1 packet which can be sent via sms
            // and which was first tried to send a long time ago
            boolean anyLongTimeAgo = false;
            for(Packet packet : packetsToSend) {
                if( packet.getPacketTypeToServer().getCanBeSentViaSms()
                        && System.currentTimeMillis() - packet.getTimestampWhenFirstScheduledToSend() >= MS_UNTIL_TRY_TO_SEND_VIA_SMS )
                {
                    anyLongTimeAgo = true;
                    break;
                }
            }

            // no need to send sms
            if( !anyLongTimeAgo )
                return;

            List<Packet> filteredPacketsToSend = new ArrayList<>();
            for(Packet packet : packetsToSend) {
                if( packet.getPacketTypeToServer().getCanBeSentViaSms() )
                    filteredPacketsToSend.add(packet);
            }

            // try send if there are any
            if( !filteredPacketsToSend.isEmpty() ) {
                CompositePacket compositePacket = new CompositePacket(filteredPacketsToSend);
                rawSender.trySend(compositePacket, RawSendMethod.SMS);
            }
        }
    }
}
