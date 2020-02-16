package smartloc.truckPhone.features.tracking.controller;

import android.location.Location;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.features.tracking.controller.loc_provider.LocProvider;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Scheduler;
import smartloc.truckPhone.utils.debugTools.MyLog;


/**
 * Keeps the last locations received by its objects locProviderGps and locProviderNet of class <code>LocProviderBase</code>}.
 * <p>
 * Returns the best location it has access to at given moment by trying to get it:<br>
 * 1. from locProviderGps,<br>
 * 2. if not possible then from locProviderNet<br>
 * 3. (not implemented since seems conterproductive to the app's goal: there is possibility to do this:
 * if reading current location is not permitted at the moment then it might return the last
 * known location from those sources.)<br>
 * <p>
 * <p>
 * =================================================================================================
 * MECHANIZM REJESTROWANIA POZYCJI:<br>
 * 1. metoda Main.init()-> LocTracker.startTracking() uruchamia
 * serwis Android, który cyklicznie wywołuje callback LocationTrackerProvider.onLocationChanged()
 * <br><br>
 * 2. ten callback wykonuje czynności gdy upłynie wymagany okres od ostatniego odczytu pozycji
 * oraz zmiana pozycji przekroczy próg zadeklarowany w Cofig.java:<br>
 * - zapamiętuje najnowszą odczytana pozycję<br>
 * - wywołuje LocationReadSave_receiver.saveCurrentLocation() - zapisuje odczytaną
 * pozycję w schedulerze aby została później wysłana<br>
 * <br><br>
 * 3. pozycja zapamiętana w ten sposób:<br>
 * - w LocationTrackerProvider'ze - jest odczytywana przez inne metody, które
 * potrzebują dostać aktualną pozycję - np metoda wysyłająca wiadomość, pobiera tu pozycję<br>
 * - w scheduler'ze - jest umieszczana w array z pozycjami i innymi wiadomościami
 * do wysłania (Packet'ami) a następnie wysyłana do serwera przez sender.update()
 * <br><br>
 */
//==================================================================================================
public class LocTracker {

    private final String LOG_TAG = "LocTracker";

    private boolean isRunning = false;

    private Main main;
    private AppState appState;
    private LocTaskRunner locTaskRunner;
    private LocProvider locProvider;
    private Scheduler scheduler;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public LocTracker(@NonNull Main main,
                      @NonNull AppState appState,
                      @NonNull LocTaskRunner locTaskRunner,
                      @NonNull LocProvider locProvider,
                      @NonNull Scheduler scheduler) {

        this.main = main;
        this.appState = appState;
        this.locTaskRunner = locTaskRunner;
        this.locProvider = locProvider;
        this.scheduler = scheduler;
    }


    // PUBLIC (LOCATION TRACKER implementation)
    //==============================================================================================
//    public void start() {
//        if (!isRunning) {
//            //    Config.LOCATION_READSAVE_INTERVAL_MS
////            locProvider.startLocating();
//            isRunning = true;
//        }
//    }

//    public void startStop (boolean canTrack) {
//        if (canTrack) {
//            setSavePositionInterval();
//            int interval = locTaskRunner.ad
//        }
//    }


    //----------------------------------------------------------------------------------------------
    private void setSavePositionInterval () {

        int interval = appState.isFastTracking() ?
                Config.TRACKING_FAST_INTERVAL :
                Config.TRACKING_SLOW_INTERVAL;

        int newInterval = locTaskRunner.setTaskInterval(LocTaskRunner.ETasks.SAVE_POSITION, interval);

        if (locProvider.getLastInterval() != newInterval)
            locProvider.changeLocatingInterval(newInterval);
    }

    //----------------------------------------------------------------------------------------------
    private void savePosition (Location location) {
        if (location != null) {
            Position position = new Position(location, true);
            scheduler.savePosition(position);

            MyLog.d(LOG_TAG, "NEW LOCATION: time: " + position.getTime() + ", lat: " + position.getLatitude() + ", lng: " + position.getLongitude());
        }
    }

    //----------------------------------------------------------------------------------------------
    private void startLocProvider(int interval) {
        locProvider.startLocating(interval);
    }

    //----------------------------------------------------------------------------------------------
    private void stopLocProvider() {
        locProvider.stopLocating();
    }

    //----------------------------------------------------------------------------------------------
    @Nullable
    public Location getLastLocation() {
        return locProvider.getLastGoodLocation();
    }


    // GETTERS
    //==============================================================================================
    public boolean isRunning() {
        return isRunning;
    }
}
