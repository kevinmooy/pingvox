package app.pingvox;

final class UiTheme {
    static final int BACKGROUND=0xff101018, CARD=0xff1b1b26, FIELD=0xff252536,
        TEXT=0xfff6f3ff, MUTED=0xffc6c0d7, ACCENT=0xffd6c2ff, INK=0xff21113a,
        BORDER=0xff3a374b, FIELD_BORDER=0xff827999, SELECTED=0xff362852,
        HERO_START=0xff37255b, HERO_END=0xff211d37, READY=0xffa6edcf, WARNING=0xffffd6a5;

    private UiTheme() {}

    static String setupTitle(String lang, boolean access, boolean output) {
        if (!access) return InterfaceText.text(lang,"Aktifkan akses notifikasi","Enable notification access","Benarkan akses pemberitahuan","开启通知访问权限");
        if (!output) return InterfaceText.text(lang,"Pilih output audio","Choose audio output","Pilih output audio","选择音频输出");
        return InterfaceText.text(lang,"Pengaturan selesai","Setup complete","Persediaan selesai","设置完成");
    }
}
