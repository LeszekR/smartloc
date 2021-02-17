package smartloc.netGsmComm.model;

import com.google.gson.reflect.TypeToken;

import java.util.HashSet;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.globals.components.model.StorageBase;
import smartloc.globals.components.model.JsonEntry;
import smartloc.main.controller.main.Main;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.ESendNowMode;
import smartloc.netGsmComm.model.packet.EPacketToServer;
import smartloc.netGsmComm.model.packet.Packet;

import static smartloc.netGsmComm.model.SendStorage.ESendStorage.SEND_NOW_MODE;


@Singleton
public class SendStorage extends StorageBase {

    private static final String PACKETS_TO_SEND = "packetsToSend";

    public enum ESendStorage {
        NEXT_INTERNAL_PACKET_ID,
        SEND_NOW_MODE
    }

    private final JsonEntry<Set<Packet>> packetsToSendData;;


    @Inject
    public SendStorage(Main main) {
        super(main, "SEND_STORAGE");

        packetsToSendData = new JsonEntry<Set<Packet>>(
                PACKETS_TO_SEND,
                getSharedPreferences(),
                new HashSet<Packet>(),
                new TypeToken<Set<Packet>>() {}.getType());
    }

     public void setSendNowMode (ESendNowMode sendNowMode) {
        commitString(SEND_NOW_MODE, sendNowMode.name());
     }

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


    // TODO old version ..... leave as is, or replace, or remove
    private int peekAtNextInternalPacketID() {
        return readInt(ESendStorage.NEXT_INTERNAL_PACKET_ID, 0);
    }

    public int takeNextInternalPacketID() {
        int ID = peekAtNextInternalPacketID();
        commitInt(ESendStorage.NEXT_INTERNAL_PACKET_ID, ID + 1);
        return ID;
    }

    public Set<Packet> getPacketsToSend() {
        return packetsToSendData.get();
    }

    public void setPacketsToSend(Set<Packet> packets) {
        packetsToSendData.set(packets);
    }

    public Packet getPasswordRequestPacket() {
        Set<Packet> packetsToSend = getPacketsToSend();
        for (Packet packet : packetsToSend)
            if (packet.getEPacketToServer() == EPacketToServer.ACTIVATE)
                return packet;
        return null;
    }
    // old version ...................................
}

