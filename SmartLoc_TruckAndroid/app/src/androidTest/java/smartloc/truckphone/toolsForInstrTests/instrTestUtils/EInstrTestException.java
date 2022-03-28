package smartloc.truckphone.toolsForInstrTests.instrTestUtils;

import smartloc.truckphone.exceptions.IException;

public enum EInstrTestException implements IException {

    BAD_TASK_INTERVAL_FOR_SUCCESS("LoopTask withSimple nextRunSetter interval must be equal to its primary interval"),
    VIEW_NOT_FOUND("View not found in hierarchy"),
    FAILED_TO_KILL_APP("The app still runs, package name: "),
    FAILED_ADB_GETSTRING_COMMAND("Failed to return string from exec adb command: "),
    LOCATION_QUEUE_EMPTY("Locations queue is empty - set ENOUGH locations BEFORE TEST"),
    LOCATION_TABLE_EMPTY("Locations table is empty - you must pass at least ONE location to test"),
    LOCATION_LISTENER_ARR_EMPTY("LocationListener array is empty - one LocationListener should be set"),
    LOCATION_LISTENER_ARR_TOO_MANY("LocationListener array contains MORE THAN 1 LISTENER - SmartLoc should use only one at a time"),
    LOCATION_HAS_NOT_2_COORDS("Location coords must contain EXACTLY TWO double coordinates"),
    ESPRESSO_VIEW_NOT_FOUND("Espresso failed to find the view before timeout"),
    UIAUTO_VIEW_NOT_FOUND("UiAutomator failed to find the view before timeout"),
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
