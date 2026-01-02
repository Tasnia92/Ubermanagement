package com.uber.ubermanagement.util;

public class Session {
    private static int userId;
    private static String userName;
    private static String userEmail;
    private static String userType;
    private static String userPhone;
    private static Integer driverId;
    
    public static void setUser(int id, String name, String email, String type) {
        userId = id;
        userName = name;
        userEmail = email;
        userType = type;
    }
    
    public static void setDriverId(Integer id) {
        driverId = id;
    }
    
    public static int getUserId() {
        return userId;
    }
    
    public static String getUserName() {
        return userName;
    }
    
    public static void setUserName(String name) {
        userName = name;
    }
    
    public static String getUserEmail() {
        return userEmail;
    }
    
    public static void setUserEmail(String email) {
        userEmail = email;
    }
    
    public static String getUserType() {
        return userType;
    }
    
    public static String getUserPhone() {
        return userPhone;
    }
    
    public static void setUserPhone(String phone) {
        userPhone = phone;
    }
    
    public static Integer getDriverId() {
        return driverId;
    }
    
    public static void clear() {
        userId = 0;
        userName = null;
        userEmail = null;
        userType = null;
        userPhone = null;
        driverId = null;
    }
}
