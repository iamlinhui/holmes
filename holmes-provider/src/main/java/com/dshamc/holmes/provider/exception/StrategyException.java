package com.dshamc.holmes.provider.exception;

import lombok.Getter;

/**
 * 校验异常
 *
 * @author lynn
 * @date 2019/11/7 12:16
 * @since v1.0.0
 */
@Getter
public class StrategyException extends RuntimeException {


    /**
     * 友好提示
     */
    private String message;


    public StrategyException(String message) {
        this.message = message;
    }

}
