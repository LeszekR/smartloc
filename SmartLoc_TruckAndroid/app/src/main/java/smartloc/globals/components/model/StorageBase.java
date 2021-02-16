package smartloc.globals.components.model;

import android.content.SharedPreferences;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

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


    protected StorageBase(Main main, String sharedPrefsId) {
//        Context main = Main.getInstance();
//        String prefsId = main.getString(R.string.SHARED_PREFS_PULSE_MONITOR);
//        sharedPreferences = main.getSharedPreferences(prefsId, MODE_PRIVATE);
        sharedPreferences = main.getSharedPreferences(sharedPrefsId, MODE_PRIVATE);
    }


    /** STRING */
    /**
     * Writes <code>String </code>to app's private <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's private <code>SharedPreferences</code>).
     */
    protected void commitString(@NotNull Enum<?> key, String data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key.name(), data);
        editor.commit();
    }

    /**
     * Writes to app's <code>SharedPreferences</code> asynchronously.
     * <p>Do not use for passing data or settings between Android objects like <code>Service</code>
     * or <code>Activity</code> which are to be used by following instructions passed with Android background
     * process (like <code>Intent</code>, <code>startService</code>, <code>unbindServie</code>, etc),
     * since they are asynchronous and it will end up in
     * race conditions.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's <code>SharedPreferences</code>).
     */
    protected void applyString(@NotNull Enum<?> key, String data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key.name(), data);
        editor.apply();
    }

    protected String readString(@NotNull Enum<?> key) {
        return sharedPreferences.getString(key.name(), defaultStringOnEmpty);
    }

    protected String readString(@NotNull Enum<?> key, @Nullable String defaultValue) {
        return sharedPreferences.getString(key.name(), defaultValue);
    }


    /** BOOLEAN */
    /**
     * Writes <code>String </code>to app's <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's <code>SharedPreferences</code>).
     */
    protected void commitBool(@NotNull Enum<?> key, boolean data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(key.name(), data);
        editor.commit();
    }

    protected void commitBool(@NotNull String key, boolean data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(key, data);
        editor.commit();
    }

    /**
     * Writes to app's <code>SharedPreferences</code> asynchronously.
     * <p>Do not use for passing data or settings between Android objects like <code>Service</code>
     * or <code>Activity</code> which are to be used by following instructions passed with Android background
     * process (like <code>Intent</code>, <code>startService</code>, <code>unbindServie</code>, etc),
     * since they are asynchronous and it will end up in
     * race conditions.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data Value to be stored in {@link StorageBase} (app's <code>SharedPreferences</code>).
     */
    protected void applyBool(@NotNull Enum<?> key, boolean data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(key.name(), data);
        editor.apply();
    }

    protected boolean readBool(@NotNull Enum<?> key) {
        return sharedPreferences.getBoolean(key.name(), defaultBoolOnEmpty);
    }

    protected boolean readBool(@NotNull String key) {
        return sharedPreferences.getBoolean(key, defaultBoolOnEmpty);
    }

    protected boolean readBool(@NotNull Enum<?> key, boolean defaultValue) {
        return sharedPreferences.getBoolean(key.name(), defaultValue);
    }

    protected boolean readBool(@NotNull String key, boolean defaultValue) {
        return sharedPreferences.getBoolean(key, defaultValue);
    }


    /** INT */
    /**
     * Writes <code>String </code>to app's <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data alue to be stored in {@link StorageBase} (app's <code>SharedPreferences</code>).
     */
    protected void commitInt(@NotNull Enum<?> key, int data) {
        commitInt(key.name(), data);
    }

    protected void commitInt(@NotNull String key, int data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(key, data);
        editor.commit();
    }

    /**
     * Writes to app's <code>SharedPreferences</code> asynchronously.
     * <p>Do not use for passing data or settings between Android objects like <code>Service</code>
     * or <code>Activity</code> which are to be used by following instructions passed with Android background
     * process (like <code>Intent</code>, <code>startService</code>, <code>unbindServie</code>, etc),
     * since they are asynchronous and it will end up in
     * race conditions.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's <code>SharedPreferences</code>).
     */
    protected void applyInt(@NotNull Enum<?> key, int data) {
        applyInt(key.name(), data);
    }

    protected void applyInt(@NotNull String key, int data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(key, data);
        editor.apply();
    }

    protected int readInt(@NotNull Enum<?> key) {
        return readInt(key.name());
    }

    protected int readInt(@NotNull Enum<?> key, int devaultValue) {
        return readInt(key.name(), devaultValue);
    }

    protected int readInt(@NotNull String key) {
        return sharedPreferences.getInt(key, defaultIntOnEmpty);
    }

    protected int readInt(@NotNull String key, int devaultValue) {
        return sharedPreferences.getInt(key, devaultValue);
    }


    /** LONG */
    /**
     * Writes <code>String </code>to app's <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's <code>SharedPreferences</code>).
     */
    protected void commitLong(@NotNull Enum<?> key, long data) {
        commitLong(key.name(), data);
    }

    protected void commitLong(@NotNull String key, long data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putLong(key, data);
        editor.commit();
    }

    /**
     * Writes to app's <code>SharedPreferences</code> asynchronously.
     * <p>Do not use for passing data or settings between Android objects like <code>Service</code>
     * or <code>Activity</code> which are to be used by following instructions passed with Android background
     * process (like <code>Intent</code>, <code>startService</code>, <code>unbindServie</code>, etc),
     * since they are asynchronous and it will end up in
     * race conditions.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data Value to be stored in {@link StorageBase} (app's <code>SharedPreferences</code>).
     */
    protected void applyLong(@NotNull Enum<?> key, long data) {
        applyLong(key.name(), data);
    }

    protected void applyLong(@NotNull String key, long data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putLong(key, data);
        editor.apply();
    }

    protected long readLong(@NotNull Enum<?> key) {
        return readLong(key.name());
    }

    protected long readLong(@NotNull Enum<?> key, long defaultValue) {
        return readLong(key.name(), defaultValue);
    }

    protected long readLong(@NotNull String key) {
        return sharedPreferences.getLong(key, defaultLongOnEmpty);
    }

    protected long readLong(@NotNull String key, long defaultValue) {
        return sharedPreferences.getLong(key, defaultValue);
    }


    /** FLOAT */
    /**
     * Writes <code>String </code>to app's <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's <code>SharedPreferences</code>).
     */
    protected void commitFloat(@NotNull Enum<?> key, float data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putFloat(key.name(), data);
        editor.commit();
    }

    /**
     * Writes to app's <code>SharedPreferences</code> asynchronously.
     * <p>Do not use for passing data or settings between Android objects like <code>Service</code>
     * or <code>Activity</code> which are to be used by following instructions passed with Android background
     * process (like <code>Intent</code>, <code>startService</code>, <code>unbindServie</code>, etc),
     * since they are asynchronous and it will end up in
     * race conditions.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data Value to be stored in {@link StorageBase} (app's <code>SharedPreferences</code>).
     */
    protected void applyFloat(@NotNull Enum<?> key, float data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putFloat(key.name(), data);
        editor.apply();
    }

    protected float readFloat(@NotNull Enum<?> key) {
        return sharedPreferences.getFloat(key.name(), defaultFloatOnEmpty);
    }


    /** STRING_SET */
    /**
     * Writes <code>String </code>to app's <code>SharedPreferences</code> synchronously -
     * will block main thread. Therefore use only where synchronous write is necessary.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data value to be stored in {@link StorageBase} (app's <code>SharedPreferences</code>).
     */
    protected void commitStringSet(@NotNull Enum<?> key, Set<String> data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putStringSet(key.name(), data);
        editor.commit();
    }

    /**
     * Writes to app's <code>SharedPreferences</code> asynchronously.
     * <p>Do not use for passing data or settings between Android objects like <code>Service</code>
     * or <code>Activity</code> which are to be used by following instructions passed with Android background
     * process (like <code>Intent</code>, <code>startService</code>, <code>unbindServie</code>, etc),
     * since they are asynchronous and it will end up in
     * race conditions.
     *
     * @param key  key of the value in {@link StorageBase}
     * @param data Value to be stored in {@link StorageBase} (app's <code>SharedPreferences</code>).
     */
    protected void applyStringSet(@NotNull Enum<?> key, Set<String> data) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putStringSet(key.name(), data);
        editor.apply();
    }

    protected Set<String> readStringSet(@NotNull Enum<?> key) {
        return sharedPreferences.getStringSet(key.name(), defaultStringSetOnEmpty);
    }
}
