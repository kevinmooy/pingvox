package app.pingvox;

import java.lang.reflect.InvocationTargetException;

public final class PanelBridge {
    public interface DeviceState {
        void update(boolean access, String output, boolean configured, boolean screenOff);
    }
    public interface VoiceDraft {
        String text(int source, int kind);
        void setText(int source, int kind, String text);
        int source();
        void select(int index);
        void save(int source);
        String status();
        void observe(java.util.function.Consumer<String> listener);
    }

    public interface Studio {
        String format(boolean call, boolean business, String sender, String message);
        void save(boolean call, boolean business, boolean editor, String sender, String message);
        void play(String script);
        void stop();
        void pickContact();
        void contactListener(java.util.function.Consumer<String> listener);
    }

    private PanelBridge() {}

    static boolean mount(String panel, Class<?>[] parameters, Object... arguments) {
        try {
            Class.forName("app.pingvox." + panel).getMethod("mount", parameters).invoke(null, arguments);
            return true;
        } catch (ClassNotFoundException legacyBuild) {
            return false;
        } catch (InvocationTargetException failure) {
            throw new IllegalStateException("Cannot mount " + panel, failure.getCause());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot mount " + panel, failure);
        }
    }
}
