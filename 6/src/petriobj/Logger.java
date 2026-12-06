package petriobj;

// replaces org.slf4j.Logger: all messages are ignored
class Logger {

    void info(String message, Object... args) {}

    void warn(String message, Object... args) {}

    void error(String message, Object... args) {}
}
