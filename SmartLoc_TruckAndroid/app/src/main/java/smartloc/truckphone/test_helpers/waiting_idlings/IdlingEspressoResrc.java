package smartloc.truckphone.test_helpers.waiting_idlings;
/*
 * Copyright 2016, The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import java.util.concurrent.atomic.AtomicBoolean;

import androidx.annotation.Nullable;
import androidx.test.espresso.IdlingResource;
import smartloc.truckphone.globals.utils.UtilStatic;

/**
 * A very simple implementation of {@link IdlingResource}.
 * <p>
 * Consider using CountingIdlingResource from espresso-contrib package if you use this class from
 * multiple threads or need to keep a count of pending operations.
 */

public class IdlingEspressoResrc implements IdlingResource {


    @Nullable private volatile ResourceCallback mCallback;

    // Idleness is controlled with this boolean.
    private final AtomicBoolean mIsIdleNow = new AtomicBoolean(true);

    private final IdlingEnum idlingEnum;

    public IdlingEspressoResrc(IdlingEnum idlingEnum) {
        this.idlingEnum = idlingEnum;
    }




    @Override
    public String getName() {
        return idlingEnum.name();
    }

    @Override
    public boolean isIdleNow() {
        UtilStatic.logNamePid(getName(),"isIdleNow: " +  mIsIdleNow.get());
        return mIsIdleNow.get();
    }

    @Override
    public void registerIdleTransitionCallback(ResourceCallback callback) {
        mCallback = callback;
    }

    /**
     * Sets the new idle state, if idle is true, it pings the {@link ResourceCallback}.
     * @param idle false if there are pending operations, true if idle.
     */
    public void setIdleState(boolean idle) {
        UtilStatic.logNamePid(getName(),"setIdleState: " + idle);
        mIsIdleNow.set(idle);
        if (idle && mCallback != null) {
            mCallback.onTransitionToIdle();
        }
    }
}