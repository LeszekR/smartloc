package smartloc.truckPhone.globals.components.model;

import android.content.SharedPreferences;

import java.util.Set;

import androidx.annotation.NonNull;
import lombok.Getter;
import smartloc.truckPhone.main.controller.main.Main;

import static android.content.Context.MODE_PRIVATE;


/**
 * Provider of write and read acces to the app's private {@link SharedPreferences}.
 */
public class StorageBase {

    private final int defaultIntOnEmpty = -1;
    private final long defaultLongOnEmpty = -1;
    private final float defaultFloatOnEmpty = (float) -1.0;
    private final boolean defaultBoolOnEmpty = false;
    private final String defaultStringOnEmpty = null;
    private final Set<String> defaultStringSetOnEmpty = null;

    @Getter // TODO remove getter whon JsonEntry does not need it anymore
    private SharedPreferences sharedPreferences;


    // DAGGER
    // =============================================================================================
    public StorageBase(Main main, String sharedPrefsId) {
//        Context main = Main.getInstance();
//        String prefsId = main.getString(R.string.SHARED_PREFS_PULSE_MONITOR);
//        sharedPreferences = main.getSharedPreferences(prefsId, MODE_PRIVATE);
        sharedPreferences = main.getSharedPreferences(sharedPrefsId, MODE_PRIVATE);
    }

    // String
    // ---------------------------------------------------------------------------------------------

    /**
     * Writes <code>String </code>to app's private <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's private <code>SharedPreferences</code>).
     */
    public void stringCommit(Enum key, String data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key.name(), data);
        editor.commit();
    }

    /**
     * Writes to app's public <code>SharedPreferences</code> asynchronously.
     * <p>Do not use for passing data or settings between Android objects like <code>Service</code>
     * or <code>Activity</code> which are to be used by following instructions passed with Android background
     * process (like <code>Intent</code>, <code>startService</code>, <code>unbindServie</code>, etc),
     * since they are asynchronous and it will end up in
     * race conditions.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data Value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void stringApply(Enum key, String data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key.name(), data);
        editor.apply();
    }

    public String readString(Enum key) {
        return sharedPreferences.getString(key.name(), defaultStringOnEmpty);
    }


    // boolean
    // ---------------------------------------------------------------------------------------------

    /**
     * Writes <code>String </code>to app's public <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void boolCommit(Enum key, boolean data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(key.name(), data);
        editor.commit();
    }

    /**
     * Writes to app's public <code>SharedPreferences</code> asynchronously.
     * <p>Do not use for passing data or settings between Android objects like <code>Service</code>
     * or <code>Activity</code> which are to be used by following instructions passed with Android background
     * process (like <code>Intent</code>, <code>startService</code>, <code>unbindServie</code>, etc),
     * since they are asynchronous and it will end up in
     * race conditions.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data Value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void boolApply(Enum key, boolean data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(key.name(), data);
        editor.apply();
    }

    public boolean readBool(Enum key) {
        return sharedPreferences.getBoolean(key.name(), defaultBoolOnEmpty);
    }

    public boolean readBool(Enum key, boolean defaultValue) {
        return sharedPreferences.getBoolean(key.name(), defaultValue);
    }


    // int
    // ---------------------------------------------------------------------------------------------

    /**
     * Writes <code>String </code>to app's public <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data alue to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void intCommit(@NonNull Enum key, int data) {
        intCommit(key.name(), data);
    }
    public void intCommit(@NonNull String key, int data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(key, data);
        editor.commit();
    }

    /**
     * Writes to app's public <code>SharedPreferences</code> asynchronously.
     * <p>Do not use for passing data or settings between Android objects like <code>Service</code>
     * or <code>Activity</code> which are to be used by following instructions passed with Android background
     * process (like <code>Intent</code>, <code>startService</code>, <code>unbindServie</code>, etc),
     * since they are asynchronous and it will end up in
     * race conditions.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void intApply(@NonNull Enum key, int data) {
        intApply(key.name(), data);
    }
    public void intApply(@NonNull  String key, int data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(key, data);
        editor.apply();
    }

    public int readInt(@NonNull Enum key) {
        return readInt(key.name());
    }
    public int readInt(@NonNull Enum key, int devaultValue) {
        return readInt(key.name(), devaultValue);
    }
    public int readInt(@NonNull String key) {
        return sharedPreferences.getInt(key, defaultIntOnEmpty);
    }
    public int readInt(@NonNull String key, int devaultValue) {
        return sharedPreferences.getInt(key, devaultValue);
    }


    // long
    // ---------------------------------------------------------------------------------------------

    /**
     * Writes <code>String </code>to app's public <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void longCommit(@NonNull Enum key, long data) {longCommit(key.name(), data);}
    public void longCommit(@NonNull String key, long data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putLong(key, data);
        editor.commit();
    }

    /**
     * Writes to app's public <code>SharedPreferences</code> asynchronously.
     * <p>Do not use for passing data or settings between Android objects like <code>Service</code>
     * or <code>Activity</code> which are to be used by following instructions passed with Android background
     * process (like <code>Intent</code>, <code>startService</code>, <code>unbindServie</code>, etc),
     * since they are asynchronous and it will end up in
     * race conditions.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data Value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void longApply(@NonNull Enum key, long data) {
        longApply(key.name(), data);
    }
    public void longApply(@NonNull String key, long data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putLong(key, data);
        editor.apply();
    }

    public long readLong(Enum key) {
        return readLong(key.name());
    }
    public long readLong(String key) {return sharedPreferences.getLong(key, defaultLongOnEmpty);}


    // float
    // ---------------------------------------------------------------------------------------------

    /**
     * Writes <code>String </code>to app's public <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void floatCommit(Enum key, float data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putFloat(key.name(), data);
        editor.commit();
    }

    /**
     * Writes to app's public <code>SharedPreferences</code> asynchronously.
     * <p>Do not use for passing data or settings between Android objects like <code>Service</code>
     * or <code>Activity</code> which are to be used by following instructions passed with Android background
     * process (like <code>Intent</code>, <code>startService</code>, <code>unbindServie</code>, etc),
     * since they are asynchronous and it will end up in
     * race conditions.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data Value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void floatApply(Enum key, float data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putFloat(key.name(), data);
        editor.apply();
    }

    public float readFloat(Enum key) {
        return sharedPreferences.getFloat(key.name(), defaultFloatOnEmpty);
    }


    // StringSet
    // ---------------------------------------------------------------------------------------------

    /**
     * Writes <code>String </code>to app's public <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void stringSetCommit(Enum key, Set<String> data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putStringSet(key.name(), data);
        editor.commit();
    }

    /**
     * Writes to app's public <code>SharedPreferences</code> asynchronously.
     * <p>Do not use for passing data or settings between Android objects like <code>Service</code>
     * or <code>Activity</code> which are to be used by following instructions passed with Android background
     * process (like <code>Intent</code>, <code>startService</code>, <code>unbindServie</code>, etc),
     * since they are asynchronous and it will end up in
     * race conditions.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data Value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void stringSetApply(Enum key, Set<String> data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putStringSet(key.name(), data);
        editor.apply();
    }

    public Set<String> readStringSet(Enum key) {
        return sharedPreferences.getStringSet(key.name(), defaultStringSetOnEmpty);
    }
}
