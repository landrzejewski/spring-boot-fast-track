package pl.training.common.aop;

public final class AspectOrder {

    public static final int LOGGING = 0;
    public static final int RETRY = 10;
    public static final int TIMER = 20;
    public static final int CACHE = 25;
    public static final int ATOMIC = 30;
    public static final int LOCK = 40;

    private AspectOrder() {
    }

}
