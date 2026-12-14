package app.pingvox;

public final class UiTheme {
    static final UiTheme LIGHT=new UiTheme(0xfff1f5fb,0xfffcfdff,0xffeaf1fa,
        0xff101c2e,0xff3d4c63,0xffabd9ff,0xff102641,0xfff7fbff,0xff263d5b,0xff607794,
        0xffd9edff,0xff145080,0xff593208,0xff122745);
    static final UiTheme DARK=new UiTheme(0xff0e1522,0xff172234,0xff202f47,
        0xfff1f6ff,0xffbccbe0,0xff224f7c,0xffa9d7ff,0xff10243a,0xff778faf,0xff8298b5,
        0xff213954,0xffd7efff,0xffffdbab,0xff03070d);
    final int BACKGROUND,CARD,FIELD,TEXT,MUTED,ACCENT,ACTION,ON_ACTION,BORDER,FIELD_BORDER,HERO_END,READY,WARNING,SHADOW;
    private UiTheme(int background,int card,int field,int text,int muted,int accent,int action,int onAction,
                    int border,int fieldBorder,int heroEnd,int ready,int warning,int shadow) {
        BACKGROUND=background; CARD=card; FIELD=field; TEXT=text; MUTED=muted; ACCENT=accent;
        ACTION=action; ON_ACTION=onAction; BORDER=border; FIELD_BORDER=fieldBorder; HERO_END=heroEnd;
        READY=ready; WARNING=warning; SHADOW=shadow;
    }
    static boolean dark(String preference) {
        return "dark".equals(preference);
    }

    static String setupTitle(String lang, boolean access, boolean output) {
        if (!access) return InterfaceText.text(lang,"Aktifkan akses notifikasi","Enable notification access","Benarkan akses pemberitahuan","开启通知访问权限");
        if (!output) return InterfaceText.text(lang,"Pilih output audio","Choose audio output","Pilih output audio","选择音频输出");
        return InterfaceText.text(lang,"Pengaturan selesai","Setup complete","Persediaan selesai","设置完成");
    }
}
