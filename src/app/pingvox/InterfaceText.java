package app.pingvox;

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
            case "Musik saat pengumuman": return text(lang,id,"Music during announcements","Muzik semasa pengumuman","播报期间的音乐");
            case "Volume media": return text(lang,id,"Media volume","Kelantangan media","媒体音量");
            case "Biarkan": return text(lang,id,"Leave unchanged","Jangan ubah","保持不变");
            case "Redupkan musik": return text(lang,id,"Duck music","Perlahankan muzik","降低音乐音量");
            case "Jeda musik": return text(lang,id,"Pause music","Jeda muzik","暂停音乐");
            case "Redup atau jeda bergantung pada pemutar. Volume media tetap.": return text(lang,id,"Ducking and pausing depend on the player. Media volume stays unchanged.","Perlahan dan jeda bergantung pada pemain. Kelantangan media tidak berubah.","降低音量或暂停取决于播放器。媒体音量设置不变。");
            case "Ketuk token untuk menyisipkan teks. Kosongkan kolom untuk memakai kalimat bawaan.": return text(lang,id,"Tap a token to insert it. Clear a field to restore its default.","Ketik token untuk menyisipkannya. Kosongkan medan untuk memulihkan lalai.","点按占位符即可插入。清空字段可恢复默认内容。");
            case "Template maksimal 240 karakter.": return text(lang,id,"Templates can contain up to 240 characters.","Templat boleh mengandungi sehingga 240 aksara.","模板最多可包含 240 个字符。");
            case "Bacakan notifikasi": return text(lang,id,"Announce notifications","Baca pemberitahuan","播报通知");
            case "Kosongkan untuk memakai kalimat bawaan. Grup tanpa template memakai template pesan biasa.": return text(lang,id,"Leave blank to use the default. Groups without a template use the direct-message template.","Biarkan kosong untuk ayat lalai. Kumpulan tanpa templat menggunakan templat mesej peribadi.","留空使用默认播报。未设置群组模板时使用私聊模板。");
            case "Pesan pribadi": return text(lang,id,"Direct message","Mesej peribadi","私聊消息");
            case "Pesan grup": return text(lang,id,"Group message","Mesej kumpulan","群组消息");
            case "Panggilan masuk": return text(lang,id,"Incoming call","Panggilan masuk","来电");
            case "Placeholder:": return text(lang,id,"Placeholders:","Pemegang tempat:","占位符：");
            case "Pilih semua": return text(lang,id,"Select all","Pilih semua","全选");
            case "Hapus semua pilihan": return text(lang,id,"Deselect all","Nyahpilih semua","取消全选");
            case "Hapus": return text(lang,id,"Clear","Padam","清除");
            case "Hapus nama chat yang terdeteksi dari perangkat ini? Daftar pengecualian tetap tersimpan.": return text(lang,id,"Clear detected chat names from this device? Your exclusions will be kept.","Padam nama sembang yang dikesan daripada peranti ini? Pengecualian akan dikekalkan.","清除设备上检测到的聊天名称？排除列表将保留。");
            case "Unduh & Instal": return text(lang,id,"Download & install","Muat turun & pasang","下载并安装");
            case "Update sedang diproses…": return text(lang,id,"Update in progress…","Kemas kini sedang diproses…","正在更新…");
            case "Izin instalasi update": return text(lang,id,"Update installation permission","Kebenaran pemasangan kemas kini","更新安装权限");
            case "Izinkan PingVox memasang aplikasi dari sumber ini agar Android dapat melanjutkan update.": return text(lang,id,"Allow installs from PingVox so Android can continue the update.","Benarkan pemasangan daripada PingVox supaya Android boleh meneruskan kemas kini.","请允许来自 PingVox 的安装，以便 Android 继续更新。");
            case "Buka pengaturan": return text(lang,id,"Open settings","Buka tetapan","打开设置");
            case "Mengunduh dan memeriksa update…": return text(lang,id,"Downloading and verifying update…","Memuat turun dan mengesahkan kemas kini…","正在下载并验证更新…");
            case "Konfirmasi instalasi Android": return text(lang,id,"Confirm installation in Android","Sahkan pemasangan dalam Android","请在 Android 中确认安装");
            case "Android tidak dapat memasang update.": return text(lang,id,"Android could not install the update.","Android tidak dapat memasang kemas kini.","Android 无法安装更新。");
            case "Update gagal diunduh atau diverifikasi.": return text(lang,id,"Could not download or verify the update.","Gagal memuat turun atau mengesahkan kemas kini.","无法下载或验证更新。");
            case "Pengaturan": return text(lang,id,"Settings","Tetapan","设置");
            case "Pembacaan otomatis": return text(lang,id,"Automatic announcements","Bacaan automatik","自动播报");
            case "Bacakan hanya saat layar mati": return text(lang,id,"Announce only when the screen is off","Baca hanya apabila skrin dimatikan","仅在屏幕关闭时播报");
            case "Jika tidak dicentang, notifikasi juga bisa dibacakan saat layar menyala. Output audio harus tetap sesuai pilihanmu.": return text(lang,id,"When unchecked, announcements can also play with the screen on. Audio still has to match your selected output.","Jika tidak ditanda, pemberitahuan juga boleh dibaca ketika skrin hidup. Audio mesti sepadan dengan output pilihan.","取消勾选后，亮屏时也可以播报。音频仍需使用所选输出。");
            case "Notifikasi dibacakan hanya saat layar mati, lewat output audio pilihanmu. Ubah di Pengaturan.": return text(lang,id,"Announces only when the screen is off, through your selected audio output. Change this in Settings.","Bacaan hanya apabila skrin dimatikan, melalui output audio pilihan. Ubah dalam Tetapan.","仅在屏幕关闭时通过所选音频输出播报。可在设置中更改。");
            case "Notifikasi dapat dibacakan saat layar menyala atau mati, lewat output audio pilihanmu. Ubah di Pengaturan.": return text(lang,id,"Announces with the screen on or off, through your selected audio output. Change this in Settings.","Bacaan ketika skrin hidup atau mati, melalui output audio pilihan. Ubah dalam Tetapan.","亮屏或息屏时均可通过所选音频输出播报。可在设置中更改。");
            case "Tampilan": return text(lang,id,"Appearance","Penampilan","外观");
            case "Mode gelap": return text(lang,id,"Dark mode","Mod gelap","深色模式");
            case "Catatan rilis GitHub": return text(lang,id,"GitHub release notes","Nota keluaran GitHub","GitHub 发布说明");
            case "Tidak ada catatan rilis.": return text(lang,id,"No release notes provided.","Tiada nota keluaran.","未提供发布说明。");
            case "Cek lagi": return text(lang,id,"Check again","Semak lagi","重新检查");
            case "Update": return text(lang,id,"Update","Kemas kini","更新");
            case "Update tersedia": return text(lang,id,"Update available","Kemas kini tersedia","有新版本");
            case "Versi terbaru": return text(lang,id,"Latest version","Versi terkini","最新版本");
            case "Unduh dari GitHub": return text(lang,id,"Download from GitHub","Muat turun dari GitHub","从 GitHub 下载");
            case "Mengecek update…": return text(lang,id,"Checking for updates…","Menyemak kemas kini…","正在检查更新…");
            case "Gagal mengecek update. Coba lagi nanti.": return text(lang,id,"Could not check for updates. Try again later.","Tidak dapat menyemak kemas kini. Cuba lagi nanti.","无法检查更新，请稍后再试。");
            case "PingVox sudah versi terbaru.": return text(lang,id,"PingVox is up to date.","PingVox sudah versi terkini.","PingVox 已是最新版本。");
            case "Studio suara": return text(lang,id,"Voice studio","Studio suara","语音工作室");
            case "Pratinjau manual · dapat terdengar di speaker": return text(lang,id,"Manual preview · may play on speaker","Pratonton manual · boleh dimainkan pada pembesar suara","手动试听 · 可能通过扬声器播放");
            case "Yang akan dibacakan": return text(lang,id,"What PingVox will say","Apa yang akan dibaca","播报内容");
            case "Ubah contoh": return text(lang,id,"Edit sample","Ubah contoh","编辑示例");
            case "Pesan": return text(lang,id,"Message","Mesej","消息");
            case "Panggilan": return text(lang,id,"Call","Panggilan","来电");
            case "Putar preview": return text(lang,id,"Play preview","Mainkan pratonton","播放试听");
            case "Stop": return text(lang,id,"Stop","Henti","停止");
            case "Status pengaturan": return text(lang,id,"Setup status","Status persediaan","设置状态");
            case "Sumber notifikasi": return text(lang,id,"Notification sources","Sumber pemberitahuan","通知来源");
            case "Privasi": return text(lang,id,"Privacy","Privasi","隐私");
            case "Tidak ada aplikasi untuk membuka tautan.": return text(lang,id,"No app can open this link.","Tiada aplikasi untuk membuka pautan ini.","没有应用可以打开此链接。");
            case "Tentang": return text(lang,id,"About","Perihal","关于");
            case "Tentang PingVox": return text(lang,id,"About PingVox","Perihal PingVox","关于 PingVox");
            case "Notifikasi suara untuk WhatsApp": return text(lang,id,"Voice notifications for WhatsApp","Pemberitahuan suara untuk WhatsApp","WhatsApp 语音通知");
            case "Notifikasi dibacakan saat layar mati dan output audio sesuai pilihanmu.": return text(lang,id,"Announces notifications when the screen is off and audio matches your selected output.","Pemberitahuan dibaca apabila skrin dimatikan dan audio sepadan dengan output pilihan.","仅在屏幕关闭且音频使用所选输出时播报通知。");
            case "Pilih output audio": return text(lang,id,"Choose audio output","Pilih output audio","选择音频输出");
            case "Output audio": return text(lang,id,"Audio output","Output audio","音频输出");
            case "Nonaktifkan output": return text(lang,id,"Disable audio output","Nyahaktifkan output audio","停用音频输出");
            case "Speaker HP": return text(lang,id,"Phone speaker","Pembesar suara telefon","手机扬声器");
            case "Speaker Bluetooth": return text(lang,id,"Bluetooth speaker","Pembesar suara Bluetooth","蓝牙扬声器");
            case "Earbuds Bluetooth": return text(lang,id,"Bluetooth earbuds","Fon telinga Bluetooth","蓝牙耳机");
            case "Peringatan privasi speaker": return text(lang,id,"Speaker privacy warning","Amaran privasi pembesar suara","扬声器隐私提醒");
            case "Pesan dan nama penelepon dapat terdengar oleh orang di sekitar. Gunakan perangkat pribadi jika ingin menjaga privasi.": return text(lang,id,"If you use a speaker, people nearby may hear message content and caller names. Use earbuds to keep announcements private.","Jika menggunakan pembesar suara, orang berdekatan mungkin mendengar kandungan mesej dan nama pemanggil. Gunakan fon telinga untuk privasi.","使用扬声器时，附近的人可能听到消息内容和来电者姓名。如需保护隐私，请使用耳机。");
            case "Saya paham, lanjutkan": return text(lang,id,"I understand, continue","Saya faham, teruskan","我了解，继续");
            case "Versi aplikasi": return text(lang,id,"App version","Versi aplikasi","应用版本");
            case "Dikembangkan oleh": return text(lang,id,"Developed by","Dibangunkan oleh","开发者：");
            case "Isi chat tidak disimpan": return text(lang,id,"Message content is not stored","Kandungan mesej tidak disimpan","不保存消息内容");
            case "Penjelasan privasi": return text(lang,
                "PingVox membaca pratinjau dari notifikasi WhatsApp dan memprosesnya untuk suara offline. Isi pesan dan riwayat chat tidak disimpan. Nama chat yang terdeteksi dan daftar pengecualian disimpan hanya di HP; riwayat nama bisa dihapus di tab Chat. Internet hanya digunakan untuk mengecek dan mengunduh update dari GitHub. Isi notifikasi dan nama chat tidak dikirim.",
                "PingVox reads WhatsApp notification previews and processes them for offline speech. It does not store message contents or chat history. Detected chat names and exclusions stay on this device; clear saved names in the Chats tab. Internet access is used only to check and download updates from GitHub. Notification contents and chat names are not sent.",
                "PingVox membaca pratonton pemberitahuan WhatsApp untuk pertuturan luar talian. Kandungan mesej dan sejarah sembang tidak disimpan. Nama sembang yang dikesan dan pengecualian disimpan pada peranti ini; padam nama dalam tab Sembang. Internet hanya digunakan untuk menyemak dan memuat turun kemas kini daripada GitHub. Kandungan pemberitahuan dan nama sembang tidak dihantar.",
                "PingVox 将 WhatsApp 通知预览用于离线语音播报，不保存消息内容或聊天记录。检测到的聊天名称和排除列表仅保存在本机，可在聊天标签页清除已保存的名称。网络仅用于检查及下载 GitHub 更新，不会发送通知内容或聊天名称。");
            case "Tidak berafiliasi dengan WhatsApp atau Meta.": return text(lang,id,"Not affiliated with WhatsApp or Meta.","Tidak bergabung dengan WhatsApp atau Meta.","与 WhatsApp 或 Meta 无关联。");
            case "Perangkat": return text(lang,id,"Device","Peranti","设备");
            case "Chat": return text(lang,id,"Chats","Sembang","聊天");
            case "Bantuan izin": return text(lang,id,"Permission help","Bantuan kebenaran","权限帮助");
            case "Edit kalimat WhatsApp Business": return text(lang,id,"Edit WhatsApp Business phrases","Edit ayat WhatsApp Business","编辑 WhatsApp Business 播报语句");
            case "Tes WhatsApp Business": return text(lang,id,"Test WhatsApp Business","Uji WhatsApp Business","测试 WhatsApp Business");
            case "Edit kalimat": return text(lang,id,"Edit announcements","Edit pengumuman","编辑播报语句");
            case "Edit daftar manual": return text(lang,id,"Edit list manually","Edit senarai secara manual","手动编辑列表");
            case "Chat dikecualikan": return text(lang,id,"Excluded chats","Sembang dikecualikan","已排除的聊天");
            case "Tutup": return text(lang,id,"Close","Tutup","关闭");
            case "Perangkat dan izin": return text(lang,id,"Device and permissions","Peranti dan kebenaran","设备与权限");
            case "Bahasa aplikasi": return text(lang,id,"App language","Bahasa aplikasi","应用语言");
            case "Bahasa suara": return text(lang,id,"Voice language","Bahasa suara","语音语言");
            case "Pilih chat WhatsApp": return text(lang,id,"Select WhatsApp chats","Pilih sembang WhatsApp","选择 WhatsApp 聊天");
            case "Hapus riwayat nama chat": return text(lang,id,"Clear saved chat names","Padam nama sembang tersimpan","清除已保存的聊天名称");
            case "Riwayat nama chat dihapus.": return text(lang,id,"Saved chat names cleared.","Nama sembang tersimpan dipadam.","已清除保存的聊天名称。");
            case "Belum ada chat. Tunggu notifikasi WhatsApp masuk.": return text(lang,id,"No chats yet. Wait for a WhatsApp notification.","Tiada sembang lagi. Tunggu pemberitahuan WhatsApp.","暂无聊天，请等待 WhatsApp 通知。");
            case "Daftar berisi nama dari notifikasi WhatsApp dan WhatsApp Business, bukan seluruh daftar chat.": return text(lang,id,"The picker shows names received in WhatsApp and WhatsApp Business notifications, not your full chat list.","Senarai memaparkan nama daripada pemberitahuan WhatsApp dan WhatsApp Business, bukan semua sembang.","列表仅显示 WhatsApp 和 WhatsApp Business 通知中的名称，不是完整聊天列表。");
            case "Bahasa": return text(lang,id,"Language","Bahasa","语言");
            case "Notifikasi asli hanya dibacakan saat layar mati dan audio mengarah ke TWS pilihan.": return text(lang,id,"Notifications are read only when the screen is off and audio is routed to your selected earbuds.","Pemberitahuan hanya dibaca apabila skrin dimatikan dan audio disalurkan ke fon telinga pilihan.","仅在屏幕关闭且音频输出到所选耳机时播报通知。");
            case "Buka akses notifikasi": return text(lang,id,"Open notification access","Buka akses pemberitahuan","打开通知访问设置");
            case "Buka info PingVox": return text(lang,id,"Open PingVox app info","Buka maklumat aplikasi PingVox","打开 PingVox 应用信息");
            case "Akses dibatasi? Buka Info aplikasi dan periksa menu ⋮. Pilih Izinkan setelan terbatas hanya jika kamu mempercayai APK ini, lalu kembali ke Akses notifikasi.":
                return text(lang,id,"Access restricted? Open App info and check the ⋮ menu. Choose Allow restricted settings only if you trust this APK, then return to Notification access.","Akses dihadkan? Buka maklumat aplikasi dan semak menu ⋮. Pilih Benarkan tetapan terhad hanya jika anda mempercayai APK ini, kemudian kembali ke Akses pemberitahuan.","访问受限？打开应用信息并查看 ⋮ 菜单。仅在信任此 APK 时选择允许受限设置，然后返回通知访问设置。");
            case "Pilih TWS yang sudah terhubung": return text(lang,id,"Select connected earbuds","Pilih fon telinga yang disambungkan","选择已连接的耳机");
            case "Lupakan TWS": return text(lang,id,"Forget earbuds","Lupakan fon telinga","忘记耳机");
            case "Atur suara dan kalimat": return text(lang,id,"Voice and announcements","Suara dan pengumuman","语音与播报设置");
            case "Menyiapkan Text-to-Speech…": return text(lang,id,"Starting text-to-speech…","Memulakan teks ke pertuturan…","正在启动文字转语音…");
            case "Pilih suara": return text(lang,id,"Select voice","Pilih suara","选择语音");
            case "Pakai {nama} untuk nama dan {pesan} untuk isi pesan. Kosongkan untuk kalimat bawaan.": return text(lang,id,"Use {name} for the sender and {message} for the text. Leave blank to use the default.","Gunakan {name} untuk nama dan {message} untuk mesej. Biarkan kosong untuk guna ayat lalai.","用 {name} 表示姓名、{message} 表示消息内容。留空使用默认播报语句。");
            case "Simpan kalimat": return text(lang,id,"Save announcement text","Simpan teks pengumuman","保存播报语句");
            case "Kalimat disimpan.": return text(lang,id,"Announcement text saved.","Teks pengumuman disimpan.","已保存播报语句。");
            case "Jangan bacakan chat": return text(lang,id,"Excluded chats","Sembang yang dikecualikan","不播报的聊天");
            case "Tulis satu nama grup atau chat per baris, sesuai nama yang tampil di notifikasi. Ini hanya membisukan suara PingVox; notifikasi WhatsApp tetap masuk.": return text(lang,id,"Enter one chat or group name per line, as shown in its notification. WhatsApp notifications are not blocked.","Masukkan satu nama sembang atau kumpulan setiap baris, seperti dalam pemberitahuan. Pemberitahuan WhatsApp tidak disekat.","每行填写一个通知中显示的聊天名或群名。WhatsApp 通知仍会照常送达。");
            case "Contoh: Grup Kantor": return text(lang,id,"Example: Work group","Contoh: Kumpulan Kerja","例如：工作群");
            case "Simpan daftar pengecualian": return text(lang,id,"Save exclusions","Simpan pengecualian","保存排除列表");
            case "Daftar pengecualian disimpan.": return text(lang,id,"Exclusions saved.","Pengecualian disimpan.","已保存排除列表。");
            case "Tes suara": return text(lang,id,"Test voice","Uji suara","语音测试");
            case "Tes manual memakai output audio yang sedang aktif (termasuk speaker). Tidak mengirim pesan atau menelepon.": return text(lang,id,"Manual tests use the current audio output, including speakers. No messages or calls are sent.","Ujian manual menggunakan output audio semasa, termasuk pembesar suara. Tiada mesej atau panggilan dihantar.","手动测试使用当前音频输出（包括扬声器），不会发送消息或拨打电话。");
            case "Nama pengirim atau penelepon": return text(lang,id,"Sender or caller name","Nama pengirim atau pemanggil","发件人或来电者姓名");
            case "Pilih dari kontak": return text(lang,id,"Choose from contacts","Pilih daripada kenalan","从联系人选择");
            case "Isi contoh bawaan": return text(lang,id,"Restore sample text","Pulihkan teks contoh","恢复示例文本");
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
