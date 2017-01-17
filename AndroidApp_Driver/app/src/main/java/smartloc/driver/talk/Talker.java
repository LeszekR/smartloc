package smartloc.driver.talk;

import android.util.Log;

public class Talker {
    //Data
    private HttpTalker httpTalker = new HttpTalker();
    private SmsTalker smsTalker = new SmsTalker();
    private PushTalker pushTalker = new PushTalker();

    //Constants
    private static final String LogTag = "Talker";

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
        Log.v(LogTag, "Received message: " + message);

        // TODO
    }

    public void sendMessage(String message) {
        Log.v(LogTag, "Sending message: " + message);

        // for now only http supported
        httpTalker.sendHttpMessage(message);
    }
}
