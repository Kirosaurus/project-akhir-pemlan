package Java;

public class NoCompatibleBuildException extends Exception {
    
    public NoCompatibleBuildException(String message) {
        super(message);
    }

    // Konstruktor tambahan jika ingin membawa penyebab (cause)
    public NoCompatibleBuildException(String message, Throwable cause) {
        super(message, cause);
    }
}