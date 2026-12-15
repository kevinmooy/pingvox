package app.pingvox;

import java.util.ArrayDeque;

/** Main-thread FIFO. Text is kept in memory only, with a bounded wait and backlog. */
final class AnnouncementQueue {
    static final class Entry {
        final String speech, chat;
        final long offered;
        Entry(String speech, String chat, long offered) {
            this.speech = speech;
            this.chat = chat;
            this.offered = offered;
        }
    }

    private final ArrayDeque<Entry> pending = new ArrayDeque<>();
    private final int capacity;
    private final long maxWait;

    AnnouncementQueue(int capacity, long maxWait) {
        this.capacity = capacity;
        this.maxWait = maxWait;
    }

    boolean offer(String speech, String chat, long now) {
        prune(now);
        if (pending.size() >= capacity) return false;
        pending.addLast(new Entry(speech, chat, now));
        return true;
    }

    Entry poll(long now) {
        prune(now);
        return pending.pollFirst();
    }

    void clear() { pending.clear(); }

    private void prune(long now) {
        while (!pending.isEmpty() && now - pending.peekFirst().offered > maxWait) pending.removeFirst();
    }
}
