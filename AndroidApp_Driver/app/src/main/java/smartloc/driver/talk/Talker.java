package smartloc.driver.talk;

import android.util.Log;

import java.util.Map;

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

    public void sendMessage(MessageTypeToServer messageType, Map<String, String> params) {
        Log.v(LogTag, "Sending message: " + messageType);

        // for now only http supported
        httpTalker.sendHttpMessage(messageType, params);
    }
}
