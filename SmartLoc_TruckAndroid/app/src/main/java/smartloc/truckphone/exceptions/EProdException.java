package smartloc.truckphone.exceptions;


public enum EProdException implements IException {

    ILLEGAL_INTERFACE_IMPLEMENTING_CLASS("This interface does not allow this class to implement it."),
    VIEW_NOT_FOUND_IN_RES("Failed to find requested view in resources"),
    DIALOG_BUTTON_YES_NOT_DEFINED("DialogParams must receive at least caption for button YES (listener is optional)"),

    FAILED_TO_READ_ASK_TRACKING_MESSAGE_IDS("Failed to read message ids in Dialogs.repeatAskEnableTracking()"),
    TRACKING_TOO_FAST("To short tracking interval - LocationManager fastest interval is 1 second"),

    UNIMPLEMENTED_METHOD("This method has not been implemented"),
    WAITING_THREAD_TASK_NULL("WaitingThread task callable must not be null"),
    SWITCH_MISSING_CASE("Switch case missing"),

    DIALOG_NON_INJECTABLE("This dialog does not need dependency injection"),
    DIALOG_CREATION_FAILED("Either CONSTRUCTOR EXCEPTION or UNKNOWN CLASS of dialog"),
    DIALOG_UNKNOWN_INJECTION("Unknown case for injection of this dialog"),

    NULL_TASK_RUNNER_LISTENER("TaskRunnerEngine.listener<TaskRunner> must not be NULL"),
    BAD_INPUT_FOR_TASK_RUNNER("Illegal input for this TaskRunner implementation"),
    NULL_INPUT_FOR_NONNULL_TASK_RUNNER("This implementation of TaskRunner requires non-null input"),
    FORBIDDEN_PERMANENT_TASK_TOGGLE_ACTIVE("LoopTaskPermanent must NEVER toggle its active field"),
    FORBIDDEN_PERMANENT_TASK_TOGGLE_NREPS("LoopTaskPermanent must NEVER toggle its nReps field"),
    BAD_TASK_INTERVAL_TOO_SHORT("LoopTask interval must be at least = Config.DELAY_INSTANT_RUN_ONCE"),
    FORBIDDEN_TASK_TYPE_FOR_INSTANT_PERMANENT("instantRunPermanentTask only accepts LoopTaskPermanent"),
    FORBIDDEN_TASK_TYPE_FOR_ENABLE_UNLIMITED("enableTaskRepsUnlimited only accepts LoopTaskRepsUnlimited"),
    FORBIDDEN_TASK_TYPE_FOR_ENABLE_LIMITED("enableTaskRepsLimited only accepts LoopTaskRepsLimited"),
    FORBIDDEN_TASK_TYPE_FOR_ENABLE_SINGLERUN("enableTaskRepsSingleRun only accepts LoopTaskSinglerun"),

    LOOP_TASK_NOT_FOUND ("No such loop task in tasks[]"),
    LOOP_TASK_UNLIMITED_NREPS_NOT_ALLOWED ("LoopTaskRepsUnlimited does not accept limited nReps"),
    LOOP_TASK_NREPS_NULL ("This task has nReps=null - cannot set nReps from TaskEnableParams"),
    LOOP_TASK_NREPS_NOT_NULL ("This task has nReps!=null - cannot set nReps=null from TaskEnableParams"),
    LOOP_TASK_NREPS_SINGLE ("LoopTaskSingeRun - can only set nReps=1 or nReps=0"),
    RUN_SETTER_NOT_FOUND ("Could not find ILoopTaskSuccessChecker for runSetter role in provide array."),
    LOOP_TASK_RUNSETTER_OR_FAILINTERVAL_NULL ("LoopTask must either have both or none of: nextRunSetter and failInterval"),

    NOT_IMPLEMENTED_METHOD ("Method not implemented yet"),
    PACKET_TYPE_UNKNOWN("Packet type unknown"),
    PACKET_TYPE_ERROR("Packet type missing"),
    PACKET_ID_UNRECOGNIZABLE("Packet's vars count more than 2 - impossible to check if has ID"),
    PACKET_ALREADY_HAS_POSITION("Illegal attempt to set Position on Packet that already has position"),
    PACKET_STRING_EMPTY("Empty string in packet - unrecognizable packet type"),
    PACKET_STRING_NO_PAYLOAD("No payload in packet string"),
    UNKNOWN_PERMISSION_REQUIREMENT ("Permission is not supported by the app - should it? be"),

    // TODO 9: remove all redundant values - but only after full implementation of self-restart-service
    SERVICE_MULTI_INSTANCES("MULTIPLE INSTANCES OF SERVICE FOUND"),
    INTENT_WITH_NO_EXTRAS("INTENT HAS NO EXTRAS"),
    SERVICE_HAS_NOT_STARTED("Service has not started"),
    INTENT_EXTRA_IS_NULL("BAD INTENT EXTRA - key exists but extra does not"),
    CLASS_NONEXISTENT("CLASS DOES NOT EXIST"),
    VERSION_NOT_HANDLED("THIS ANDROID VERSION IS NOT HANDLED"),
    RESTART_INTENT_NULL("NULL RESTART INTENT to RestartBroadcastReceiver"),
    RESTART_INTENT_ACTION_NULL("NO ACTION IN INTENT to RestartBroadcastReceiver"),
    RESTART_INTENT_ACTION_BAD("BAD RESTART INTENT to RestartBroadcastReceiver"),
    RESTART_EXTRAS_MISSING("MISSING EXTRAS in intent to RestartBroadcastReceiver"),
    RESTART_CLASS_MISSING("MISSING RESTART SERVICE CLASS in intent to RestartBroadcastReceiver"),
    RESTART_CLASS_NONEXISTENT("NON-EXISTENT RESTART SERVICE CLASS in intent to RestartJobService"),
    RESTART_REGISTER_RECEIVER_FAIL("FAILED TO REGISTER RESTART RECEIVER in RestartJobService");



    public final String message;

    EProdException(String exceptionType) {
        message = exceptionType;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
