package com.hibernate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Minimal zero-dependency JSON serializer & flat-object parser for HrmsServer.
 */
public final class JsonUtil {

    private JsonUtil() {
    }

    public static String escape(String value) {
        if (value == null) return "";
        StringBuilder sb = new StringBuilder(value.length() + 12);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String toJson(Employee e) {
        return "{"
                + "\"eno\":\"" + escape(e.getEno()) + "\","
                + "\"firstName\":\"" + escape(e.getFirstName()) + "\","
                + "\"lastName\":\"" + escape(e.getLastName()) + "\","
                + "\"role\":\"" + escape(e.getRole()) + "\","
                + "\"department\":\"" + escape(e.getDepartment()) + "\","
                + "\"status\":\"" + escape(e.getStatus()) + "\","
                + "\"age\":" + e.getAge() + ","
                + "\"phone\":\"" + escape(e.getPhone()) + "\","
                + "\"aadhaar\":\"" + e.getAadhaar() + "\","
                + "\"pan\":\"" + escape(e.getPan()) + "\","
                + "\"designation\":\"" + escape(e.getDesignation()) + "\","
                + "\"email\":\"" + escape(e.getEmail()) + "\","
                + "\"workEmail\":\"" + escape(e.getWorkEmail()) + "\","
                + "\"bloodGroup\":\"" + escape(e.getBloodGroup()) + "\","
                + "\"dob\":\"" + escape(e.getDOB()) + "\","
                + "\"gender\":\"" + escape(e.getGender()) + "\","
                + "\"salary\":" + e.getSalary() + ","
                + "\"address\":\"" + escape(e.getAddress()) + "\""
                + "}";
    }

    public static String toJsonList(List<Employee> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(toJson(list.get(i)));
        }
        sb.append(']');
        return sb.toString();
    }

    public static String error(String message) {
        return "{\"success\":false,\"error\":\"" + escape(message) + "\"}";
    }

    /**
     * Parses a flat JSON object (string/number/boolean/null values) into a Map.
     */
    public static Map<String, String> parseObject(String raw) {
        Map<String, String> result = new LinkedHashMap<>();
        if (raw == null) return result;
        String s = raw.trim();
        if (s.startsWith("{")) s = s.substring(1);
        if (s.endsWith("}")) s = s.substring(0, s.length() - 1);

        int i = 0;
        int n = s.length();
        while (i < n) {
            i = skipWhitespace(s, i);
            if (i >= n) break;
            if (s.charAt(i) != '"') {
                i++;
                continue;
            }
            String[] keyRes = readString(s, i);
            String key = keyRes[0];
            i = skipWhitespace(s, Integer.parseInt(keyRes[1]));
            if (i >= n || s.charAt(i) != ':') break;
            i = skipWhitespace(s, i + 1);
            if (i >= n) break;

            String value;
            if (s.charAt(i) == '"') {
                String[] valRes = readString(s, i);
                value = valRes[0];
                i = Integer.parseInt(valRes[1]);
            } else {
                int start = i;
                while (i < n && s.charAt(i) != ',') i++;
                value = s.substring(start, i).trim();
                if ("null".equals(value)) value = "";
            }
            result.put(key, value);
            i = skipWhitespace(s, i);
            if (i < n && s.charAt(i) == ',') i++;
        }
        return result;
    }

    private static int skipWhitespace(String s, int i) {
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
        return i;
    }

    private static String[] readString(String s, int startQuote) {
        StringBuilder sb = new StringBuilder();
        int i = startQuote + 1;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(i + 1);
                switch (next) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        if (i + 5 < s.length()) {
                            String hex = s.substring(i + 2, i + 6);
                            sb.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                        }
                        break;
                    default: sb.append(next);
                }
                i += 2;
            } else if (c == '"') {
                return new String[]{sb.toString(), String.valueOf(i + 1)};
            } else {
                sb.append(c);
                i++;
            }
        }
        return new String[]{sb.toString(), String.valueOf(i)};
    }
}
