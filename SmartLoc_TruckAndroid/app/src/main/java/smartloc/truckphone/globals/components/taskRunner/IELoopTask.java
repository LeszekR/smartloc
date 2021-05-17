package smartloc.truckphone.globals.components.taskRunner;

import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;

/**
 * Interface only serving as unique class for <tt>enums</tt> with {@link LoopTask} ids.
 * <br><br>Since:
 * <ul>
 *     <li><tt>enums</tt> cannot be extended,
 *     <li>and we want to separate <tt>enums</tt> used for <tt>LoopTasks</tt> from all other enums
 *     by strong typing,
 *     <li>and we want to  separate <tt>enums</tt> of each {@link TaskRunner} implementation in
 *     its own dedicated file, so we must be able to extend base "enum" for this
 * </ul>
 * we created this interface, which must be implemented by an <tt>enum</tt> to be used as
 * <tt>LoopTask.id</tt>.
 * <br><br>
 */
public interface IELoopTask {

    // interface for strong typing enums used as LoopTask ids - no methods necessary here

    default String name() {

        if (!this.getClass().equals(Enum.class))
            throw MException.get(EProdException.ILLEGAL_INTERFACE_IMPLEMENTING_CLASS, this.getClass().getSimpleName());

        return ((Enum<?>) this).name();
    }
}
