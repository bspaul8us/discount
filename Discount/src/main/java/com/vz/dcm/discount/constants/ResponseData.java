package com.vz.dcm.discount.constants;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public enum ResponseData {
    SUCCESS("0", "success"),
    ERROR("1", "error"),
    INVALID_REQUEST("2", "invalid request");

    private final String code;
    private final String message;

    ResponseData(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public Map<String, String> toMap() {
        Map<String, String> responseMap = new HashMap<>();
        responseMap.put("code", code);
        responseMap.put("message", message);
        return responseMap;
    }
}

