package smartloc.globals.components.model;

import android.content.SharedPreferences;

import org.jetbrains.annotations.NotNull;

import java.util.Set;

import lombok.Getter;
import smartloc.main.controller.main.Main;

import static android.content.Context.MODE_PRIVATE;


/**
 * Provider of write and read access to the app's private {@link SharedPreferences}.
 */
public class StorageBase {

    private final int defaultIntOnEmpty = -1;
    private final long defaultLongOnEmpty = -1;
    private final float defaultFloatOnEmpty = (float) -1.0;
    private final boolean defaultBoolOnEmpty = false;
    private final String defaultStringOnEmpty = null;
    private final Set<String> defaultStringSetOnEmpty = null;

    @Getter // TODO remove getter whon JsonEntry does not need it anymore
    private final SharedPreferences sharedPreferences;


    // DAGGER
    // ==============================================================================================
    public StorageBase(Main main, String sharedPrefsId) {
//        Context main = Main.getInstance();
//        String prefsId = main.getString(R.string.SHARED_PREFS_PULSE_MONITOR);
//        sharedPreferences = main.getSharedPreferences(prefsId, MODE_PRIVATE);
        sharedPreferences = main.getSharedPreferences(sharedPrefsId, MODE_PRIVATE);
    }

    // String


    /**
     * Writes <code>String </code>to app's private <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's private <code>SharedPreferences</code>).
     */
    public void commitString(@NotNull Enum<?> key, String data) {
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
     * @param data value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void applyString(@NotNull Enum<?> key, String data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key.name(), data);
        editor.apply();
    }

    public String readString(@NotNull Enum<?> key) {
        return sharedPreferences.getString(key.name(), defaultStringOnEmpty);
    }


    // boolean


    /**
     * Writes <code>String </code>to app's public <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void commitBool(@NotNull Enum<?> key, boolean data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(key.name(), data);
        editor.commit();
    }

    public void commitBool(@NotNull String key, boolean data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(key, data);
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
    public void applyBool(@NotNull Enum<?> key, boolean data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(key.name(), data);
        editor.apply();
    }

    public boolean readBool(@NotNull Enum<?> key) {
        return sharedPreferences.getBoolean(key.name(), defaultBoolOnEmpty);
    }

    public boolean readBool(@NotNull String key) {
        return sharedPreferences.getBoolean(key, defaultBoolOnEmpty);
    }

    public boolean readBool(@NotNull Enum<?> key, boolean defaultValue) {
        return sharedPreferences.getBoolean(key.name(), defaultValue);
    }

    public boolean readBool(@NotNull String key, boolean defaultValue) {
        return sharedPreferences.getBoolean(key, defaultValue);
    }


    // int


    /**
     * Writes <code>String </code>to app's public <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data alue to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void commitInt(@NotNull Enum<?> key, int data) {
        commitInt(key.name(), data);
    }

    public void commitInt(@NotNull String key, int data) {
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
    public void applyInt(@NotNull Enum<?> key, int data) {
        applyInt(key.name(), data);
    }

    public void applyInt(@NotNull String key, int data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(key, data);
        editor.apply();
    }

    public int readInt(@NotNull Enum<?> key) {
        return readInt(key.name());
    }

    public int readInt(@NotNull Enum<?> key, int devaultValue) {
        return readInt(key.name(), devaultValue);
    }

    public int readInt(@NotNull String key) {
        return sharedPreferences.getInt(key, defaultIntOnEmpty);
    }

    public int readInt(@NotNull String key, int devaultValue) {
        return sharedPreferences.getInt(key, devaultValue);
    }


    // long


    /**
     * Writes <code>String </code>to app's public <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void commitLong(@NotNull Enum<?> key, long data) {
        commitLong(key.name(), data);
    }

    public void commitLong(@NotNull String key, long data) {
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
    public void applyLong(@NotNull Enum<?> key, long data) {
        applyLong(key.name(), data);
    }

    public void applyLong(@NotNull String key, long data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putLong(key, data);
        editor.apply();
    }

    public long readLong(@NotNull Enum<?> key) {
        return readLong(key.name());
    }

    public long readLong(@NotNull Enum<?> key, long defaultValue) {
        return readLong(key.name(), defaultValue);
    }

    public long readLong(@NotNull String key) {
        return sharedPreferences.getLong(key, defaultLongOnEmpty);
    }

    public long readLong(@NotNull String key, long defaultValue) {
        return sharedPreferences.getLong(key, defaultValue);
    }


    // float


    /**
     * Writes <code>String </code>to app's public <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void commitFloat(@NotNull Enum<?> key, float data) {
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
    public void applyFloat(@NotNull Enum<?> key, float data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putFloat(key.name(), data);
        editor.apply();
    }

    public float readFloat(@NotNull Enum<?> key) {
        return sharedPreferences.getFloat(key.name(), defaultFloatOnEmpty);
    }


    // StringSet


    /**
     * Writes <code>String </code>to app's public <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's public <code>SharedPreferences</code>).
     */
    public void commitStringSet(@NotNull Enum<?> key, Set<String> data) {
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
    public void applyStringSet(@NotNull Enum<?> key, Set<String> data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putStringSet(key.name(), data);
        editor.apply();
    }

    public Set<String> readStringSet(@NotNull Enum<?> key) {
        return sharedPreferences.getStringSet(key.name(), defaultStringSetOnEmpty);
    }
}
