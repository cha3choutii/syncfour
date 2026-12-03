public class LamportClock {
    private long time = 0;

    public synchronized long tick() {
        return ++time;
    }

    public synchronized long receive(long messageTime) {
        time = Math.max(time, messageTime) + 1;
        return time;
    }
}