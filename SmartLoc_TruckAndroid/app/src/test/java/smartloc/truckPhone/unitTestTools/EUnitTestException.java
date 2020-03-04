package smartloc.truckPhone.unitTestTools;

import smartloc.truckPhone.exceptions.IException;

public enum EUnitTestException implements IException {

    UNIPLEMENTED_TEST("This test is not implemented yet");



    public final String message;

    EUnitTestException(String exceptionType) {
        message = exceptionType;
    }

    @Override
    public String getMessage() {
        return message;
    }

    }
