package smartloc.truckphone.utilsForInstrTests.instrTestTools;

import smartloc.truckphone.exceptions.IException;

public enum EInstrTestException implements IException {

    BAD_TASK_INTERVAL_FOR_SUCCESS("LoopTask with nextRunSetter interval must be equal to its primary interval"),
    VIEW_NOT_FOUND("View not found in hierarchy"),
    FAILED_TO_KILL_APP("The app still runs, package name: "),
    FAILED_ADB_GETSTRING_COMMAND("Failed to return string from exec adb command: "),
    UNIMPLEMENTED_TEST("This test is not implemented yet"),
    UNIMPLEMENTED_UIAUTOMATOR_TEST("This test needs UI_AUTOMATOR and is not implemented yet");


    public final String message;

    EInstrTestException(String exceptionType) {
        message = exceptionType;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
