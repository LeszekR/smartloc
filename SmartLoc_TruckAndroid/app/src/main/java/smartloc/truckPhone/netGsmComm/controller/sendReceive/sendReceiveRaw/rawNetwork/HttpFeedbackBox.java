package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import lombok.Getter;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawReceiver;

// =================================================================================================
/**
 * Contact box for <tt>RawSenderHttp</tt> to get its necessary circular dependencies.
 * <br><br>It makes the following possible:
 * <ul>
 *     <li>in case of error sending <tt>PacketS</tt> - to return them to <tt>SchedulerOutbox</tt>
 *     who will and send them again</li>
 *     <li>in case of successful sending <tt>PacketS</tt> - to call <tt>RawReceiver</tt> success response</li>
 * </ul>
 */
@Singleton
public class HttpFeedbackBox {
    
    
    @Getter private RawReceiver rawReceiver;
    @Getter private SchedulerOutbox schedulerOutbox;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public HttpFeedbackBox(
            @NonNull RawReceiver rawReceiver,
            @NonNull SchedulerOutbox schedulerOutbox){
        
        this.rawReceiver = rawReceiver;
        this.schedulerOutbox = schedulerOutbox;
    }
}
