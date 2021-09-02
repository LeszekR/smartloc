package smartloc.truckphone.main.view;

import javax.inject.Singleton;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import lombok.Getter;
import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.model.ActvButtonTextColor;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;

@Singleton
public class ActvMainViewModel extends ViewModel {

    final AppState appState;

    @Getter private final MutableLiveData<ActvButtonTextColor> liveDataButTracking = new MutableLiveData<>();
    @Getter private final MutableLiveData<ActvButtonTextColor> liveDataButServer = new MutableLiveData<>();
    @Getter private final MutableLiveData<ActvButtonTextColor> liveDataButOrdersAll = new MutableLiveData<>();
    @Getter private final MutableLiveData<ActvButtonTextColor> liveDataButMessages = new MutableLiveData<>();

    public ActvMainViewModel() {
        appState = Main.getMainContext().appGraph.appState();
    }


    public void updateButtonTracking() {
        ActvButtonTextColor actvButtonTextColor;

        if (!appState.isTrackingOn()) {
            actvButtonTextColor = new ActvButtonTextColor(
                    R.string.button_main_tracking_enable,
                    R.color.background_button_main_alarm);

        } else if (!appState.isGpsOn() && appState.isNetAvailable())
            actvButtonTextColor = new ActvButtonTextColor(
                    R.string.button_tracking_disable,
                    R.color.background_button_main_warning);

        else
            actvButtonTextColor = new ActvButtonTextColor(
                    R.string.button_tracking_disable,
                    R.color.background_button_main_ok);

        // TU PRZERWAŁEM - live data is not observed - does not bring reaction in MainActv
        liveDataButTracking.postValue(actvButtonTextColor);
        liveDataButTracking.setValue(actvButtonTextColor);

//        final Button trackingButton = findViewById(R.id.button_tracking);
//
//        if (!appState.isTrackingOn())
//            setButtonTextAndColor(trackingButton,
//                    R.string.button_main_tracking_enable,
//                    R.color.background_button_main_alarm);
//
//        else if (!appState.isGpsOn() && appState.isNetAvailable())
//            setButtonTextAndColor(trackingButton,
//                    R.string.button_tracking_disable,
//                    R.color.background_button_main_warning);
//
//        else
//            setButtonTextAndColor(trackingButton,
//                    R.string.button_tracking_disable,
//                    R.color.background_button_main_ok);
    }

}
