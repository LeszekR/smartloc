package smartloc.testInstrImplementations;

import android.content.res.Resources;
import android.view.View;
import android.widget.Button;

import org.hamcrest.Description;
import org.hamcrest.Matcher;

import androidx.core.content.res.ResourcesCompat;
import androidx.test.espresso.matcher.BoundedMatcher;

/**
 * source:
 * https://stackoverflow.com/questions/28742495/testing-background-color-espresso-android
 */
public class ColorMatcherText extends BoundedMatcher<View, View> {

    int actualColor;
    int expectedColor;
    String message;
    final int expectedResourceId;

    public static Matcher<View> matchesTextColor(final int colorId) {
        return new ColorMatcherText(colorId);
    }

    private ColorMatcherText(final int colorId) {
        super(View.class);
        this.expectedResourceId = colorId;
    }

    @Override
    protected boolean matchesSafely(View view) {
        if (!(view instanceof Button))
            throw new RuntimeException("Matching text-color for views other than Button not implemented yet - IMPLEMENT it");

        Button button = (Button) view;

        if (button.getText() == null) {
            message = button.getId() + " does not have text";
            return false;
        }
        Resources resources = view.getContext().getResources();
        expectedColor = ResourcesCompat.getColor(resources, expectedResourceId, null);

        try {
            return expectedColor == button.getTextColors().getDefaultColor();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public void describeTo(Description description) {
        if (actualColor != 0) {
            message = "Text color did not match: Expected "
                    + String.format("#%06X", (0xFFFFFF & expectedColor))
                    + " was " + String.format("#%06X", (0xFFFFFF & actualColor));
        }
        description.appendText(message);
    }
}
