package com.telxira.smsportal.pricing.core.usecase.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.telxira.smsportal.meta.core.util.CheckPhoneNumberBlock.isNumberBlocked;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CheckPhoneNumberBlockTest {

    @Test
    void shouldCheckCanadaAndUSANumberValid() {
        List<String> usaNumbers = List.of("+12123407819", "+13105294872", "+13105294872",
                "+15126039275", "+13057348195", "+18089213704");

        List<String> canadaNumbers = List.of("+14165551234", "+14163246791", "+16047385104",
                "+14036792815", "+19024317283", "+15147263801");

        usaNumbers.forEach(number -> assertFalse(isNumberBlocked(number)));
        canadaNumbers.forEach(number -> assertFalse(isNumberBlocked(number)));
    }

    @Test
    void shouldCheckUnitedStatesNumbersWithoutCanadaAndUSA() {
        List<String> notUSAAndCanadaNumbers = List.of(
                // American Samoa
                "+16842771903", "+16843218560", "+16844567291", "+16846120837", "+16847806194",
                // Anguilla
                "+12642319075", "+12643467281", "+12644802139", "+12645786042", "+12647931256",
                // Antigua and Barbuda
                "+12682765913", "+12683492071", "+12684513982", "+12686092814", "+12687871425",
                // Bahamas
                "+12423045871", "+12424372105", "+12426019023", "+12427365294", "+12429254186",
                // Barbados
                "+12462134590", "+12463786124", "+12464592018", "+12465207849", "+12467091632",
                // Bermuda
                "+14412368094", "+14413146729", "+14415071248", "+14416753012", "+14419824163",
                // British Virgin Islands
                "+12842359170", "+12843786045", "+12845607391", "+12846102843", "+12847991238",
                // Cayman Islands
                "+13452870963", "+13453672914", "+13454526017", "+13456793842", "+13457941058",
                // Dominica
                "+17672453018", "+17673928174", "+17674762093", "+17676105847", "+17677351920",
                // Dominican Republic
                "+18092345801", "+18097462910", "+18293019625", "+18296901742", "+18495280046",
                // Grenada
                "+14732365912", "+14733792107", "+14735087243", "+14736401938", "+14737916054",
                // Guam
                "+16712864719", "+16713495072", "+16715638924", "+16717093128", "+16719806415",
                // Jamaica
                "+18762376948", "+18763491206", "+16584208731", "+16585559162", "+18767092734",
                // Montserrat
                "+16642347150", "+16643076195", "+16645281943", "+16646704831", "+16647923164",
                // Northern Mariana Islands (CNMI)
                "+16702435917", "+16703756208", "+16705043190", "+16707891246", "+16709124602",
                // Puerto Rico
                "+17872356049", "+17874901275", "+19392086173", "+19394571902", "+17877610938",
                // Saint Kitts and Nevis
                "+18692735102", "+18693069281", "+18694517920", "+18696942157", "+18698073642",
                // Saint Lucia
                "+17582349761", "+17583412085", "+17585076432", "+17586913402", "+17587745019",
                // Saint Vincent and the Grenadines
                "+17842356972", "+17843405128", "+17845162904", "+17846037418", "+17847962031",
                // Sint Maarten
                "+17212371950", "+17213766093", "+17215049782", "+17216712804", "+17217964301",
                // Trinidad and Tobago
                "+18682325917", "+18683772045", "+18685098362", "+18686279410", "+18687961534",
                // Turks and Caicos Islands
                "+16492356709", "+16494075286", "+16495293194", "+16496782043", "+16497904152",
                // U.S. Virgin Islands
                "+13402346157", "+13404812039", "+13405967142", "+13407209654", "+13408391203"
        );

        notUSAAndCanadaNumbers.forEach(number -> assertTrue(isNumberBlocked(number)));
    }

    @Test
    void shouldNotBlockNumberAnotherCountry() {
        String phone = "+4809213704";
        assertFalse(isNumberBlocked(phone));
    }

}
