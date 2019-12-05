package smartloc.truckPhone.netGsmComm.model;

import android.content.SharedPreferences;
import com.google.gson.reflect.TypeToken;
import smartloc.truckPhone.components.storageComponents.JsonEntry;
import smartloc.truckPhone.components.storageComponents.BaseStorage;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;

import java.util.HashSet;
import java.util.Set;


//==================================================================================================
public class StorageSend extends BaseStorage {

    private static final String NEXT_INTERNAL_PACKET_ID = "nextInternalPacketID";
    private static final String PACKETS_TO_SEND = "packetsToSend";

    private JsonEntry<Set<Packet>> packetsToSendData;


    // CONSTRUCTOR
    //==============================================================================================
    public StorageSend(SharedPreferences sharedPrefs) {
        super(sharedPrefs);

        packetsToSendData = new JsonEntry<Set<Packet>>(
                PACKETS_TO_SEND, sharedPrefs, new HashSet<Packet>(), new TypeToken<Set<Packet>>() {}.getType());
    }


    // PUBLIC
    //==============================================================================================
    // **********************************************************************************************
    // TODO replace or remove OLD VERSION ***********************************************************
    //----------------------------------------------------------------------------------------------
    private int peekAtNextInternalPacketID() {
        return sharedPrefs.getInt(NEXT_INTERNAL_PACKET_ID, 0);
    }

    //----------------------------------------------------------------------------------------------
    public int takeNextInternalPacketID() {
        int ID = peekAtNextInternalPacketID();
        sharedPrefs.edit().putInt(NEXT_INTERNAL_PACKET_ID, ID + 1).apply();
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

