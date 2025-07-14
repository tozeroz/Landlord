package org.example.server.model;

public class CodeEntry {
    private final String code;
    private final long expireTime;//到期时间戳（毫秒）

    public CodeEntry(String code, long expireTime){
        this.code = code;
        this.expireTime = expireTime;
    }

    //取验证码
    public String getCode(){
        return code;
    }
    //判断验证码是否过期
    public boolean isExpired() {
        return System.currentTimeMillis() > expireTime;
    }
}
