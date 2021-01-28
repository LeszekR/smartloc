package smartloc.exceptions;


public enum EProdException implements IException {


    BAD_TASK_ENABLE_PARAMS ("TaskEnableParams does not allow nReps!=null when taskRestart=false"),
    BAD_TASK_INTERVAL ("LoopTask interval must be at least = Config.DELAY_INSTANT_RUN_ONCE"),
    FORBIDDEN_TASK_NREPS_WITH_RUNSETTER ("LoopTask with nextRunSetter!=null must have nReps=null to run indefinitely until success"),
    NULL_TASK_RUNNER_LISTENER("TaskRunnerEngine.listener<TaskRunner> must not be NULL"),

    BAD_INPUT_FOR_TASK_RUNNER("Illegal input for this TaskRunner implementation"),
    LOOP_TASK_NOT_FOUND ("No such loop task in tasks[]"),
    LOOP_TASK_NREPS_LESS_ZERO ("Illegal state of LoopTask.nReps"),
    LOOP_TASK_NREPS_NULL ("This task has nReps=null - cannot set nReps from TaskEnableParams"),
    NOT_IMPLEMENTED_METHOD ("Method not implemented yet"),
    PACKET_TYPE_UNKNOWN("Packet type unknown"),
    PACKET_TYPE_ERROR("Packet type missing"),
    PACKET_ID_UNRECOGNIZABLE("Packet's vars count more than 2 - impossible to check if has ID"),
    PACKET_ALREADY_HAS_POSITION("Illegal attempt to set Position on Packet that already has position"),
    PACKET_STRING_EMPTY("Empty string in packet - unrecognizable packet type"),
    UNKNOWN_PERMISSION_REQUIREMENT ("Permission is not supported by the app - should it? be"),

    // TODO remove all redundant values - but only after full implementation of self-restart-service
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
