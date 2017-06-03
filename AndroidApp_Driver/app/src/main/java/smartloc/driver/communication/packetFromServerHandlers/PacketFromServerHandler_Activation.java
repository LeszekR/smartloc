package smartloc.driver.communication.packetFromServerHandlers;

import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.textMessages.TextMessage;

public class PacketFromServerHandler_Activation extends PacketFromServerHandler {
    @Override
    public void received(List<String> vars) {
        received(vars.get(0), vars.get(1));
    }

    private void received(String password, String lastMessageID) {
        PersistentData persistentData = Main.getInstance().getPersistentData();

        // already active, we can't set lastMessageID because it can be outdated
        if( persistentData.getPassword() != null )
            return;

        persistentData.setPassword(password);
        persistentData.setEverHadPassword(true);

        int lastMessageIDInt = Integer.valueOf(lastMessageID);
        // also look at all text messages, e.g. if we queued a new text message before this packet arrived
        Set<TextMessage> textMessages = persistentData.getTextMessages();
        for( TextMessage textMessage : textMessages ) {
            if( !textMessage.isFromServer() )
                lastMessageIDInt = Math.max(lastMessageIDInt, textMessage.getTextMessageIDAssignedByMe());
        }

        persistentData.setNextTextMessageID(lastMessageIDInt + 1);
    }
}
