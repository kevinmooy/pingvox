package app.pingvox;

final class Rules {
    static boolean sourceEnabled(String pkg,boolean personal,boolean business) {
        return "com.whatsapp".equals(pkg) ? personal : "com.whatsapp.w4b".equals(pkg) && business;
    }
    static boolean outputAllowed(String mode, boolean phone, boolean bluetooth, boolean consent) {
        switch (mode) {
            case "phone": return phone && consent;
            case "bluetoothSpeaker": return bluetooth && consent;
            case "bluetooth": return bluetooth;
            default: return false;
        }
    }
    static final String SCREEN_OFF_ONLY="screenOffOnly";
    static boolean announcementAllowed(boolean screenOffOnly,boolean screenOn,boolean routeAllowed) {
        return routeAllowed && (!screenOffOnly || !screenOn);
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
    static String defaultTemplate(String lang,int kind) {
        switch(lang) {
            case "id": return kind==2 ? "Telepon masuk dari {name}" : kind==1
                ? "Pesan di grup {group name} dari {name}. {message}" : "Pesan WhatsApp dari {name}. {message}";
            case "ms": return kind==2 ? "Panggilan masuk daripada {name}" : kind==1
                ? "Mesej dalam kumpulan {group name} daripada {name}. {message}" : "Mesej WhatsApp daripada {name}. {message}";
            case "zh": return kind==2 ? "{name} 来电" : kind==1
                ? "{name} 在群组 {group name} 发来消息。{message}" : "{name} 发来 WhatsApp 消息。{message}";
            default: return kind==2 ? "Incoming call from {name}" : kind==1
                ? "Message in {group name} from {name}. {message}" : "WhatsApp message from {name}. {message}";
        }
    }
    static String insertTemplateToken(String value,int a,int b,String token) {
        if(a<0 || b<0) a=b=value.length();
        int start=Math.min(Math.min(a,b),value.length()), end=Math.min(Math.max(a,b),value.length());
        return value.substring(0,start)+token+value.substring(end);
    }
    static String groupTemplateKey(boolean business) { return business ? "businessGroupMessageTemplate" : "groupMessageTemplate"; }
    static String localizedGroup(String lang,String template,String sender,String body,String group) {
        return format(template,sender,body,false,lang,group);
    }
    static String templateKey(boolean business, boolean call) {
        return business ? (call ? "businessCallTemplate" : "businessMessageTemplate") : (call ? "callTemplate" : "messageTemplate");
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
    private static String format(String template, String sender, String body, boolean call, String lang) {
        return format(template,sender,body,call,lang,null);
    }
    private static String format(String template, String sender, String body, boolean call, String lang,String group) {
        String pattern = clean(template, 240);
        String name = clean(sender, 90), content = clean(body, 360);
        if (!call && content.isEmpty()) return null;
        if (pattern.isEmpty()) return call ? call(name) : message(name, content);
        java.util.regex.Matcher tokens = java.util.regex.Pattern.compile("\\{(nama|pesan|name|message|group name)\\}").matcher(pattern);
        StringBuilder result = new StringBuilder();
        while (tokens.find()) {
            boolean nameToken = "nama".equals(tokens.group(1)) || "name".equals(tokens.group(1));
            String unknown = "id".equals(lang) ? "tidak diketahui" : "ms".equals(lang) ? "tidak diketahui" : "zh".equals(lang) ? "未知" : "unknown";
            String value = "group name".equals(tokens.group(1)) ? (call ? "" : clean(group,240)) : nameToken ? (name.isEmpty() ? unknown : name) : (call ? "" : content);
            tokens.appendReplacement(result, java.util.regex.Matcher.quoteReplacement(value));
        }
        return tokens.appendTail(result).toString().trim();
    }
    static final String MUSIC_POLICY = "musicDuringAnnouncement";
    static String musicMode(String policy) {
        if ("pause".equals(policy)) return "pause";
        if ("duck".equals(policy) || "50".equals(policy) || "80".equals(policy)) return "duck";
        return "unchanged";
    }
    // Android's ICU regex does not support the JVM's inline Unicode-class flag (?U).
    private static final java.util.regex.Pattern MESSAGE_COUNT = java.util.regex.Pattern.compile(
        "(?i)(?:\\s*[:·•–—,]\\s*|\\s+|(?=\\(|\\[))" +
        "(?:\\(|\\[)?[0-9]+\\s*(?:new\\s+)?(?:messages?|pesan(?:\\s+baru)?|mesej(?:\\s+baharu)?|条(?:新)?消息)" +
        "(?:\\)|\\])?$");

    private static String chatTitle(String title) {
        String name=clean(title,240).replaceAll("[\\s\\p{Z}]+"," ").trim();
        return MESSAGE_COUNT.matcher(name).replaceFirst("").stripTrailing();
    }
    static String normalizedChats(String list) {
        java.util.Map<String,String> names=new java.util.LinkedHashMap<>();
        if(list!=null) for(String item:list.split("\\R")) {
            String name=chatTitle(item);
            if(!name.isBlank()) names.putIfAbsent(name.toLowerCase(java.util.Locale.ROOT),name);
        }
        return String.join("\n",names.values());
    }
    static String chatName(String conversation, String title) {
        String name = chatTitle(conversation);
        if (name.isEmpty()) name = chatTitle(title);
        return name.isEmpty() ? null : name;
    }
    static String toggleChat(String list, String name, boolean include) {
        java.util.List<String> entries = new java.util.ArrayList<>();
        for (String entry : list.split("\\R")) if (!entry.isBlank() && !excluded(entry,name)) entries.add(entry.trim());
        if (include && name != null && !name.isBlank()) entries.add(name.trim());
        return String.join("\n",entries);
    }
    static boolean excluded(String list, String... candidates) {
        if (list == null || list.trim().isEmpty()) return false;
        for (String entry : list.split("\\R")) {
            String target = chatTitle(entry);
            if (target.isEmpty()) continue;
            for (String name : candidates) if (name != null && target.equalsIgnoreCase(chatTitle(name))) return true;
        }
        return false;
    }
    private static String clean(String text, int limit) {
        if (text == null) return "";
        String value = text.replaceAll("[\\p{Cntrl}\\p{Cf}]+", " ").trim();
        return value.codePointCount(0, value.length()) > limit ? value.substring(0, value.offsetByCodePoints(0, limit)) : value;
    }
}
