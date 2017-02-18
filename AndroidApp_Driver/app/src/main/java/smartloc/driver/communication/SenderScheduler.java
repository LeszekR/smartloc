package smartloc.driver.communication;

import java.util.ArrayList;
import java.util.Set;

import smartloc.driver.Main;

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
        Set<Packet> packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();
        packetsToSend.add(packet);

        if( tryToSendImmediately )
            trySendAllScheduledPackets();
    }

    private void trySendAllScheduledPackets() {
        Set<Packet> packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();

        if( !packetsToSend.isEmpty() ) {
            CompositePacket compositePacket = new CompositePacket(new ArrayList<>(packetsToSend));
            Main.getInstance().getSender().getRawSender().trySend(compositePacket);
        }
    }
}
