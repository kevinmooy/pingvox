package app.pingvox;

public final class AppUpdateTest {
    public static void main(String[] args) {
        check(AppUpdate.newer("0.0.2", "v0.0.10"));
        check(AppUpdate.newer("0.9.9", "v1.0.0"));
        check(!AppUpdate.newer("0.0.3", "v0.0.3"));
        check(!AppUpdate.newer("0.0.3", "v0.0.2"));
        check(!AppUpdate.newer("0.0.3", "v0.0.4-beta"));
        check(!AppUpdate.newer("0.0.3", "v00.0.4"));
        check(!AppUpdate.newer("0.0.3", "v0.0.999999999999999"));
        check(!AppUpdate.newer(null, "v0.0.4"));
        check(!AppUpdate.newer("0.0.3", null));
        check(AppUpdate.notes(null).isEmpty());
        check(AppUpdate.notes(" \r\n- First\r\n- Second ").equals("- First\n- Second"));
        check(AppUpdate.notes("x".repeat(7000)).length()==6001);
        System.out.println("12 update version and patch notes checks passed");
    }
    private static void check(boolean ok) { if(!ok) throw new AssertionError(); }
}
