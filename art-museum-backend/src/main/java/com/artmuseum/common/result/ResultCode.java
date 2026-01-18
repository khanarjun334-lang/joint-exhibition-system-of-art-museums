package com.artmuseum.common.result;

import lombok.Getter;

/**
 * 响应码枚举
 */
@Getter
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NO_PERMISSION(403, "无权限操作"),
    NOT_FOUND(404, "资源不存在"),
    BAD_REQUEST(400, "请求参数错误"),

    // 用户相关 1001-1099
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "用户名或密码错误"),
    USER_DISABLED(1003, "用户已被禁用"),
    USER_EXISTS(1004, "用户名已存在"),
    TOKEN_INVALID(1005, "Token无效或已过期"),

    // 美术馆相关 2001-2099
    MUSEUM_NOT_FOUND(2001, "美术馆不存在"),
    MUSEUM_NAME_EXISTS(2002, "美术馆名称已存在"),

    // 艺术品相关 3001-3099
    ARTWORK_NOT_FOUND(3001, "艺术品不存在"),
    ARTWORK_IN_EXHIBITION(3002, "艺术品已被展览引用，无法删除"),

    // 分类相关 4001-4099
    CATEGORY_NOT_FOUND(4001, "分类不存在"),
    CATEGORY_HAS_ARTWORK(4002, "分类下存在艺术品，无法删除"),
    CATEGORY_HAS_CHILDREN(4003, "分类下存在子分类，无法删除"),

    // 展览相关 5001-5099
    EXHIBITION_NOT_FOUND(5001, "展览不存在"),
    EXHIBITION_STATUS_ERROR(5002, "展览状态不允许此操作"),

    // 联合展览相关 6001-6099
    JOINT_EXHIBITION_NOT_FOUND(6001, "联合展览不存在"),
    ALREADY_MEMBER(6002, "已是联展成员"),

    // 预约相关 7001-7099
    RESERVATION_NOT_FOUND(7001, "预约不存在"),
    RESERVATION_FULL(7002, "展览名额已满"),
    RESERVATION_EXISTS(7003, "已预约该展览"),
    RESERVATION_STATUS_ERROR(7004, "预约状态不允许此操作"),
    RESERVATION_TIME_SLOT_FULL(7005, "该时段名额已满"),
    RESERVATION_CLOSED_DAY(7006, "该日期为休息日，美术馆不开放"),
    RESERVATION_EXHIBITION_NOT_AVAILABLE(7007, "展览当前不可预约"),
    RESERVATION_DATE_OUT_OF_RANGE(7008, "参观日期不在展览展期内"),

    // 文件相关 8001-8099
    FILE_SIZE_EXCEED(8001, "文件大小超过限制"),
    FILE_TYPE_NOT_SUPPORT(8002, "文件格式不支持"),
    FILE_UPLOAD_ERROR(8003, "文件上传失败");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
