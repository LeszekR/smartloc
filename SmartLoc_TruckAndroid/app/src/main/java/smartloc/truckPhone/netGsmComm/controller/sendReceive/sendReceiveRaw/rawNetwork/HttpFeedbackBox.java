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
 *     <li>in case sending <tt>PacketS</tt> failed - to return unsent packets to <tt>SchedulerOutbox</tt>
 *     who will and send them again</li>
 *     <li>in case of successful sending <tt>PacketS</tt> - to call <tt>RawReceiver</tt> success response</li>
 * </ul>
 * This class' <tt>getters</tt> could be replaced with calls to <tt>main.appGraph.schedulerOutbox()</tt> and
 * <tt>main.appGraph.rawReceiver()</tt> but then mocking those objects in tests would require
 * stubbing <tt>AppGraph</tt>.
 */
@Singleton
public class HttpFeedbackBox {

    @Setter @Getter private SchedulerOutbox schedulerOutbox;
    @Setter @Getter private RawReceiver rawReceiver;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public HttpFeedbackBox(){}
//    public HttpFeedbackBox(
//            @NonNull SchedulerOutbox schedulerOutbox,
//            @NonNull RawReceiver rawReceiver){
//
//        this.rawReceiver = rawReceiver;
//        this.schedulerOutbox = schedulerOutbox;
//    }
}
