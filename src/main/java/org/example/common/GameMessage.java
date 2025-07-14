package org.example.common;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

//JSON消息协议设计
//{
//        "type": "messageType",
//        "data": {
//            "key1": String
//            "key2": int
//            "key3": boolean
//            "key4": Object
//        }
//客户端和服务器端传递的JSON消息格式
public class GameMessage {
    private String type;//消息类型
    private JsonObject data;//存储消息的具体数据

    private static final Gson gson = new GsonBuilder().create();

    public GameMessage(String type){
        this.type = type;
        data = new JsonObject();
    }

    public String getType(){
        return type;
    }

    //字符串类型键值对
   public void put(String key, String value){
        data.addProperty(key, value);
   }

   //整数型键值对
    public void put(String key, int value){
        data.addProperty(key, value);
    }

    //布尔型键值对
    public void put(String key, boolean value){
        data.addProperty(key, value);
    }

    //任意对象型键值对
    public void put(String key, Object value){
        data.add(key, gson.toJsonTree(value));
    }

    //获取指定键的值或对象
    public String getString(String key) {
        if (!data.has(key)) return null;
        return data.get(key).getAsString();
    }

    public int getInt(String key) {
        return data.get(key).getAsInt();
    }

    public boolean getBoolean(String key) {
        return data.get(key).getAsBoolean();
    }

    public <T> T getObject(String key, Class<T> clazz) {
        return gson.fromJson(data.get(key), clazz);
    }

    //将整个JSON对象序列化为字符串
    public String toJson(){
        JsonObject json = new JsonObject();
        json.addProperty("type", type);
        json.add("data", data);
        return json.toString();
    }

    //从 JSON 字符串中反序列化出一个 JsonObject
    public static GameMessage fromJson(String json) {
        JsonObject obj = gson.fromJson(json, JsonObject.class);
        GameMessage msg = new GameMessage(obj.get("type").getAsString());
        msg.data = obj.getAsJsonObject("data");
        return msg;
    }
}
