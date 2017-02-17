package smartloc.driver.communication;

import smartloc.driver.Main;

class SenderScheduler {
    void sendNowOrLater(CompositePacket compositePacket) {
        //TODO
        Main.getInstance().getSender().getRawSender().trySendCompositePacket(compositePacket);
    }
}
