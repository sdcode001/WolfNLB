package com.wolfforge.nlb.config.exception;

import java.util.List;
import java.util.stream.Collectors;

public class InvalidConfigException extends RuntimeException{
    public InvalidConfigException(List<String> errors){
        super(errors.stream().collect(Collectors.joining("; ")));
    }
}
