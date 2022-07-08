package smartloc.truckphone.main.view

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import org.jetbrains.annotations.NotNull
import smartloc.truckphone.R

class ActvMainViewModel() : ViewModel() {

    // TU PRZERWAŁEM
    // https://kotlinlang.org/docs/basic-types.html#operations

    private val buttonTrackingLiveData: MutableLiveData<DataButtonText> by lazy {
        MutableLiveData<DataButtonText>().also {
            it.value = DataButtonText(R.string.button_main_init_no_text, null
            )
        }
    }
    fun getButtonTrackingLiveData(): LiveData<DataButtonText> {
        return buttonTrackingLiveData;
    }
    fun updateButtonTracking(@NotNull dataButtonText: DataButtonText) {
        buttonTrackingLiveData.postValue(dataButtonText)
    }


    private val buttonServerLiveData: MutableLiveData<DataButtonIcon> by lazy {
        MutableLiveData<DataButtonIcon>().also {
            it.value = DataButtonIcon(null, null)
        }
    }
    fun getButtonServerLiveData(): LiveData<DataButtonIcon> {
        return buttonServerLiveData;
    }
    fun updateButtonServer(@NotNull dataButtonIcon: DataButtonIcon) {
        buttonServerLiveData.postValue(dataButtonIcon)
    }


    private val buttonMessagesLiveData: MutableLiveData<DataButtonText> by lazy {
        MutableLiveData<DataButtonText>().also {
            it.value = DataButtonText(           
                R.string.button_main_messages,
                R.color.background_button_main_ok)
        }
    }
    fun getButtonMessagesLiveData(): LiveData<DataButtonText> {
        return buttonMessagesLiveData;
    }
    fun updateButtonMessages(@NotNull dataButtonText: DataButtonText) {
        buttonMessagesLiveData.postValue(dataButtonText)
    }


    private val buttonOrdersLiveData: MutableLiveData<DataButtonText> by lazy {
        MutableLiveData<DataButtonText>().also {
            it.value = DataButtonText(           
                R.string.button_main_all_orders,
                R.color.background_button_main_ok)
        }
    }
    fun getButtonOrdersLiveData(): LiveData<DataButtonText> {
        return buttonOrdersLiveData;
    }
    fun updateButtonOrders(@NotNull dataButtonText: DataButtonText) {
        buttonOrdersLiveData.postValue(dataButtonText)
    }
}
