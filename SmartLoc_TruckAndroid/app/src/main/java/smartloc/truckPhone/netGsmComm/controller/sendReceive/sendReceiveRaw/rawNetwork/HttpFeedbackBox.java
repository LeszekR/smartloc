package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork;

import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.Getter;
import lombok.Setter;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawReceiver;

// =================================================================================================
/**
 * Contact box for <tt>RawSenderHttp</tt> to get its necessary circular dependencies.
 * <br>It makes it possible to perform the following:
 * <ul>
 *     <li>if sending <tt>PacketS</tt> failed - to return unsent packets to <tt>SchedulerOutbox</tt>
 *     who will try to send them again</li>
 *     <li>if sending <tt>PacketS</tt> succeeded - to call <tt>RawReceiver</tt> success response</li>
 * </ul>
 * This class' <tt>getters</tt> could be replaced with calls to <tt>main.appGraph.schedulerOutbox()</tt> and
 * <tt>main.appGraph.rawReceiver()</tt> but then mocking those objects in tests would require
 * stubbing <tt>AppGraph</tt> or <tt>Main</tt>.
 */
@Singleton
public class HttpFeedbackBox {

    @Setter @Getter private SchedulerOutbox schedulerOutbox;
    @Setter @Getter private RawReceiver rawReceiver;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    HttpFeedbackBox(){}
}
