package smartloc.truckphone.toolsForInstrTests.instrTestUtils;

import android.view.View;
import android.widget.TextView;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.jetbrains.annotations.NotNull;

import androidx.annotation.ColorRes;
import androidx.test.espresso.matcher.BoundedMatcher;

/**
 * source:
 * https://gist.github.com/Aracem/a596c40f9750f02f4e606dad170925e7
 */
public class ColorMatcherText extends BoundedMatcher<View, TextView> {

    final int expectedResourceId;

    public static Matcher<View> withTextColor(@ColorRes int textColor) {
        return new ColorMatcherText(textColor);
    }

    // =============================================================================================
    private ColorMatcherText(final int colorId) {
        super(TextView.class);
        this.expectedResourceId  = colorId;
    }

    @Override
    public boolean matchesSafely(@NotNull final TextView textView) {
        int color = textView.getResources().getColor(expectedResourceId);
        return color == textView.getCurrentTextColor();
    }

    @Override
    public void describeMismatch(Object item, Description mismatchDescription) {
        mismatchDescription.appendText("TextView withSimple text color: " +
                ((TextView) item).getCurrentTextColor() + ", expected: ");
    }

    @Override
    public void describeTo(Description description) {
        description.appendText("withSimple text color ");
    }
}
