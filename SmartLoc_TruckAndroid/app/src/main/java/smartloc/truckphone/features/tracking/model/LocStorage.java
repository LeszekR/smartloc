package smartloc.truckphone.features.tracking.model;


import com.google.gson.reflect.TypeToken;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckphone.globals.components.model.JsonEntry;
import smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;

@Singleton
public class LocStorage extends TaskRunnerStorage {

    private static final String TAG = "LocStorage";

    private static final String PACKETS_WAITING_POSITION = "packetsWaitingPosition";

    private enum ELocStorage {
        FAST_LOCATING_FREQUENCY,
        PACKETS_WAITING_FOR_POSITION,
        TIMEOUT_FAST_TRACKING,
        TIMEOUT_WAIT_FOR_FRESH_LOCATION,
        TRACKING_AUTO_ACTIVATE_TIME,
        TRACKING_AUTO_DEACTIVATOR_DATE,
        TRACKING_ENABLED,
    }

    private final JsonEntry<Set<PacketToServer>> packetsWaitingSet;


    @Inject
    public LocStorage(Main main) {
        super(main, "STORAGE_TRACKING");

        packetsWaitingSet = new JsonEntry<>(
                PACKETS_WAITING_POSITION,
                getSharedPreferences(),
                new HashSet<PacketToServer>(),
                new TypeToken<Set<PacketToServer>>() {}.getType());
    }


    /** PUBLIC */
    //==============================================================================================
    public void setTrackingEnabled(boolean enable) {
        commitBool(ELocStorage.TRACKING_ENABLED, enable);
    }

    public boolean getTrackingEnabled() {
        return readBool(ELocStorage.TRACKING_ENABLED, false);
    }

    public void setTimeEndFastTracking(@NonNull Long endTimestamp) {
        commitLong(ELocStorage.TIMEOUT_FAST_TRACKING, endTimestamp);
    }

    public long getTimeEndFastTracking() {
        return readLong(ELocStorage.TIMEOUT_FAST_TRACKING, 0);
    }

    public void setLocatingFreqFast(boolean wait) {
        commitBool(ELocStorage.FAST_LOCATING_FREQUENCY, wait);
    }

    public boolean isWaitingForFreshLoc() {
        return readBool(ELocStorage.FAST_LOCATING_FREQUENCY, false);
    }

//    public void setTimeoutWaitFreshLoc(long time) {
//        commitLong(ELocStorage.TIMEOUT_WAIT_FOR_FRESH_LOCATION, time);
//    }
//
//    public long getTimeoutWaitFreshLoc() {
//        return readLong(ELocStorage.TIMEOUT_WAIT_FOR_FRESH_LOCATION, 0);
//    }


    /** PACKETS WAITING ROOM */
    // ==============================================================================================
    public synchronized void addPacketToWaitingRoom(PacketToServer packet) {
        Set<PacketToServer> packetSet = getPacketsWaitingForPosition();
        if (packetSet.contains(packet)) return;
        packetSet.add(packet);
        packetsWaitingSet.set(packetSet);
    }

    public synchronized Set<PacketToServer> getPacketsWaitingForPosition() {
        return packetsWaitingSet.get();
    }

    public void clearPacketsWaitingForPosition() {
        packetsWaitingSet.set(new HashSet<>());
    }


    /** OLD IMPLEMENTATION - REMOVE? REPLACE? LEAVE? */
    // TODO 9: replace after refactoring with new app flow ********************************************
    @Nullable
    public Date getTrackingAutoActivateDate() {
        long value = readLong(ELocStorage.TRACKING_AUTO_ACTIVATE_TIME, 0);
        return value != Long.MIN_VALUE ? new Date(value) : null;
    }

    public void setTrackingAutoActivateDate(@Nullable Date date) {
        long value = date != null ? date.getTime() : Long.MIN_VALUE;
        commitLong(ELocStorage.TRACKING_AUTO_ACTIVATE_TIME, value);
    }

    public void setTrackingAutoDeactivatorDate(@Nullable Date date) {
        long value = date != null ? date.getTime() : Long.MIN_VALUE;
        commitLong(ELocStorage.TRACKING_AUTO_ACTIVATE_TIME, value);
    }
    // **********************************************************************************************
}
