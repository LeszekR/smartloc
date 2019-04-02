package smartloc.truckPhone.tracking;

import android.content.Context;
import android.location.Location;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;


/**
 * Keeps the last locations received by its objects gps and network of class {@link LocationProvider}.
 * <p>
 * Returns the best location it has access to at given moment by trying to get it:<br>
 * 1. from gps,<br>
 * 2. if not possible then from network<br>
 * 3. (not implemented since seems conterproductive to the app's goal: there is possibility to do this:
 * if reading current location is not permitted at the moment then it might return the last
 * known location from those sources.)<br>
 * <p>
 * <p>
 * =================================================================================================
 * MECHANIZM REJESTROWANIA POZYCJI:<br>
 * 1. metoda Main.init()-> LocationTracker.start() uruchamia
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
public class LocationTracker {

    private boolean isRunning;

    private LocationProvider gps;
    private LocationProvider network;


    // CONSTRUCTOR
    //==============================================================================================
    public LocationTracker(@NonNull Context context) {
        gps = new LocationProvider(context, LocationProvider.ProviderType.GPS_LOCATOR);
        network = new LocationProvider(context, LocationProvider.ProviderType.NETWORK_LOCATOR);
        isRunning = false;
    }


    // PUBLIC (LOCATION TRACKER implementation)
    //==============================================================================================
    public void start() {
        if (!isRunning) {
            gps.start();
            network.start();
            isRunning = true;
        }
    }

    //----------------------------------------------------------------------------------------------
    public void stop() {
        if (isRunning) {
            gps.stop();
            network.stop();
            isRunning = false;
        }
    }

    //----------------------------------------------------------------------------------------------
    @Nullable
    public Location getLocation() {
        Location location = gps.getLocation();
        if (location != null)
            return location;
        return network.getLocation();
    }

//    //----------------------------------------------------------------------------------------------
//    @Nullable
//    public Location getPossiblyStaleLocation() {
//        Location location = gps.getPossiblyStaleLocation();
//        if (location != null)
//            return location;
//        return network.getPossiblyStaleLocation();
//    }
//
//    //----------------------------------------------------------------------------------------------
//    public boolean hasLocation() {
//        return gps.hasLocation() || network.hasLocation();
//    }
//
//    //----------------------------------------------------------------------------------------------
//    public boolean hasPossiblyStaleLocation() {
//        return gps.hasPossiblyStaleLocation() || network.hasPossiblyStaleLocation();
//    }


    // GETTERS
    //==============================================================================================
    public boolean isRunning() {
        return isRunning;
    }

    //----------------------------------------------------------------------------------------------
    public boolean isGpsOn() {
        return gps.isGpsOn();
    }
}
