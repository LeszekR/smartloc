package smartloc.truckPhone.utils;

import java.util.HashMap;
import java.util.Map;


//==================================================================================================
public final class CountryCodes {

    private Map<String, String> phoneNumbers;

    private CountryCodes() {
        phoneNumbers = new HashMap<>();

        phoneNumbers.put("AD", "+376");
        phoneNumbers.put("AL", "+355");
        phoneNumbers.put("AM", "+374");
        phoneNumbers.put("AT", "+43");
        phoneNumbers.put("AZ", "+994");
        phoneNumbers.put("BA", "+387");
        phoneNumbers.put("BE", "+32");
        phoneNumbers.put("BG", "+359");
        phoneNumbers.put("BY", "+375");
        phoneNumbers.put("CH", "+41");
        phoneNumbers.put("CY", "+357");
        phoneNumbers.put("CZ", "+420");
        phoneNumbers.put("DE", "+49");
        phoneNumbers.put("DK", "+45");
        phoneNumbers.put("EE", "+372");
        phoneNumbers.put("EL", "+30");
        phoneNumbers.put("ES", "+34");
        phoneNumbers.put("FI", "+358");
        phoneNumbers.put("FR", "+33");
        phoneNumbers.put("GE", "+995");
        phoneNumbers.put("HR", "+385");
        phoneNumbers.put("HU", "+36");
        phoneNumbers.put("IE", "+44");
        phoneNumbers.put("IS", "+354");
        phoneNumbers.put("IT", "+39");
        phoneNumbers.put("KZ", "+7");
        phoneNumbers.put("LI", "+423");
        phoneNumbers.put("LT", "+370");
        phoneNumbers.put("LU", "+352");
        phoneNumbers.put("LV", "+371");
        phoneNumbers.put("MC", "+377");
        phoneNumbers.put("MD", "+373");
        phoneNumbers.put("ME", "+382");
        phoneNumbers.put("MK", "+389");
        phoneNumbers.put("MT", "+356");
        phoneNumbers.put("NL", "+31");
        phoneNumbers.put("NO", "+47");
        phoneNumbers.put("PL", "+48");
        phoneNumbers.put("PT", "+351");
        phoneNumbers.put("RO", "+40");
        phoneNumbers.put("RS", "+381");
        phoneNumbers.put("RU", "+7");
        phoneNumbers.put("SE", "+46");
        phoneNumbers.put("SI", "+386");
        phoneNumbers.put("SK", "+421");
        phoneNumbers.put("SM", "+378");
        phoneNumbers.put("TR", "+90");
        phoneNumbers.put("UA", "+380");
        phoneNumbers.put("UK", "+44");
        phoneNumbers.put("XK", "+383");
    }

    //----------------------------------------------------------------------------------------------
    public static CountryCodes getInstance() {
        return Holder.INSTANCE;
    }

    //----------------------------------------------------------------------------------------------
    public String getPhoneNumber(String countryCode) {
        return phoneNumbers.get(countryCode);
    }

    // PRIVATE
    //==============================================================================================
    private static class Holder {
        private static final CountryCodes INSTANCE = new CountryCodes();
    }
}
