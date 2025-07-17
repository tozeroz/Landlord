package org.example.server.model;

import java.util.HashMap;
import java.util.Map;

//这是一个返回成功或失败具体原因的message模型
public class   PanelMessage {
    private String status; // "SUCCESS" or "FAIL"
    private String message; // 描述信息
    private Map<String, Object> data = new HashMap<>();

    public PanelMessage() {}

    public PanelMessage(String status, String message) {
        this.status = status;
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void putData(String key, Object value){
        data.put(key,value);
    }

    public Object getData(String key) {

        return data.get(key);
    }
    public Map<String, Object> getData() {
        return data;
    }
    public void setData(Map<String, Object> data) {
        this.data = data;
    }
}
