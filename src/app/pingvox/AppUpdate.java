package app.pingvox;

final class AppUpdate {
    private AppUpdate() {}

    static String notes(String raw) {
        if(raw==null) return "";
        String text=raw.replace("\r\n","\n").replace('\r','\n').strip();
        if(text.length()<=6000) return text;
        int end=Character.isHighSurrogate(text.charAt(5999)) ? 5999 : 6000;
        return text.substring(0,end)+"…";
    }

    static boolean trustedDownload(String raw) {
        if(raw==null) return false;
        try {
            java.net.URI uri=java.net.URI.create(raw);
            String host=uri.getHost();
            return "https".equalsIgnoreCase(uri.getScheme()) && uri.getRawUserInfo()==null
                && (uri.getPort()==-1 || uri.getPort()==443) && uri.getRawFragment()==null
                && ("github.com".equalsIgnoreCase(host) || "release-assets.githubusercontent.com".equalsIgnoreCase(host));
        } catch (IllegalArgumentException ignored) { return false; }
    }

    static boolean newer(String installed, String tag) {
        if (installed==null || tag==null || !tag.startsWith("v")) return false;
        String pattern="(?:0|[1-9][0-9]{0,8})(?:\\.(?:0|[1-9][0-9]{0,8})){2}";
        String candidate=tag.substring(1);
        if (!installed.matches(pattern) || !candidate.matches(pattern)) return false;
        String[] local=installed.split("\\."), remote=candidate.split("\\.");
        for(int i=0;i<3;i++) {
            int comparison=Integer.compare(Integer.parseInt(remote[i]),Integer.parseInt(local[i]));
            if(comparison!=0) return comparison>0;
        }
        return false;
    }
}
