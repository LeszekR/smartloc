package smartloc.truckPhone.components.exceptions;


public enum EProdException implements IException {


    NOT_IMPLEMENTED_METHOD ("METHOD NOT IMPLEMENTED");


    public final String message;

    EProdException(String exceptionType) {
        message = exceptionType;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
