package smartloc.truckPhone.netGsmComm.model;

import com.google.gson.reflect.TypeToken;

import java.util.HashSet;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.components.model.StorageBase;
import smartloc.truckPhone.components.storageComponents.JsonEntry;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;


//==================================================================================================
@Singleton
public class SendStorage extends StorageBase {

    private static final String PACKETS_TO_SEND = "packetsToSend";

    private enum ESendStorage {
        NEXT_INTERNAL_PACKET_ID
    }

    private JsonEntry<Set<Packet>> packetsToSendData;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public SendStorage(Main main) {
        super(main, "SEND_STORAGE");

        packetsToSendData = new JsonEntry<Set<Packet>>(
                PACKETS_TO_SEND,
                getSharedPreferences(),
                new HashSet<Packet>(),
                new TypeToken<Set<Packet>>() {}.getType());
    }


    // PUBLIC
    //==============================================================================================
    // **********************************************************************************************
    // TODO replace or remove OLD VERSION ***********************************************************
    //----------------------------------------------------------------------------------------------
    private int peekAtNextInternalPacketID() {
        return readInt(ESendStorage.NEXT_INTERNAL_PACKET_ID, 0);
//        return sharedPrefs.getInt(NEXT_INTERNAL_PACKET_ID, 0);
    }

    //----------------------------------------------------------------------------------------------
    public int takeNextInternalPacketID() {
        int ID = peekAtNextInternalPacketID();
        intApply(ESendStorage.NEXT_INTERNAL_PACKET_ID, ID + 1);
//        sharedPrefs.edit().putInt(NEXT_INTERNAL_PACKET_ID, ID + 1).apply();
        return ID;
    }

    //----------------------------------------------------------------------------------------------
    public Set<Packet> getPacketsToSend() {
        return packetsToSendData.get();
    }

    //----------------------------------------------------------------------------------------------
    public void setPacketsToSend(Set<Packet> packets) {
        packetsToSendData.set(packets);
    }

    // **********************************************************************************************

    // addPacket () {
    // }

    // setSendNowMode (mode) {
    // }

    // getSendNowMode () {
    // }

    // …_delete_delivered_packets () {
    //     … already implemented;
    // }
}

