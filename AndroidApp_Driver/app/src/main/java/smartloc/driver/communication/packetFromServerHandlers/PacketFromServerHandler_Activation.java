package smartloc.driver.communication.packetFromServerHandlers;

import java.util.List;

import smartloc.driver.Main;
import smartloc.driver.persistentData.PersistentData;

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
        persistentData.setNextTextMessageID(Integer.valueOf(lastMessageID) + 1);
    }
}
