package app.pingvox;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.SystemClock;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.security.MessageDigest;
import javax.net.ssl.HttpsURLConnection;

final class UpdateInstaller {
    private static final int LIMIT=32*1024*1024;
    // Release hosting can change; accepted APKs must still use the installed release identity.
    private static final String CERT="433b8e294141c1b2955b9e9521c8f39f3bab4e6334d5166ea6b898ade0ed7dff";
    private UpdateInstaller() {}

    static void install(Context context,GitHubUpdate release) throws Exception {
        File apk=File.createTempFile("pingvox-update-",".apk",context.getCacheDir());
        try {
            download(release,apk);
            PackageManager manager=context.getPackageManager();
            long flags=PackageManager.GET_SIGNING_CERTIFICATES;
            PackageInfo candidate=manager.getPackageArchiveInfo(apk.getPath(),PackageManager.PackageInfoFlags.of(flags));
            PackageInfo current=manager.getPackageInfo(context.getPackageName(),PackageManager.PackageInfoFlags.of(flags));
            if(candidate==null || !current.packageName.equals(candidate.packageName)
                || candidate.getLongVersionCode()<=current.getLongVersionCode()
                || !("v"+candidate.versionName).equals(release.tag)
                || !AppUpdate.newer(current.versionName,release.tag)
                || !CERT.equals(certificate(candidate)) || !CERT.equals(certificate(current)))
                throw new IOException("APK identity or version mismatch");
            if(!manager.canRequestPackageInstalls()) throw new IOException("Install permission is unavailable");
            submit(context,manager.getPackageInstaller(),apk);
        } finally { apk.delete(); }
    }

    private static String certificate(PackageInfo info) throws Exception {
        if(info.signingInfo==null) return "";
        Signature[] signers=info.signingInfo.getApkContentsSigners();
        return signers!=null && signers.length==1 ? hex(MessageDigest.getInstance("SHA-256").digest(signers[0].toByteArray())) : "";
    }
    private static String hex(byte[] bytes) {
        StringBuilder out=new StringBuilder(bytes.length*2);
        for(byte b:bytes) { out.append(Character.forDigit((b>>4)&15,16)); out.append(Character.forDigit(b&15,16)); }
        return out.toString();
    }
    private static void download(GitHubUpdate release,File apk) throws Exception {
        if(!release.digest.matches("sha256:[0-9a-f]{64}")) throw new IOException("Missing APK digest");
        String address=release.url;
        long deadline=SystemClock.elapsedRealtime()+60_000;
        for(int redirect=0;redirect<5;redirect++) {
            if(!AppUpdate.trustedDownload(address) || SystemClock.elapsedRealtime()>deadline) throw new IOException("Untrusted or late response");
            HttpsURLConnection http=(HttpsURLConnection)URI.create(address).toURL().openConnection();
            try {
                http.setInstanceFollowRedirects(false);
                http.setConnectTimeout(7000); http.setReadTimeout(7000);
                http.setRequestProperty("User-Agent","PingVox-Update");
                int status=http.getResponseCode();
                if(status==301 || status==302 || status==303 || status==307 || status==308) {
                    String location=http.getHeaderField("Location");
                    if(location==null) throw new IOException("No redirect location");
                    address=URI.create(address).resolve(location).toString();
                    continue;
                }
                if(status!=200 || http.getContentLengthLong()>LIMIT) throw new IOException("Unexpected APK response");
                MessageDigest digest=MessageDigest.getInstance("SHA-256");
                try(InputStream in=http.getInputStream(); OutputStream out=new FileOutputStream(apk)) {
                    byte[] buffer=new byte[32768]; int n,total=0;
                    while((n=in.read(buffer))!=-1) {
                        total+=n;
                        if(total>LIMIT || SystemClock.elapsedRealtime()>deadline) throw new IOException("APK download exceeded limits");
                        digest.update(buffer,0,n); out.write(buffer,0,n);
                    }
                }
                if(!release.digest.equals("sha256:"+hex(digest.digest()))) throw new IOException("APK digest mismatch");
                return;
            } finally { http.disconnect(); }
        }
        throw new IOException("Too many redirects");
    }
    private static void submit(Context context,PackageInstaller installer,File apk) throws IOException {
        PackageInstaller.SessionParams params=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(context.getPackageName());
        params.setSize(apk.length());
        params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED);
        int id=installer.createSession(params);
        boolean committed=false;
        try(PackageInstaller.Session session=installer.openSession(id)) {
            try(InputStream input=new FileInputStream(apk); OutputStream output=session.openWrite("base.apk",0,apk.length())) {
                input.transferTo(output);
                session.fsync(output);
            }
            Intent intent=new Intent(context,UpdateInstallResult.class).setAction(UpdateInstallResult.ACTION);
            PendingIntent result=PendingIntent.getBroadcast(context,id,intent,PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_CANCEL_CURRENT);
            session.commit(result.getIntentSender());
            committed=true;
        } finally { if(!committed) installer.abandonSession(id); }
    }
}
