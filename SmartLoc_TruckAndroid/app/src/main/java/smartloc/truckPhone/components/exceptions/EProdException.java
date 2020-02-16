package smartloc.truckPhone.components.exceptions;


public enum EProdException implements IException {


    NOT_IMPLEMENTED_METHOD ("METHOD NOT IMPLEMENTED"),
    LOOP_TASK_NOT_FOUND ("No such loop task in tasks[]");


    public final String message;

    EProdException(String exceptionType) {
        message = exceptionType;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
