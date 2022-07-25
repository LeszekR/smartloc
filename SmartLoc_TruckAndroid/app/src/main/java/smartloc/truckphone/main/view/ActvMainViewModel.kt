package smartloc.truckphone.main.view

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import org.jetbrains.annotations.NotNull
import smartloc.truckphone.R

class ActvMainViewModel() : ViewModel() {

    // TU PRZERWAŁEM
    // https://kotlinlang.org/docs/basic-types.html#operations

    private val buttonTrackingLiveData: MutableLiveData<DataButtonWithText> by lazy {
        MutableLiveData<DataButtonWithText>().also {
            it.value = DataButtonWithText(
                R.string.button_main_init_no_text,
                null
            )
        }
    }
    fun getButtonTrackingLiveData(): LiveData<DataButtonWithText> {
        return buttonTrackingLiveData;
    }
    fun updateButtonTracking(@NotNull dataButtonWithText: DataButtonWithText) {
        buttonTrackingLiveData.postValue(dataButtonWithText)
    }


    private val buttonServerLiveData: MutableLiveData<DataButtonWithIcon> by lazy {
        MutableLiveData<DataButtonWithIcon>().also {
            it.value = DataButtonWithIcon(null, null)
        }
    }
    fun getButtonServerLiveData(): LiveData<DataButtonWithIcon> {
        return buttonServerLiveData;
    }
    fun updateButtonServer(@NotNull dataButtonWithIcon: DataButtonWithIcon) {
        buttonServerLiveData.postValue(dataButtonWithIcon)
    }


    private val buttonMessagesLiveData: MutableLiveData<DataButtonWithText> by lazy {
        MutableLiveData<DataButtonWithText>().also {
            it.value = DataButtonWithText(
                R.string.button_main_messages,
                null)
        }
    }
    fun getButtonMessagesLiveData(): LiveData<DataButtonWithText> {
        return buttonMessagesLiveData;
    }
    fun updateButtonMessages(@NotNull dataButtonWithText: DataButtonWithText) {
        buttonMessagesLiveData.postValue(dataButtonWithText)
    }


    private val buttonOrdersLiveData: MutableLiveData<DataButtonWithText> by lazy {
        MutableLiveData<DataButtonWithText>().also {
            it.value = DataButtonWithText(
                R.string.button_main_all_orders,
                null)
        }
    }
    fun getButtonOrdersLiveData(): LiveData<DataButtonWithText> {
        return buttonOrdersLiveData;
    }
    fun updateButtonOrders(@NotNull dataButtonWithText: DataButtonWithText) {
        buttonOrdersLiveData.postValue(dataButtonWithText)
    }
}
