package smartloc.truckPhone.components.taskRunner;

import androidx.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.NonNull;


// ================================================================================================
/**
 * Class controlling calls to task which has to be performed repeatedly either forever or n-times.
 * <br>It is run by {@link TaskRunner}.
 * <br><br>
 * <tt>LoopTaskS</tt> like <tt>EMainTask.TRY_SEND_NOW</tt> should try without any conditions, others,
 * e.g. - <tt>Reminders</tt> will only succeed if the app is visible. If not then <tt>TaskRunner</tt>
 * should keep <tt.nReps and <tt>tNext</tt> unchanged, otherwise after one failure task like
 * <tt>Reminders</tt> will not show when it becomes possible.
 * Those must have <tt>selfSetNextRun = true</tt>.
 * <br><br>
 * <tt>LoopTaskS</tt> that have <tt>selfSetNextRun = true</tt> must be deactivated manually or have non-null
 * <tt>nReps</tt> or they will run forever (e.g. <tt>Reminders</tt> must call <tt>setTaskNextRun()</tt>
 * in its <tt>onStart()</tt> callback).
 */
@NonNull
@AllArgsConstructor
public class LoopTask {

    @NonNull public Enum id;
    public int interval;
    public boolean active;
    public long timeNextRun;
    @Nullable public Integer nReps;
    public boolean storeTime;
    public boolean selfSetNextRun;
    public boolean runOnceAndRemove;
    @NonNull public Runnable callback;
}
