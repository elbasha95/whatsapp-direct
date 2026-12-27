package com.mohamed.whatsappdirect;

/**
 * Pure-Java phone number normalization so it can be unit-tested on a desktop JVM.
 * Produces the digits-only international form required by https://wa.me/<digits>.
 */
public final class PhoneNormalizer {

    public static final class Result {
        public final String digits; // null when error != null
        public final String error;  // Arabic message, null on success

        private Result(String digits, String error) {
            this.digits = digits;
            this.error = error;
        }

        static Result ok(String digits) { return new Result(digits, null); }
        static Result err(String error) { return new Result(null, error); }
        public boolean isOk() { return error == null; }
    }

    private PhoneNormalizer() {}

    /** Arabic-Indic (٠-٩), Eastern Arabic (۰-۹) and full-width digits -> ASCII. */
    static String toAsciiDigits(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '٠' && c <= '٩') c = (char) ('0' + (c - '٠'));
            else if (c >= '۰' && c <= '۹') c = (char) ('0' + (c - '۰'));
            else if (c >= '０' && c <= '９') c = (char) ('0' + (c - '０'));
            b.append(c);
        }
        return b.toString();
    }

    /** Keep digits and a leading '+', drop spaces/dashes/parentheses/dots. */
    private static String clean(String s) {
        s = toAsciiDigits(s).trim();
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') b.append(c);
            else if (c == '+' && b.length() == 0) b.append(c);
            // everything else (space, -, (, ), ., ...) is ignored
        }
        return b.toString();
    }

    private static String digitsOnly(String s) {
        String c = clean(s);
        return c.startsWith("+") ? c.substring(1) : c;
    }

    /**
     * @param countryCodeInput e.g. "+20", "20" or "0020" (may be empty if the
     *                         phone field already holds a full international number)
     * @param phoneInput       local or international number, in any digit script
     */
    public static Result normalize(String countryCodeInput, String phoneInput) {
        String phoneClean = clean(phoneInput);
        if (phoneClean.isEmpty() || phoneClean.equals("+")) {
            return Result.err("من فضلك اكتب رقم الهاتف أولاً.");
        }

        String cc = digitsOnly(countryCodeInput);
        if (cc.startsWith("00")) cc = cc.substring(2);

        String international;
        if (phoneClean.startsWith("+")) {
            international = phoneClean.substring(1);
        } else if (phoneClean.startsWith("00")) {
            international = phoneClean.substring(2);
        } else {
            if (cc.isEmpty()) {
                return Result.err("من فضلك اكتب كود الدولة، مثل +20 لمصر.");
            }
            if (cc.length() > 3 || cc.startsWith("0")) {
                return Result.err("كود الدولة غير صحيح، اكتبه مثل +20 لمصر.");
            }
            String local = phoneClean;
            // User typed the full international number in the phone field
            // (e.g. 201012345678 while the country code is also +20):
            // don't prepend the code a second time.
            if (local.startsWith(cc)
                    && local.length() >= cc.length() + 9
                    && local.length() >= 11) {
                international = local;
            } else {
                // Strip a single trunk 0: 010... with +20 -> 20 + 10...
                if (local.startsWith("0")) local = local.substring(1);
                international = cc + local;
            }
        }

        if (international.length() < 8) {
            return Result.err("رقم الهاتف قصير جداً، تأكد من الرقم وكود الدولة.");
        }
        if (international.length() > 15) {
            return Result.err("رقم الهاتف طويل جداً، تأكد من الرقم وكود الدولة.");
        }
        if (international.startsWith("0")) {
            return Result.err("رقم الهاتف غير صحيح، تأكد من كود الدولة والرقم.");
        }
        return Result.ok(international);
    }
}
