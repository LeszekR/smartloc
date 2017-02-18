package smartloc.driver.communication;

import java.util.ArrayList;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.PersistentData;
import smartloc.driver.communication.raw.RawSendMethod;

class SenderScheduler {
    //Data
    private int msUntilTrySend;

    //Constants
    private static final int MS_BETWEEN_TRY_SEND = 1000 * 5;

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
        if( !Main.getInstance().getSender().isNetworkConnected() )
            return;

        PersistentData data = Main.getInstance().getPersistentData();
        Set<Packet> packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();

        if (!packetsToSend.isEmpty()) {
            CompositePacket compositePacket = new CompositePacket(new ArrayList<>(packetsToSend));
            Main.getInstance().getSender().getRawSender().trySend(compositePacket, RawSendMethod.NETWORK);

            packetsToSend.clear();
            data.setPacketsToSend(packetsToSend);
        }
    }

    private void trySendScheduledPackets_sms() {
        if( !Main.getInstance().getSender().canSendSmsNow() )
            return;

        PersistentData data = Main.getInstance().getPersistentData();
        Set<Packet> packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();

        //TODO: send only if packet type allows it, and at least 1 such packet was scheduled >15 mins ago
    }
}
