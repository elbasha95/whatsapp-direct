import com.mohamed.whatsappdirect.PhoneNormalizer;

public class TestMain {
    static int passed = 0, failed = 0;

    static void expect(String cc, String phone, String expected) {
        PhoneNormalizer.Result r = PhoneNormalizer.normalize(cc, phone);
        String got = r.isOk() ? r.digits : "ERROR: " + r.error;
        if (expected.equals(got)) {
            passed++;
            System.out.println("PASS  cc=" + cc + " phone=" + phone + " -> " + got);
        } else {
            failed++;
            System.out.println("FAIL  cc=" + cc + " phone=" + phone
                    + " -> " + got + " (expected " + expected + ")");
        }
    }

    static void expectError(String cc, String phone) {
        PhoneNormalizer.Result r = PhoneNormalizer.normalize(cc, phone);
        if (!r.isOk()) {
            passed++;
            System.out.println("PASS(error) cc=" + cc + " phone=" + phone + " -> " + r.error);
        } else {
            failed++;
            System.out.println("FAIL(expected error) cc=" + cc + " phone=" + phone + " -> " + r.digits);
        }
    }

    public static void main(String[] args) {
        expect("+20", "01012345678", "201012345678");          // trunk 0 stripped
        expect("20", "1012345678", "201012345678");             // no trunk 0
        expect("+20", "٠١٠١٢٣٤٥٦٧٨", "201012345678");          // Arabic-Indic digits
        expect("+20", "۰۱۰۱۲۳۴۵۶۷۸", "201012345678");          // Eastern Arabic digits
        expect("+20", "+201012345678", "201012345678");         // full intl with +
        expect("+20", "00201012345678", "201012345678");        // full intl with 00
        expect("+20", "201012345678", "201012345678");          // full intl, no prefix
        expect("", "+201012345678", "201012345678");            // no cc needed
        expect("0020", "010 1234-5678", "201012345678");        // spaces/dashes, 00 cc
        expect("+20", "(010) 1234.5678", "201012345678");       // parens/dots
        expect("+966", "0551234567", "966551234567");           // Saudi
        expect("+1", "2025550123", "12025550123");              // US
        expect("+44", "07123456789", "447123456789");           // UK trunk 0

        expectError("", "01012345678");                          // missing country code
        expectError("+20", "");                                  // empty phone
        expectError("+20", "0123");                              // too short
        expectError("+20", "010123456789012345");                // too long
        expectError("+2000", "01012345678");                     // bad country code

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
