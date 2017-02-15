package smartloc.driver.talk;

import android.util.Log;

import smartloc.driver.Main;

public class Talker {
    //Data
    private HttpTalker httpTalker = new HttpTalker();
    private SmsTalker smsTalker = new SmsTalker();

    //Constants
    private static final String LOG_TAG = "Talker";

    //Getters
    HttpTalker getHttpTalker() {
        return httpTalker;
    }
    SmsTalker getSmsTalker() {
        return smsTalker;
    }

    void handleMessageFromServer(String message) {
        Log.v(LOG_TAG, "Received message: " + message);

        Main.getInstance().getProtocols().receivedMessage(message);
    }

    public void trySendMessage(String message) {
        Log.v(LOG_TAG, "Sending message: " + message);

        httpTalker.sendHttpMessage(message);
    }
}
