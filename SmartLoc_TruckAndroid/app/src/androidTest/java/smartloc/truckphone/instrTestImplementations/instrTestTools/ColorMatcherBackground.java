package smartloc.truckphone.instrTestImplementations.instrTestTools;

import android.content.res.Resources;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;

import org.hamcrest.Description;
import org.hamcrest.Matcher;

import androidx.core.content.res.ResourcesCompat;
import androidx.test.espresso.matcher.BoundedMatcher;

/**
 * source:
 * https://stackoverflow.com/questions/28742495/testing-background-color-espresso-android
 */
public class ColorMatcherBackground extends BoundedMatcher<View, View> {

    int actualColor;
    int expectedColor;
    String message;
    final int expectedResourceId;

    public static Matcher<View> matchesBackgroundColor(final int colorId) {
        return new ColorMatcherBackground(colorId);
    }

    private ColorMatcherBackground(final int colorId) {
        super(View.class);
        this.expectedResourceId = colorId;
    }

    @Override
    protected boolean matchesSafely(View view) {
        if (view.getBackground() == null) {
            message = view.getId() + " does not have a background";
            return false;
        }
        Resources resources = view.getContext().getResources();
        expectedColor = ResourcesCompat.getColor(resources, expectedResourceId, null);

        try {
            Object background = view.getBackground();
            if (background instanceof ColorDrawable)
                return expectedColor == ((ColorDrawable) background).getColor();
            else if (background instanceof GradientDrawable)
                return expectedColor == ((GradientDrawable) background).getColor().getDefaultColor();
            else if (background instanceof StateListDrawable)
                return new PorterDuffColorFilter(expectedColor, PorterDuff.Mode.MULTIPLY)
                        .equals(((StateListDrawable) background).getCurrent().getColorFilter());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public void describeTo(Description description) {
        if (actualColor != 0) {
            message = "Background color did not match: Expected "
                    + String.format("#%06X", (0xFFFFFF & expectedColor))
                    + " was " + String.format("#%06X", (0xFFFFFF & actualColor));
        }
        description.appendText(message);
    }
}
