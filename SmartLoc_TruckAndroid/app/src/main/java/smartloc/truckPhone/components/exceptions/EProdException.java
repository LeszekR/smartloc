package smartloc.truckPhone.components.exceptions;


public enum EProdException implements IException {


    NOT_IMPLEMENTED_METHOD ("Method not implemented yet"),
    PACKET_TYPE_UNKNOWN("Packet type unknown"),
    PACKET_TYPE_ERROR("Packet type missing"),
    PACKET_ID_UNRECOGNIZABLE("Packet's vars count more than 2 - impossible to check if has ID"),
    PACKET_ALREADY_HAS_POSITION("Illegal attempt to set Position on Packet that already has position"),
    PACKET_STRING_EMPTY("Empty string in packet - unrecognizable packet type"),
    LOOP_TASK_NOT_FOUND ("No such loop task in tasks[]"),
    LOOP_TASK_NREPS_LESS_ZERO ("Illegal state of LoopTask.nReps");


    public final String message;

    EProdException(String exceptionType) {
        message = exceptionType;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
