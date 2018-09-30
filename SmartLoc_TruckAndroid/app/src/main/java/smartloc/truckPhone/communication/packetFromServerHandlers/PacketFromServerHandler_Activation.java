package smartloc.truckPhone.communication.packetFromServerHandlers;

import android.support.annotation.NonNull;

import java.util.List;
import java.util.Set;

import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.persistentData.PersistentData;
import smartloc.truckPhone.textMessages.TextMessage;


//==================================================================================================
public class PacketFromServerHandler_Activation extends PacketFromServerHandler {


    // PACKET FROM SERVER HANDLER
    //==============================================================================================
    @Override
    public void received(@NonNull List<String> vars) {
        received(vars.get(0), vars.get(1));
    }


    // PRIVATE
    //==============================================================================================
    private void received(String password, @NonNull String lastMessageID) {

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
