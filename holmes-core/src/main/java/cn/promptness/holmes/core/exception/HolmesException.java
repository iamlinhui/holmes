package cn.promptness.holmes.core.exception;

import lombok.extern.slf4j.Slf4j;

import java.text.MessageFormat;

/**
 * @author lynn
 * @date 2020/4/17 23:35
 * @since v1.0.0
 */
@Slf4j
public class HolmesException extends RuntimeException {


    public HolmesException() {
        super();
    }

    public HolmesException(String message) {
        super(message);
    }

    public HolmesException(String message, Object... args) {
        super(exceptionMessage(message, args));
    }

    private static String exceptionMessage(String msg, Object... args) {
        String result = msg;
        if (args != null) {
            try {
                result = MessageFormat.format(msg, args);
            } catch (Exception e) {
                log.warn("Format message error:{},{}", msg, args);
            }
        }
        return result;
    }
}
