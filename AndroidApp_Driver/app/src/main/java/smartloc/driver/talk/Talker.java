package smartloc.driver.talk;

import java.util.Map;

public class Talker {
    private HttpTalker httpTalker;
    private SmsTalker smsTalker;

    public HttpTalker getHttpTalker() {
        return httpTalker;
    }

    public SmsTalker getSmsTalker() {
        return smsTalker;
    }

    public void handleMessageFromServer(String message) {
        // TODO
    }

    public void sendMessage(MessageTypeToServer messageType, Map<String, String> params) {
        // for now only http supported
        httpTalker.sendHttpMessage(messageType, params);
    }
}
