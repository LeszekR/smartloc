package smartloc.driver.communication;

import android.util.Log;

import java.util.ArrayList;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.PersistentData;

class SenderScheduler {
    void update() {
        //TODO: try send from time to time
    }

    void schedule(CompositePacket compositePacket, boolean tryToSendImmediately) {
        // we need to split them anyway, because we may want to send all other scheduled
        // packets in one composite packet
        for(Packet packet : compositePacket.getPackets()) {
            schedule(packet, false);
        }

        if( tryToSendImmediately )
            trySendAllScheduledPackets();
    }

    void schedule(Packet packet, boolean tryToSendImmediately) {
        PersistentData data = Main.getInstance().getPersistentData();
        Set<Packet> packetsToSend = data.getPacketsToSend();

        packetsToSend.add(packet);
        data.setPacketsToSend(packetsToSend);

        if( tryToSendImmediately )
            trySendAllScheduledPackets();
    }

    private void trySendAllScheduledPackets() {
        PersistentData data = Main.getInstance().getPersistentData();
        Set<Packet> packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();

        if( !packetsToSend.isEmpty() ) {
            CompositePacket compositePacket = new CompositePacket(new ArrayList<>(packetsToSend));
            Main.getInstance().getSender().getRawSender().trySend(compositePacket);

            packetsToSend.clear();
            data.setPacketsToSend(packetsToSend);
        }
    }
}
