package smartloc.driver.communication.packetFromServerHandlers;

import java.util.List;
import java.util.Set;

import smartloc.driver.main.Main;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.textMessages.TextMessage;


//==================================================================================================
public class PacketFromServerHandler_Activation extends PacketFromServerHandler {


    // PACKET FROM SERVER HANDLER
    //==============================================================================================
    @Override
    public void received(List<String> vars) {
        received(vars.get(0), vars.get(1));
    }


    // PRIVATE
    //==============================================================================================
    private void received(String password, String lastMessageID) {

        PersistentData persistentData = Main.getInstance().getPersistentData();

        persistentData.setPassword(password);
        persistentData.setEverHadPassword(true);

        int lastMessageIDInt = Integer.valueOf(lastMessageID);
        // also look at all text messages, e.g. if we queued a new text message before this packet arrived
        Set<TextMessage> textMessages = persistentData.getTextMessages();
        for (TextMessage textMessage : textMessages) {
            if (!textMessage.isFromServer())
                lastMessageIDInt = Math.max(lastMessageIDInt, textMessage.getTextMessageIDAssignedByMe());
        }

        persistentData.setNextTextMessageID(lastMessageIDInt + 1);
    }
}
