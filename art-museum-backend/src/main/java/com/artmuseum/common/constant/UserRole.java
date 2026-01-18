package com.artmuseum.common.constant;

/**
 * 用户角色常量
 */
public class UserRole {
    
    /**
     * 超级管理员 - 平台运营人员
     * 权限：管理所有美术馆、审核入驻申请、查看全局数据
     */
    public static final String SUPER_ADMIN = "SUPER_ADMIN";
    
    /**
     * 美术馆管理员 - 某个美术馆的负责人
     * 权限：管理本馆数据、创建员工账号、发起联合展览
     */
    public static final String MUSEUM_ADMIN = "MUSEUM_ADMIN";
    
    /**
     * 美术馆员工 - 某个美术馆的工作人员
     * 权限：管理本馆艺术品和展览、核销预约
     */
    public static final String MUSEUM_STAFF = "MUSEUM_STAFF";
    
    /**
     * 普通用户 - 游客/参观者
     * 权限：浏览展览、预约参观
     */
    public static final String USER = "USER";
    
    /**
     * 管理员角色（兼容旧代码）
     */
    public static final String ADMIN = "ADMIN";
    
    /**
     * 判断是否为超级管理员
     */
    public static boolean isSuperAdmin(String role) {
        return SUPER_ADMIN.equals(role) || ADMIN.equals(role);
    }
    
    /**
     * 判断是否为美术馆管理员
     */
    public static boolean isMuseumAdmin(String role) {
        return MUSEUM_ADMIN.equals(role);
    }
    
    /**
     * 判断是否为美术馆员工
     */
    public static boolean isMuseumStaff(String role) {
        return MUSEUM_STAFF.equals(role);
    }
    
    /**
     * 判断是否需要美术馆ID（美术馆管理员和员工）
     */
    public static boolean needMuseumId(String role) {
        return MUSEUM_ADMIN.equals(role) || MUSEUM_STAFF.equals(role);
    }
    
    /**
     * 判断是否可以查看所有数据（超级管理员）
     */
    public static boolean canViewAllData(String role) {
        return isSuperAdmin(role);
    }
}
