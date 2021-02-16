package smartloc.features.geofencing.model;

import android.content.SharedPreferences;

import java.util.ArrayList;

import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.components.storageComponents.BaseStorage;

public class GeofStorage extends BaseStorage {

    private final String TAG = getClass().getSimpleName();

    public GeofStorage(SharedPreferences sharedPrefs) {
        super(sharedPrefs);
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

    public boolean getGeofencClose() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
    }
}
