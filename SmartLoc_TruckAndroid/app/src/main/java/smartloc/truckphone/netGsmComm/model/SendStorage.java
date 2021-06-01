package smartloc.truckphone.netGsmComm.model;

import com.google.gson.reflect.TypeToken;

import java.util.HashSet;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckphone.globals.components.model.JsonEntry;
import smartloc.truckphone.globals.components.model.StorageBase;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.ESendNowMode;
import smartloc.truckphone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;

import static smartloc.truckphone.netGsmComm.model.SendStorage.ESendStorage.SEND_NOW_MODE;


@Singleton
public class SendStorage extends StorageBase {

    private static final String PACKETS_TO_SEND = "packetsToSend";

    public enum ESendStorage {
        NEXT_INTERNAL_PACKET_ID,
        SEND_NOW_MODE
    }

    private final JsonEntry<Set<PacketToServer>> packetsToSendData;;


    @Inject
    public SendStorage(Main main) {
        super(main, "SEND_STORAGE");

        packetsToSendData = new JsonEntry<Set<PacketToServer>>(
                PACKETS_TO_SEND,
                getSharedPreferences(),
                new HashSet<PacketToServer>(),
                new TypeToken<Set<PacketToServer>>() {}.getType());
    }

     public void setSendNowMode (ESendNowMode sendNowMode) {
        commitString(SEND_NOW_MODE, sendNowMode.name());
     }

    /**
     * @return currently set mode of {@link smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender}.
     */
     public ESendNowMode getSendNowMode () {
        String savedVal = readString(SEND_NOW_MODE, ESendNowMode.URGENT_ONLY.name());
        return ESendNowMode.valueOf(ESendNowMode.class, savedVal);
     }

    // addPacket () {
    //     … already implemented in multiple places - with getPacketsToSend() - .. do sth with the list .. - setPacketsToSend();
    // }

    // …_delete_delivered_packets () {
    //     … already implemented;
    // }


    // TODO 9: old version ..... leave as is, or replace, or remove
    private int peekAtNextInternalPacketID() {
        return readInt(ESendStorage.NEXT_INTERNAL_PACKET_ID, 0);
    }

    public int takeNextInternalPacketID() {
        int ID = peekAtNextInternalPacketID();
        commitInt(ESendStorage.NEXT_INTERNAL_PACKET_ID, ID + 1);
        return ID;
    }

    public Set<PacketToServer> getPacketsToSend() {
        return packetsToSendData.get();
    }

    public void setPacketsToSend(Set<PacketToServer> packets) {
        packetsToSendData.set(packets);
    }

    public PacketToServer getPasswordRequestPacket() {
        Set<PacketToServer> packetsToSend = getPacketsToSend();
        for (PacketToServer packet : packetsToSend)
            if (packet.getEPacketToServer() == EPacketToServer.ACTIVATE)
                return packet;
        return null;
    }
    // old version ...................................
}

