package smartloc.truckphone.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import smartloc.truckphone.globals.components.model.StorageBase;
import smartloc.truckphone.main.controller.main.Main;


public class TaskRunnerStorage extends StorageBase {

    public TaskRunnerStorage(@NotNull Main main, @NotNull String storageId) {
        super(main, storageId);
    }


    /** CREATING STORAGE ID FOR LOOP-TASK SAVED PARAMS */
    // =============================================================================================
    public static String makeStorageId_active(@NotNull IELoopTask id) {
        return makeStorageId(id, "_active");
    }

    public static String makeStorageId_interval(@NotNull IELoopTask id) {
        return makeStorageId(id, "_interval");
    }

    public static String makeStorageId_timeNextRun(@NotNull IELoopTask id) {
        return makeStorageId(id, "_timeNextRun");
    }

    public static String makeStorageId_nReps(@NotNull IELoopTask id) {
        return makeStorageId(id, "_nReps");
    }

    /**
     * This class must be <tt>abstract</tt> even though it has no <tt>abstract</tt> methods to prevent
     * its direct instantiation for any {@link TaskRunner}. If any two <tt>TaskRunners</tt> used its
     * direct i
     */
    private static String makeStorageId(@NotNull IELoopTask id, @NotNull String paramName){
        return "task_" + id.getClass().getSimpleName() + "_" + id.name() + "_" + paramName;
    }


    /** TASKS' PARAMS */
    // =============================================================================================
    /** active */
    public void saveActive(@NotNull String id, boolean active){
        commitBool(id, active);
    }

    public boolean readActive(@NotNull String id, boolean defaultVal){
        return readBool(id, defaultVal);
    }


    /** interval */
    public void saveInterval(@NotNull String id, long interval){
        commitLong(id, interval);
    }

    public long readInterval(@NotNull String id, long defaultVal){
        return readLong(id, defaultVal);
    }


    /** nReps */
    public void saveNreps(@NotNull String id, int nReps){
        commitInt(id, nReps);
    }

    public int readNreps(@NotNull String id, int defaultVal){
        return readInt(id, defaultVal);
    }


    /** timeNextRun */
    public void saveTimeNextRun(@NotNull String id, long timeNextRun){
        commitLong(id, timeNextRun);
    }

    public long readTimeNextRun(@NotNull String id){
        return readLong(id, 0);
    }
}
