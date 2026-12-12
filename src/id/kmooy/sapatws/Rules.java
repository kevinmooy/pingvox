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
    static String localized(String lang, String template, String sender, String body, boolean call) {
        String name = clean(sender,90);
        if (clean(template,240).isEmpty() && !"id".equals(lang)) {
            switch (lang) {
                case "ms": template = call ? (name.isEmpty() ? "Panggilan masuk" : "Panggilan masuk daripada {name}") : (name.isEmpty() ? "Mesej WhatsApp. {message}" : "Mesej WhatsApp daripada {name}. {message}"); break;
                case "zh": template = call ? (name.isEmpty() ? "有来电" : "{name} 来电") : (name.isEmpty() ? "WhatsApp 消息。{message}" : "{name} 发来 WhatsApp 消息。{message}"); break;
                default: template = call ? (name.isEmpty() ? "Incoming call" : "Incoming call from {name}") : (name.isEmpty() ? "WhatsApp message. {message}" : "WhatsApp message from {name}. {message}");
            }
        }
        return format(template, sender, body, call, lang);
    }
    static String format(String template, String sender, String body, boolean call) {
        return format(template, sender, body, call, "id");
    }
    private static String format(String template, String sender, String body, boolean call, String lang) {
        String pattern = clean(template, 240);
        String name = clean(sender, 90), content = clean(body, 360);
        if (!call && content.isEmpty()) return null;
        if (pattern.isEmpty()) return call ? call(name) : message(name, content);
        java.util.regex.Matcher tokens = java.util.regex.Pattern.compile("\\{(nama|pesan|name|message)\\}").matcher(pattern);
        StringBuilder result = new StringBuilder();
        while (tokens.find()) {
            boolean nameToken = "nama".equals(tokens.group(1)) || "name".equals(tokens.group(1));
            String unknown = "id".equals(lang) ? "tidak diketahui" : "ms".equals(lang) ? "tidak diketahui" : "zh".equals(lang) ? "未知" : "unknown";
            String value = nameToken ? (name.isEmpty() ? unknown : name) : (call ? "" : content);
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
