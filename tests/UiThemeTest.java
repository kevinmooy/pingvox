package app.pingvox;

public final class UiThemeTest {
    public static void main(String[] args) {
        contrast(UiTheme.TEXT, UiTheme.CARD, 4.5);
        contrast(UiTheme.MUTED, UiTheme.CARD, 4.5);
        contrast(UiTheme.INK, UiTheme.ACCENT, 4.5);
        contrast(UiTheme.TEXT, UiTheme.HERO_START, 4.5);
        contrast(UiTheme.TEXT, UiTheme.HERO_END, 4.5);
        contrast(UiTheme.MUTED, UiTheme.HERO_START, 4.5);
        contrast(UiTheme.MUTED, UiTheme.HERO_END, 4.5);
        contrast(UiTheme.READY, UiTheme.HERO_START, 4.5);
        contrast(UiTheme.WARNING, UiTheme.HERO_START, 4.5);
        contrast(UiTheme.FIELD_BORDER, UiTheme.CARD, 3);
        for (String lang : InterfaceText.CODES) {
            require(!UiTheme.setupTitle(lang, false, true).equals(UiTheme.setupTitle(lang, true, true)), "Missing permission must not look configured");
            require(!UiTheme.setupTitle(lang, true, false).equals(UiTheme.setupTitle(lang, true, true)), "Missing audio selection must not look configured");
        }
        require(VoiceDemo.script("en","","","","Sample text",false).contains("Andi"), "Blank sender needs the sample name");
        require(VoiceDemo.script("en","","Andi","","Sample text",false).contains("Sample text"), "Blank message needs the sample text");
        require(VoiceDemo.script("en","","Andi","Private demo text","Sample text",true).equals(Rules.localized("en","","Andi",null,true)), "Call preview must not read the message");
        require(VoiceDemo.script("en","{name}: {message}","Andi","Hello","Sample text",false).equals("Andi: Hello"), "Preview must honor the selected template");
        System.out.println("PingVox UI: 22 contrast, setup and voice preview checks passed");
    }
    private static void contrast(int a, int b, double min) {
        double l = luminance(a), r = luminance(b);
        require((Math.max(l,r)+0.05)/(Math.min(l,r)+0.05) >= min, "Insufficient contrast: " + Integer.toHexString(a) + " / " + Integer.toHexString(b));
    }
    private static double luminance(int c) {
        return 0.2126*linear(c>>16) + 0.7152*linear(c>>8) + 0.0722*linear(c);
    }
    private static double linear(int c) {
        double n=(c&255)/255.0;
        return n<=0.04045 ? n/12.92 : Math.pow((n+0.055)/1.055, 2.4);
    }
    private static void require(boolean ok,String message) { if(!ok) throw new AssertionError(message); }
}
