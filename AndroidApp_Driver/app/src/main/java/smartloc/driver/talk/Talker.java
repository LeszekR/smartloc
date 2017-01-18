package smartloc.driver.talk;

import android.util.Log;

public class Talker {
    //Data
    private HttpTalker httpTalker = new HttpTalker();
    private SmsTalker smsTalker = new SmsTalker();
    private PushTalker pushTalker = new PushTalker();

    //Constants
    private static final String LOG_TAG = "Talker";

    //Getters
    public HttpTalker getHttpTalker() {
        return httpTalker;
    }
    public SmsTalker getSmsTalker() {
        return smsTalker;
    }
    public PushTalker getPushTalker() {
        return pushTalker;
    }

    public void handleMessageFromServer(String message) {
        Log.v(LOG_TAG, "Received message: " + message);

        // TODO
    }

    public void sendMessage(String message) {
        Log.v(LOG_TAG, "Sending message: " + message);

        // for now only http supported
        httpTalker.sendHttpMessage(message);
    }
}
