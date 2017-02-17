package smartloc.driver.communication;

import smartloc.driver.Main;

class SenderScheduler {
    void sendNowOrLater(String compositePacket) {
        //TODO
        Main.getInstance().getSender().getRawSender().trySendData(compositePacket);
    }
}
