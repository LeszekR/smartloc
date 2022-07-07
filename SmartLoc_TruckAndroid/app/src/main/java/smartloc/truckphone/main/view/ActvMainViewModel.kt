package smartloc.truckphone.main.view

import android.provider.ContactsContract
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import lombok.Getter
import org.jetbrains.annotations.NotNull
import smartloc.truckphone.R
import smartloc.truckphone.main.controller.main.AppState
import javax.inject.Inject
import javax.inject.Singleton

class ActvMainViewModel() : ViewModel() {

    // TU PRZERWAŁEM
    // https://kotlinlang.org/docs/basic-types.html#operations

    private val buttonTrackingLiveData: MutableLiveData<DataButtonTracking> by lazy {
        MutableLiveData<DataButtonTracking>().also {
            it.value = DataButtonTracking(
                R.string.button_main_tracking_disable,
                R.color.background_button_main_ok
            )
        }
    }

    fun getButtonTrackingLiveData(): LiveData<DataButtonTracking> {
        return buttonTrackingLiveData;
    }

    fun updateButtonTracking(@NotNull dataButtonTracking: DataButtonTracking) {
        buttonTrackingLiveData.postValue(dataButtonTracking)
    }


    private val buttonServerLiveData: MutableLiveData<DataButtonServer> by lazy {
        MutableLiveData<DataButtonServer>().also {
            it.value = DataButtonServer(
                R.drawable.icons8_offline_48,
                R.color.background_button_main_alarm
            )
        }
    }

    fun getButtonServerLiveData(): LiveData<DataButtonServer> {
        return buttonServerLiveData;
    }

    fun updateButtonServer(@NotNull dataButtonServer: DataButtonServer) {
        buttonServerLiveData.postValue(dataButtonServer)
    }
}
