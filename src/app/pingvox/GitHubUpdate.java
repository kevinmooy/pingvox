package app.pingvox;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class GitHubUpdate {
    private static final String API="https://api.github.com/repos/kevinmooy/pingvox/releases/latest";
    private static final String BASE="https://github.com/kevinmooy/pingvox/releases/download/";
    final String tag, url, notes, digest;
    private GitHubUpdate(String tag,String url,String notes,String digest) {
        this.tag=tag; this.url=url; this.notes=notes; this.digest=digest;
    }

    static GitHubUpdate fetch() throws IOException, JSONException {
        HttpsURLConnection http=(HttpsURLConnection)new URL(API).openConnection();
        try {
            http.setInstanceFollowRedirects(false);
            http.setConnectTimeout(5000); http.setReadTimeout(5000);
            http.setRequestProperty("Accept","application/vnd.github+json");
            http.setRequestProperty("User-Agent","PingVox-Update");
            if(http.getResponseCode()!=200) throw new IOException("Release check failed");
            byte[] bytes;
            try(InputStream input=http.getInputStream()) { bytes=input.readNBytes(256*1024+1); }
            if(bytes.length>256*1024) throw new IOException("Release response too large");
            JSONObject release=new JSONObject(new String(bytes,StandardCharsets.UTF_8));
            if(release.getBoolean("draft") || release.getBoolean("prerelease")) throw new IOException("Not a stable release");
            String tag=release.getString("tag_name");
            if(!tag.matches("v(?:0|[1-9][0-9]{0,8})(?:\\.(?:0|[1-9][0-9]{0,8})){2}")) throw new IOException("Invalid release tag");
            String url=BASE+tag+"/PingVox.apk";
            JSONArray assets=release.getJSONArray("assets");
            for(int i=0;i<assets.length();i++) {
                JSONObject asset=assets.getJSONObject(i);
                if("PingVox.apk".equals(asset.optString("name")) && "uploaded".equals(asset.optString("state"))
                    && url.equals(asset.optString("browser_download_url"))) return new GitHubUpdate(tag,url,AppUpdate.notes(release.isNull("body") ? null : release.optString("body")),asset.optString("digest"));
            }
            throw new IOException("Missing release APK");
        } finally { http.disconnect(); }
    }
}
