package com.example.randomteleport;

import net.minecraft.network.chat.Component;

/**
 * Turns config message strings into chat {@link Component}s: applies {@code &}
 * color codes (with {@code &&} for a literal ampersand) and substitutes
 * {@code {placeholder}} tokens.
 */
public final class RtpMessages {

    private RtpMessages() {
    }

    public static boolean isBlank(String raw) {
        return raw == null || raw.trim().isEmpty();
    }

    /** Format a message, replacing pairs of (name, value) placeholders and applying colors. */
    public static Component format(String raw, String... replacements) {
        String out = raw == null ? "" : raw;
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            out = out.replace("{" + replacements[i] + "}", replacements[i + 1]);
        }
        return Component.literal(colorize(out));
    }

    /** Convert {@code &x} codes to section-sign codes; {@code &&} yields a literal {@code &}. */
    public static String colorize(String input) {
        if (input == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '&' && i + 1 < input.length()) {
                char next = input.charAt(i + 1);
                if (next == '&') {
                    sb.append('&');
                    i++;
                    continue;
                }
                if (isColorCode(next)) {
                    sb.append('\u00a7').append(next);
                    i++;
                    continue;
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static boolean isColorCode(char c) {
        char lower = Character.toLowerCase(c);
        return (lower >= '0' && lower <= '9')
                || (lower >= 'a' && lower <= 'f')
                || (lower >= 'k' && lower <= 'o')
                || lower == 'r';
    }
}
