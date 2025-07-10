package org.example.server.model;

//这是一个返回成功或失败具体原因的message模型
public class    PanelMessage {
    private String status; // "SUCCESS" or "FAIL"
    private String message; // 描述信息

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
}
