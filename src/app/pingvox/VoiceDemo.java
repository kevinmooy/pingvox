package app.pingvox;

final class VoiceDemo {
    private VoiceDemo() {}

    static String script(String language, String template, String sender, String message, String sample, boolean call) {
        return Rules.localized(language,template,sender.isBlank() ? "Andi" : sender,
            call ? null : (message.isBlank() ? sample : message),call);
    }
}
