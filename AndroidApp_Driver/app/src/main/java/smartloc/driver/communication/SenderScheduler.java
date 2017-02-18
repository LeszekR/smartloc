package smartloc.driver.communication;

import java.util.List;

import smartloc.driver.Main;

class SenderScheduler {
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
        //TODO: add to scheduled
        Main.getInstance().getSender().getRawSender().trySend(new CompositePacket(packet)); //TODO: remove

        if( tryToSendImmediately )
            trySendAllScheduledPackets();
    }

    private void trySendAllScheduledPackets() {
        //TODO: send all scheduled
    }
}
