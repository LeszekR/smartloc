//package com.example.leszek.zarzur_async_test.waiting_idlings;
//
//import java.util.HashMap;
//import java.util.Objects;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import lombok.AccessLevel;
//import lombok.Getter;
//import com.example.leszek.zarzur_async_test.utils.Utils;
//
//
//public class IdlingRepo {
//
//    private static final String TAG = "IdlingRepo";
//
//    // The Idling Resource which will be null in production.
//    @Nullable
//    @Getter(AccessLevel.PRIVATE)
//    private HashMap<IdlingEnum, IdlingEspressoResrc> idlingMap = new HashMap<>();
//
//    private static IdlingRepo instance;
//
//    private static IdlingRepo getInstance() {
//        if (instance == null)
//            instance = new IdlingRepo();
//        return instance;
//    }
//
//    /**
//     * Only called from test, creates and returns a new {@link IdlingEspressoResrc}.
//     */
//    @NonNull
//    public static IdlingEspressoResrc getIdlingResource(IdlingEnum idlingEnum) {
//        if (Objects.requireNonNull(getInstance().getIdlingMap()).get(idlingEnum) == null) {
//            IdlingEspressoResrc resource = new IdlingEspressoResrc(idlingEnum);
//            getInstance().getIdlingMap().put(idlingEnum, resource);
//            return resource;
//        }
//        return getInstance().getIdlingMap().get(idlingEnum);
//    }
//
//    public static void setIdleState(IdlingEnum idlingEnum, boolean idleState) {
//        Utils.logNamePid(TAG, idlingEnum.name() + ": " + idleState);
//        // will be null in production
//        if (getInstance().getIdlingMap() == null) return;
//        getIdlingResource(idlingEnum).setIdleState(idleState);
//    }
//}
