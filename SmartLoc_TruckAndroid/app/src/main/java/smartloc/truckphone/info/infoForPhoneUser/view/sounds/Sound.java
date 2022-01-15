package smartloc.truckphone.info.infoForPhoneUser.view.sounds;

import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;

import javax.inject.Singleton;

import smartloc.truckphone.main.controller.main.Main;

@Singleton
public class Sound {

    private final Main main;

    public Sound(Main main) {
        this.main = main;
    }

    public void playSound() {
        Uri notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        Ringtone r = RingtoneManager.getRingtone(main, notification);
        r.play();
    }
}
