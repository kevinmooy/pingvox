package id.kmooy.sapatws;

final class InterfaceText {
    static final String[] CODES = {"en", "id", "ms", "zh"};
    static final String[] NAMES = {"English", "Bahasa Indonesia", "Bahasa Melayu", "简体中文"};
    static int index(String lang) {
        for (int i = 0; i < CODES.length; i++) if (CODES[i].equals(lang)) return i;
        return 0;
    }
    static String text(String lang,String id,String en,String ms,String zh) {
        return new String[]{en,id,ms,zh}[index(lang)];
    }
    static String label(String lang,String id) {
        switch(id) {
            case "Bahasa": return text(lang,id,"Language","Bahasa","语言");
            case "Notifikasi asli hanya dibacakan saat layar mati dan audio mengarah ke TWS pilihan.": return text(lang,id,"Notifications are read only when the screen is off and audio is routed to your selected earbuds.","Pemberitahuan hanya dibaca apabila skrin dimatikan dan audio disalurkan ke fon telinga pilihan.","仅在屏幕关闭且音频输出到所选耳机时播报通知。");
            case "Buka akses notifikasi": return text(lang,id,"Open notification access","Buka akses pemberitahuan","打开通知访问设置");
            case "Pilih TWS yang sudah terhubung": return text(lang,id,"Select connected earbuds","Pilih fon telinga yang disambungkan","选择已连接的耳机");
            case "Lupakan TWS": return text(lang,id,"Forget earbuds","Lupakan fon telinga","忘记耳机");
            case "Atur suara dan kalimat": return text(lang,id,"Voice and announcements","Suara dan pengumuman","语音与播报设置");
            case "Menyiapkan Text-to-Speech…": return text(lang,id,"Starting text-to-speech…","Memulakan teks ke pertuturan…","正在启动文字转语音…");
            case "Pilih suara": return text(lang,id,"Select voice","Pilih suara","选择语音");
            case "Pakai {nama} untuk nama dan {pesan} untuk isi pesan. Kosongkan untuk kalimat bawaan.": return text(lang,id,"Use {name} for the sender and {message} for the text. Leave blank to use the default.","Gunakan {name} untuk nama dan {message} untuk mesej. Biarkan kosong untuk guna ayat lalai.","用 {name} 表示姓名、{message} 表示消息内容。留空使用默认播报语句。");
            case "Simpan kalimat": return text(lang,id,"Save announcement text","Simpan teks pengumuman","保存播报语句");
            case "Kalimat disimpan.": return text(lang,id,"Announcement text saved.","Teks pengumuman disimpan.","已保存播报语句。");
            case "Jangan bacakan chat": return text(lang,id,"Excluded chats","Sembang yang dikecualikan","不播报的聊天");
            case "Tulis satu nama grup atau chat per baris, sesuai nama yang tampil di notifikasi. Ini hanya membisukan suara VoiceNotify; notifikasi WhatsApp tetap masuk.": return text(lang,id,"Enter one chat or group name per line, as shown in its notification. WhatsApp notifications are not blocked.","Masukkan satu nama sembang atau kumpulan setiap baris, seperti dalam pemberitahuan. Pemberitahuan WhatsApp tidak disekat.","每行填写一个通知中显示的聊天名或群名。WhatsApp 通知仍会照常送达。");
            case "Contoh: Grup Kantor": return text(lang,id,"Example: Work group","Contoh: Kumpulan Kerja","例如：工作群");
            case "Simpan daftar pengecualian": return text(lang,id,"Save exclusions","Simpan pengecualian","保存排除列表");
            case "Daftar pengecualian disimpan.": return text(lang,id,"Exclusions saved.","Pengecualian disimpan.","已保存排除列表。");
            case "Tes suara": return text(lang,id,"Test voice","Uji suara","语音测试");
            case "Tes manual memakai output audio yang sedang aktif (termasuk speaker). Tidak mengirim pesan atau menelepon.": return text(lang,id,"Manual tests use the current audio output, including speakers. No messages or calls are sent.","Ujian manual menggunakan output audio semasa, termasuk pembesar suara. Tiada mesej atau panggilan dihantar.","手动测试使用当前音频输出（包括扬声器），不会发送消息或拨打电话。");
            case "Nama pengirim atau penelepon": return text(lang,id,"Sender or caller name","Nama pengirim atau pemanggil","发件人或来电者姓名");
            case "Pilih dari kontak": return text(lang,id,"Choose from contacts","Pilih daripada kenalan","从联系人选择");
            case "Isi pesan contoh": return text(lang,id,"Sample message","Contoh mesej","示例消息");
            case "Halo, ini pesan percobaan.": return text(lang,id,"Hello, this is a test message.","Helo, ini mesej ujian.","你好，这是一条测试消息。");
            case "Putar tes pesan": return text(lang,id,"Play message test","Mainkan ujian mesej","播放消息测试");
            case "Putar tes telepon": return text(lang,id,"Play call test","Mainkan ujian panggilan","播放来电测试");
            case "Hentikan tes suara": return text(lang,id,"Stop test audio","Hentikan audio ujian","停止测试播放");
            case "Pilih TWS": return text(lang,id,"Select earbuds","Pilih fon telinga","选择耳机");
            case "Otomatis": return text(lang,id,"Automatic","Automatik","自动");
            case "Diizinkan": return text(lang,id,"Granted","Dibenarkan","已授权");
            case "Belum diizinkan": return text(lang,id,"Not granted","Belum dibenarkan","未授权");
            case "Belum dipilih": return text(lang,id,"Not selected","Belum dipilih","未选择");
            case "Akses notifikasi": return text(lang,id,"Notification access","Akses pemberitahuan","通知访问");
            case "Suara": return text(lang,id,"Voice","Suara","语音");
            case "Mesin suara Android belum siap.": return text(lang,id,"Android text-to-speech is not ready.","Teks ke pertuturan Android belum sedia.","Android 文字转语音尚未就绪。");
            case "Suara offline belum tersedia. Unduh di pengaturan Text-to-speech HP.": return text(lang,id,"No offline voice is installed for this language. Download one in Android text-to-speech settings.","Tiada suara luar talian untuk bahasa ini. Muat turun melalui tetapan teks ke pertuturan Android.","未安装此语言的离线语音。请在 Android 文字转语音设置中下载。");
            case "Hubungkan TWS dan aktifkan Audio media di Bluetooth, lalu coba lagi.": return text(lang,id,"Connect your earbuds, enable Media audio in Bluetooth settings, and try again.","Sambungkan fon telinga, hidupkan Audio media dalam tetapan Bluetooth dan cuba lagi.","连接耳机，在蓝牙设置中启用媒体音频，然后重试。");
            case "Pemilih kontak tidak tersedia. Ketik nama secara manual.": return text(lang,id,"Contact picker unavailable. Enter a name manually.","Pemilih kenalan tidak tersedia. Masukkan nama secara manual.","联系人选择器不可用，请手动输入姓名。");
            case "Nama kontak tidak bisa dibaca. Ketik nama secara manual.": return text(lang,id,"Could not read the contact name. Enter it manually.","Nama kenalan tidak dapat dibaca. Masukkan secara manual.","无法读取联系人姓名，请手动输入。");
            case "Gagal memuat suara Android.": return text(lang,id,"Unable to load Android voices.","Tidak dapat memuatkan suara Android.","无法加载 Android 语音。");
            case "Isi teks tes dulu.": return text(lang,id,"Enter some text to test.","Masukkan teks untuk diuji.","请输入测试文本。");
            case "Pemutaran gagal dimulai.": return text(lang,id,"Could not start playback.","Main balik tidak dapat dimulakan.","无法开始播放。");
            default: return id;
        }
    }
}
