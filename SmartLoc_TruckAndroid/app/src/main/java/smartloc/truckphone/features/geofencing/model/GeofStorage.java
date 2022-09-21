package smartloc.truckphone.features.geofencing.model;

import java.util.ArrayList;

import javax.inject.Inject;

import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.components.model.StorageBase;
import smartloc.truckphone.main.controller.main.Main;

public class GeofStorage extends StorageBase {

    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    @Inject
    public GeofStorage(Main main) {
        super(main, "GEOFENC_STORAGE");
    }


    public void addGeofencing(int geof) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public void updGeofencing(int geof) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public void delGeofencing(int geof) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public ArrayList<GeofencingPoint> getGeofencingAll() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public void setGeofencInside(int geof, boolean inside) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public boolean isGeofencInside(int geof) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public void setGeofencClose(boolean isClose) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public boolean isGeofencClose() {
        // TODO 9: make sure when app is started it always checks if any geofencing point is
        //  actually close now - this sharedPreferences setting may be stale at the time
        //  app starts / driver turns telephone on
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
    }
}
