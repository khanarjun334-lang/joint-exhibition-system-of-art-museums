package com.artmuseum.common.utils;

/**
 * 用户上下文工具类
 */
public class UserContext {

    private static final ThreadLocal<UserInfo> USER_HOLDER = new ThreadLocal<>();

    public static void set(Long userId, String username, String role) {
        USER_HOLDER.set(new UserInfo(userId, username, role));
    }

    public static void set(Long userId, String username, String role, Long museumId) {
        USER_HOLDER.set(new UserInfo(userId, username, role, museumId));
    }

    public static UserInfo get() {
        return USER_HOLDER.get();
    }

    public static Long getUserId() {
        UserInfo userInfo = USER_HOLDER.get();
        return userInfo != null ? userInfo.getUserId() : null;
    }

    public static String getUsername() {
        UserInfo userInfo = USER_HOLDER.get();
        return userInfo != null ? userInfo.getUsername() : null;
    }

    public static String getRole() {
        UserInfo userInfo = USER_HOLDER.get();
        return userInfo != null ? userInfo.getRole() : null;
    }

    public static Long getMuseumId() {
        UserInfo userInfo = USER_HOLDER.get();
        return userInfo != null ? userInfo.getMuseumId() : null;
    }

    public static void clear() {
        USER_HOLDER.remove();
    }

    public static class UserInfo {
        private Long userId;
        private String username;
        private String role;
        private Long museumId;

        public UserInfo(Long userId, String username, String role) {
            this.userId = userId;
            this.username = username;
            this.role = role;
        }

        public UserInfo(Long userId, String username, String role, Long museumId) {
            this.userId = userId;
            this.username = username;
            this.role = role;
            this.museumId = museumId;
        }

        public Long getUserId() {
            return userId;
        }

        public String getUsername() {
            return username;
        }

        public String getRole() {
            return role;
        }

        public Long getMuseumId() {
            return museumId;
        }

        public void setMuseumId(Long museumId) {
            this.museumId = museumId;
        }
    }
}
