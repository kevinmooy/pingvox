package id.kmooy.sapatws;

final class Rules {
    static boolean allowed(boolean selected, boolean screenOn, boolean headsetRoute) {
        return selected && !screenOn && headsetRoute;
    }
    static boolean language(String code) { return "id".equalsIgnoreCase(code) || "in".equalsIgnoreCase(code); }
    static boolean messageNotification(boolean category, boolean messagingStyle) { return category || messagingStyle; }
    static boolean incoming(boolean callCategory, int type, boolean fullScreen) {
        return callCategory && (type == 1 || (type == -1 && fullScreen));
    }
    static String message(String sender, String body) {
        String content = clean(body, 360);
        if (content.isEmpty()) return null;
        String name = clean(sender, 90);
        return (name.isEmpty() ? "Pesan WhatsApp. " : "Pesan WhatsApp dari " + name + ". ") + content;
    }
    static String call(String sender) {
        String name = clean(sender, 90);
        return name.isEmpty() ? "Telepon masuk" : "Telepon masuk dari " + name;
    }
    static String format(String template, String sender, String body, boolean call) {
        String pattern = clean(template, 240);
        String name = clean(sender, 90), content = clean(body, 360);
        if (!call && content.isEmpty()) return null;
        if (pattern.isEmpty()) return call ? call(name) : message(name, content);
        java.util.regex.Matcher tokens = java.util.regex.Pattern.compile("\\{(nama|pesan)\\}").matcher(pattern);
        StringBuilder result = new StringBuilder();
        while (tokens.find()) {
            String value = "nama".equals(tokens.group(1)) ? (name.isEmpty() ? "tidak diketahui" : name) : (call ? "" : content);
            tokens.appendReplacement(result, java.util.regex.Matcher.quoteReplacement(value));
        }
        return tokens.appendTail(result).toString().trim();
    }
    static boolean excluded(String list, String... candidates) {
        if (list == null || list.trim().isEmpty()) return false;
        for (String entry : list.split("\\R")) {
            String target = entry.trim();
            if (target.isEmpty()) continue;
            for (String name : candidates) if (name != null && target.equalsIgnoreCase(name.trim())) return true;
        }
        return false;
    }
    private static String clean(String text, int limit) {
        if (text == null) return "";
        String value = text.replaceAll("[\\p{Cntrl}\\p{Cf}]+", " ").trim();
        return value.codePointCount(0, value.length()) > limit ? value.substring(0, value.offsetByCodePoints(0, limit)) : value;
    }
}
