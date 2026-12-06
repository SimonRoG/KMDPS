package petriobj;

// replaces org.slf4j.LoggerFactory
class LoggerFactory {

    static Logger getLogger(Class<?> type) {
        return new Logger();
    }
}
