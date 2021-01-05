package smartloc.unitTestTools;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;

public final class TestUtils {

    // THIS DOES NOT WORK - TESTED ON CONFIG - field.value remains unchanged
    // How to update final and static final fields
    // source:
    // http://java-performance.info/updating-final-and-static-final-fields/
    public static <T, U> void setFinalLong(@NotNull T object, @NotNull String fieldName, U value) {
        try {
            final Field field = object.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            if (!field.isAccessible())
                throw new RuntimeException(field.getName() + " => not accessible");

//            //'modifiers' - it is a field of a class called 'Field'. Make it accessible and remove
//            //'final' modifier for our 'CONSTANT' field
//            Field modifiersField = Field.class.getDeclaredField("modifiers");
//            modifiersField.setAccessible(true);
//            modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
//
//            if (Modifier.isFinal(field.getModifiers()))
//                throw new RuntimeException(field.getName() + " => still final");

            Object oldValue = null, newValue = null;
            if (value instanceof Long) {
                oldValue = field.getLong(object);
                field.setLong(object, (Long) value);
                newValue = field.getLong(object);
            }

            System.out.println(String.format(
                    "Class: %s, oldValue: %d, newValue: %d",
                    object.getClass().getSimpleName(), oldValue, newValue));

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (RuntimeException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

}
