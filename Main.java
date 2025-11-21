import java.io.*;
import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;

public class Main {

    public static void main(String[] args) throws Exception {

        String raw = Files.readString(Paths.get("input1.json"));
        Map<String, Object> json = readObject(raw);

        int k = Integer.parseInt(json.get("k").toString());

        List<Map<String, Object>> values =
            (List<Map<String, Object>>) json.get("values");

        BigInteger total = BigInteger.ZERO;

        for (Map<String, Object> node : values) {
            int base = Integer.parseInt(node.get("base").toString());
            String val = node.get("value").toString();

            BigInteger decoded = new BigInteger(val, base);
            total = total.add(decoded);
        }

        BigInteger C = total.subtract(BigInteger.valueOf(k));
        System.out.println("C = " + C);
    }

    // ---------------- JSON PARSER ----------------

    private static Map<String, Object> readObject(String text) {
        text = text.trim();
        if (text.startsWith("{")) text = text.substring(1);
        if (text.endsWith("}")) text = text.substring(0, text.length() - 1);

        Map<String, Object> out = new LinkedHashMap<>();
        String currentKey = null;
        StringBuilder buf = new StringBuilder();
        boolean quote = false;
        int depthObj = 0, depthArr = 0;

        for (char ch : text.toCharArray()) {
            if (ch == '"') quote = !quote;

            if (!quote) {
                if (ch == '{') depthObj++;
                if (ch == '}') depthObj--;
                if (ch == '[') depthArr++;
                if (ch == ']') depthArr--;
            }

            if (!quote && depthObj == 0 && depthArr == 0 && ch == ':') {
                currentKey = buf.toString().replace("\"", "").trim();
                buf.setLength(0);
                continue;
            }

            if (!quote && depthObj == 0 && depthArr == 0 && ch == ',') {
                out.put(currentKey, parseValue(buf.toString().trim()));
                buf.setLength(0);
                currentKey = null;
                continue;
            }

            buf.append(ch);
        }

        if (buf.length() > 0 && currentKey != null) {
            out.put(currentKey, parseValue(buf.toString().trim()));
        }

        return out;
    }

    private static Object parseValue(String s) {
        s = s.trim();
        if (s.startsWith("{")) return readObject(s);
        if (s.startsWith("[")) return readArray(s);
        if (s.startsWith("\"") && s.endsWith("\""))
            return s.substring(1, s.length() - 1);
        return s;
    }

    private static List<Map<String, Object>> readArray(String text) {
        text = text.trim();
        text = text.substring(1, text.length() - 1).trim();

        List<Map<String, Object>> list = new ArrayList<>();
        StringBuilder buf = new StringBuilder();
        int depthObj = 0, depthArr = 0;
        boolean quote = false;

        for (char ch : text.toCharArray()) {
            if (ch == '"') quote = !quote;

            if (!quote) {
                if (ch == '{') depthObj++;
                if (ch == '}') depthObj--;
                if (ch == '[') depthArr++;
                if (ch == ']') depthArr--;
            }

            if (!quote && depthObj == 0 && depthArr == 0 && ch == ',') {
                list.add(readObject(buf.toString().trim()));
                buf.setLength(0);
                continue;
            }

            buf.append(ch);
        }

        if (buf.length() > 0) {
            list.add(readObject(buf.toString().trim()));
        }

        return list;
    }
}
