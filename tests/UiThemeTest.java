package app.pingvox;

public final class UiThemeTest {
    public static void main(String[] args) {
        checkPalette(UiTheme.LIGHT);
        checkPalette(UiTheme.DARK);
        require(luminance(UiTheme.DARK.BACKGROUND)<0.04,"Dark mode needs a dark canvas");
        require(luminance(UiTheme.LIGHT.BACKGROUND)>0.8,"Light mode needs a light canvas");
        require(!UiTheme.dark(null) && !UiTheme.dark("system"),"Unset or legacy preferences should start light");
        require(UiTheme.dark("dark") && !UiTheme.dark("light"),"The switch must control dark mode");
        for (String lang : InterfaceText.CODES) {
            require(!UiTheme.setupTitle(lang, false, true).equals(UiTheme.setupTitle(lang, true, true)), "Missing permission must not look configured");
            require(!UiTheme.setupTitle(lang, true, false).equals(UiTheme.setupTitle(lang, true, true)), "Missing audio selection must not look configured");
        }
        require(VoiceDemo.script("en","","","","Sample text",false).contains("Andi"), "Blank sender needs the sample name");
        require(VoiceDemo.script("en","","Andi","","Sample text",false).contains("Sample text"), "Blank message needs the sample text");
        require(VoiceDemo.script("en","","Andi","Private demo text","Sample text",true).equals(Rules.localized("en","","Andi",null,true)), "Call preview must not read the message");
        require(VoiceDemo.script("en","{name}: {message}","Andi","Hello","Sample text",false).equals("Andi: Hello"), "Preview must honor the selected template");
        System.out.println("PingVox UI: 42 theme, contrast, setup and voice preview checks passed");
    }
    private static void checkPalette(UiTheme p) {
        require((p.ACCENT & 255)>((p.ACCENT>>8)&255),"Accent must be blue");
        contrast(p.TEXT,p.BACKGROUND,4.5);
        contrast(p.TEXT,p.CARD,4.5);
        contrast(p.MUTED,p.CARD,4.5);
        contrast(p.TEXT,p.ACCENT,4.5);
        contrast(p.MUTED,p.ACCENT,4.5);
        contrast(p.TEXT,p.HERO_END,4.5);
        contrast(p.MUTED,p.HERO_END,4.5);
        contrast(p.READY,p.ACCENT,4.5);
        contrast(p.WARNING,p.ACCENT,4.5);
        contrast(p.ON_ACTION,p.ACTION,4.5);
        contrast(p.FIELD_BORDER,p.FIELD,3);
        contrast(p.BORDER,p.CARD,3);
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
