package smartloc.truckPhone.features.tracking.model;


import com.google.gson.reflect.TypeToken;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.exceptions.EProdException;
import smartloc.truckPhone.globals.components.model.StorageBase;
import smartloc.truckPhone.globals.components.storageComponents.JsonEntry;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;

import static smartloc.truckPhone.exceptions.MException.get;

//==================================================================================================
@Singleton
public class LocStorage extends StorageBase { //} BaseStorage {

    private static final String TAG = "LocStorage";

    private static final String PACKETS_WAITING_POSITION = "packetsWaitingPosition";

    private enum ELocStorage {
        FAST_LOCATING_FREQUENCY,
        PACKETS_WAITING_FOR_POSITION,
        TIMEOUT_FAST_TRACKING,
        TIMEOUT_WAIT_FOR_FRESH_LOCATION,
        TRACKING_AUTO_ACTIVATOR_DATE,
        TRACKING_ENABLED,
    }

    private volatile JsonEntry<Set<Packet>> packetsWaitingSet;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public LocStorage(Main main) {
        super(main, "STORAGE_TRACKING");

        packetsWaitingSet = new JsonEntry<>(
                PACKETS_WAITING_POSITION,
                getSharedPreferences(),
                new HashSet<Packet>(),
                new TypeToken<Set<Packet>>() {}.getType());
    }


    // PUBLIC
    //==============================================================================================

    // **********************************************************************************************
    // TODO replace or remove with new app flow ************************************************
    //----------------------------------------------------------------------------------------------
    @Nullable
    public Date getTrackingAutoActivatorDate() {
//        long value = sharedPrefs.getLong(TRACKING_AUTO_ACTIVATOR_DATE, Long.MIN_VALUE);
        long value = readLong(ELocStorage.TRACKING_AUTO_ACTIVATOR_DATE);
        return value != Long.MIN_VALUE ? new Date(value) : null;
    }

    //----------------------------------------------------------------------------------------------
    public void setTrackingAutoActivatorDate(@Nullable Date date) {
        long value = date != null ? date.getTime() : Long.MIN_VALUE;
//        sharedPrefs.edit().putLong(TRACKING_AUTO_ACTIVATOR_DATE, value).apply();
        longApply(ELocStorage.TRACKING_AUTO_ACTIVATOR_DATE, value);
    }
    // **********************************************************************************************

    //----------------------------------------------------------------------------------------------
    public void setTrackingEnabled(boolean enable) {
        boolApply(ELocStorage.TRACKING_ENABLED, enable);
    }

    public boolean getTrackingEnabled() {
        return readBool(ELocStorage.TRACKING_ENABLED);
    }


    // NEW IMPLEMENTATION METHODS =>
    //==============================================================================================

    // GEOFENCING
    //----------------------------------------------------------------------------------------------
//    public void addGeofencing (int geof)

//    public void updGeofencing (int geof)

//    public void delGeofencing (int geof)

//    public ArrayList<GeofencingPoint> getGeofencingAll ()

//    public void setGeofencInside (int geof, boolean inside)

//    public boolean isGeofencInside (int geof)

//    public void setGeofencClose (boolean isClose)

    public boolean getGeofencClose() {
        // TODO implement properly
        throw get(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
    }


    // TRACKING
    //----------------------------------------------------------------------------------------------
    public void setTimeEndFastTracking(@NonNull Long endTime) {
        longApply(ELocStorage.TIMEOUT_FAST_TRACKING, endTime);
    }

    public long getTimeEndFastTracking() {
        return readLong(ELocStorage.TIMEOUT_FAST_TRACKING);
    }

    // ---------------------------------------------------------------------------------------------
    public void setLocatingFreqFast(boolean wait) {
        boolApply(ELocStorage.FAST_LOCATING_FREQUENCY, wait);
    }

    public boolean getWaitingForFreshLoc() {
        return readBool(ELocStorage.FAST_LOCATING_FREQUENCY);
    }

    // ---------------------------------------------------------------------------------------------
    public void setTimeoutWaitFreshLoc(long time) {
        longApply(ELocStorage.TIMEOUT_WAIT_FOR_FRESH_LOCATION, time);
    }

    public long getTimeoutWaitFreshLoc() {
        return readLong(ELocStorage.TIMEOUT_WAIT_FOR_FRESH_LOCATION);
    }


    // PACKETS WAITING ROOM
    // =============================================================================================
    public synchronized void addPacketToWaitingRoom(Packet packet) {
        Set<Packet> packetSet = getPacketsWaitingForPosition();
        if (packetSet.contains(packet)) return;
        packetSet.add(packet);
        setPacketsWaitingForPosition(packetSet);
    }
    // ---------------------------------------------------------------------------------------------
    public synchronized Set<Packet> getPacketsWaitingForPosition() {
        return packetsWaitingSet.get();
    }
    // ---------------------------------------------------------------------------------------------
    public void clearPacketsWaitingForPosition() {
        setPacketsWaitingForPosition(new HashSet<>());
    }
    // ---------------------------------------------------------------------------------------------
    private void setPacketsWaitingForPosition(Set<Packet> packets) {
        packetsWaitingSet.set(packets);
    }
}
