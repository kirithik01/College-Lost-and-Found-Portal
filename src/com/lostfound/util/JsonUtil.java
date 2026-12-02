package com.lostfound.util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Tiny hand-written JSON utility for simple request parsing and JSON responses.
 */
public final class JsonUtil {
    private JsonUtil() {
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case '"':
                    sb.append("\\\"");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (ch < 32) {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
                    break;
            }
        }
        return sb.toString();
    }

    public static String quote(String value) {
        if (value == null) {
            return "null";
        }
        return "\"" + escape(value) + "\"";
    }

    public static String errorJson(String message) {
        return "{\"error\":" + quote(message) + "}";
    }

    public static String messageJson(String message) {
        return "{\"message\":" + quote(message) + "}";
    }

    public static String arrayJson(List<String> jsonObjects) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < jsonObjects.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(jsonObjects.get(i));
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Parses a flat JSON object {"key":"value", ...} into a string map.
     */
    public static Map<String, String> parseObject(String json) {
        Map<String, String> result = new LinkedHashMap<>();
        if (json == null) {
            return result;
        }
        String trimmed = json.trim();
        if (trimmed.isEmpty() || trimmed.equals("{}")) {
            return result;
        }
        int i = 0;
        int n = trimmed.length();
        if (trimmed.charAt(i) == '{') {
            i++;
        }
        while (i < n) {
            i = skipWhitespaceAndCommas(trimmed, i);
            if (i >= n || trimmed.charAt(i) == '}') {
                break;
            }
            if (trimmed.charAt(i) != '"') {
                i++;
                continue;
            }
            int[] nextIndex = new int[1];
            String key = readJsonString(trimmed, i, nextIndex);
            i = skipWhitespace(trimmed, nextIndex[0]);
            if (i < n && trimmed.charAt(i) == ':') {
                i++;
            }
            i = skipWhitespace(trimmed, i);
            if (i >= n) {
                break;
            }
            String value;
            if (trimmed.charAt(i) == '"') {
                value = readJsonString(trimmed, i, nextIndex);
                i = nextIndex[0];
            } else {
                int start = i;
                while (i < n && trimmed.charAt(i) != ',' && trimmed.charAt(i) != '}') {
                    i++;
                }
                String raw = trimmed.substring(start, i).trim();
                value = "null".equals(raw) ? "" : raw;
            }
            result.put(key, value);
        }
        return result;
    }

    private static int skipWhitespace(String s, int idx) {
        while (idx < s.length() && Character.isWhitespace(s.charAt(idx))) {
            idx++;
        }
        return idx;
    }

    private static int skipWhitespaceAndCommas(String s, int idx) {
        while (idx < s.length()) {
            char c = s.charAt(idx);
            if (Character.isWhitespace(c) || c == ',') {
                idx++;
            } else {
                break;
            }
        }
        return idx;
    }

    private static String readJsonString(String s, int startQuoteIdx, int[] nextIndexOut) {
        StringBuilder sb = new StringBuilder();
        int i = startQuoteIdx + 1;
        int n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < n) {
                char next = s.charAt(i + 1);
                switch (next) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    default: sb.append(next); break;
                }
                i += 2;
            } else if (c == '"') {
                i++;
                break;
            } else {
                sb.append(c);
                i++;
            }
        }
        nextIndexOut[0] = i;
        return sb.toString();
    }
}
