package com.dshamc.holmes.provider.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public class StrategyException extends RuntimeException {


    /**
     * 友好提示
     */
    private String message;


    public StrategyException() {
        super();
    }

    public StrategyException(String message) {
        this.message = message;
    }

}
