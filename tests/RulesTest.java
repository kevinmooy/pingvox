package app.voicenotify;
public class RulesTest {
    static void eq(Object expect,Object got) { if (!java.util.Objects.equals(expect,got)) throw new AssertionError("Expected "+expect+" got "+got); }
    public static void main(String[] args) {
        eq(false, Rules.allowed(true,true,true));
        eq(false, Rules.allowed(true,false,false));
        eq(false, Rules.allowed(false,false,true));
        eq(true, Rules.allowed(true,false,true));
        eq("Pesan WhatsApp dari Rani. Halo", Rules.message("Rani","Halo"));
        eq(null, Rules.message("Rani"," "));
        eq("Telepon masuk dari Rani", Rules.call("Rani"));
        eq("Telepon masuk", Rules.call(null));
        eq(true, Rules.incoming(true,1,false));
        eq(false, Rules.incoming(true,2,true));
        eq(false, Rules.incoming(true,0,false));
        eq(false, Rules.incoming(false,1,true));
        eq(true, Rules.language("in"));
        eq(true, Rules.language("id"));
        eq(false, Rules.language("en"));
        eq(true, Rules.messageNotification(false,true));
        eq(false, Rules.messageNotification(false,false));
        eq("WA Rani: Halo", Rules.format("WA {nama}: {pesan}", "Rani", "Halo", false));
        eq("Panggilan Rani", Rules.format("Panggilan {nama}", "Rani", null, true));
        eq("Pesan WhatsApp dari Rani. Halo", Rules.format("", "Rani", "Halo", false));
        eq("{pesan}: Halo", Rules.format("{nama}: {pesan}", "{pesan}", "Halo", false));
        eq(true, Rules.excluded("Grup X\nGrup Y", "  GRUP x  "));
        eq(false, Rules.excluded("Grup X", "Grup XYZ"));
        eq(false, Rules.excluded("\n", ""));
        eq(true, Rules.excluded("Grup X", null, "Grup X"));
        eq("Incoming call from Mei", Rules.localized("en", "", "Mei", null, true));
        eq("Telepon masuk dari Mei", Rules.localized("id", "", "Mei", null, true));
        eq("Panggilan masuk daripada Mei", Rules.localized("ms", "", "Mei", null, true));
        eq("Mei 发来 WhatsApp 消息。你好", Rules.localized("zh", "", "Mei", "你好", false));
        eq("Halo Mei", Rules.localized("en", "{message} {name}", "Mei", "Halo", false));
        eq("Grup X", Rules.chatName(" Grup X ", "Rani"));
        eq("Rani", Rules.chatName(null, "Rani"));
        eq(null, Rules.chatName("\n", null));
        eq("Grup Y\nGrup X", Rules.toggleChat("Grup Y", "Grup X", true));
        eq("Grup Y", Rules.toggleChat("Grup Y\nGRUP X", "Grup X", false));
        eq(true, Rules.outputAllowed("phone", true, false, true));
        eq(false, Rules.outputAllowed("phone", true, false, false));
        eq(false, Rules.outputAllowed("phone", false, false, true));
        eq(true, Rules.outputAllowed("bluetooth", false, true, false));
        eq(false, Rules.outputAllowed("bluetooth", false, false, true));
        eq(false, Rules.outputAllowed("unknown", true, true, true));
        eq(true, Rules.outputAllowed("bluetoothSpeaker", false, true, true));
        eq(false, Rules.outputAllowed("bluetoothSpeaker", false, true, false));
        eq(false, Rules.outputAllowed("bluetoothSpeaker", true, false, true));
        eq("messageTemplate", Rules.templateKey(false,false));
        eq("callTemplate", Rules.templateKey(false,true));
        eq("businessMessageTemplate", Rules.templateKey(true,false));
        eq("businessCallTemplate", Rules.templateKey(true,true));
        System.out.println("48 checks passed");
    }
}
