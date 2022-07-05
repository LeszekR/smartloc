package smartloc.truckphone.main.view

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.internal.DoubleCheck.lazy
import smartloc.truckphone.main.controller.main.AppState


class ActvMainViewModel(val appState: AppState) : ViewModel() {

    enum class EButtonTrackingState {
        BUT_TRACKING_OFF,
        BUT_TRACKING_ON_GPS_OFF,
        BUT_TRACKING_ON_GPS_ON
    }

    private val buttonTrackingLiveData: MutableLiveData<EButtonTrackingState> by lazy {
        MutableLiveData<eButtonTrackingState>().also {
            setTrackingButtonState()
        }
    }

    private fun setTrackingButtonState(): EButtonTrackingState {
        return if (!appState.isTrackingOn)
            EButtonTrackingState.BUT_TRACKING_OFF
        else if (!appState.isGpsOn && appState.isNetAvailable)
            EButtonTrackingState.BUT_TRACKING_ON_GPS_OFF
        else
            EButtonTrackingState.BUT_TRACKING_ON_GPS_ON
    }
}
