package smartloc.globals.components.taskRunner;

import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;

/**
 * Interface only serving as unique class for <tt>enums</tt> with {@link LoopTask} ids.
 * <br><br>Since:
 * <ul>
 *     <li><tt>enums</tt> cannot be extended,
 *     <li>and we want to separate <tt>enums</tt> used for <tt>LoopTasks</tt> from all other enums,
 *     <li>and we want to  separate <tt>enums</tt> of each {@link TaskRunner} implementation in
 *     its own dedicated file
 * </ul>
 * we created this interface, which must be implemented by an <tt>enum</tt> to be used as
 * <tt>LoopTasks</tt> ids source.
 * <br><br>
 */
public interface IELoopTaskId {

    // interface for strong typing enums used as LoopTask ids - no methods necessary here

    public default String name() {

        if (!this.getClass().equals(Enum.class))
            throw MException.get(EProdException.ILLEGAL_INTERFACE_INHERITING_CLASS, this.getClass().getSimpleName());

        return ((Enum<?>) this).name();
    }
}
