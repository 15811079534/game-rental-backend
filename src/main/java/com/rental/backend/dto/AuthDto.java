package com.rental.backend.dto;

public class AuthDto {

    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    public static class RegisterRequest {
        private String username;
        private String password;
        private String nickname;
        private String role;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getNickname() {
            return nickname;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }
    }

    public static class LoginResponse {
        private String token;
        private Long userId;
        private String nickname;
        private String role;

        public LoginResponse(String token, Long userId, String nickname, String role) {
            this.token = token;
            this.userId = userId;
            this.nickname = nickname;
            this.role = role;
        }

        public String getToken() {
            return token;
        }

        public Long getUserId() {
            return userId;
        }

        public String getNickname() {
            return nickname;
        }

        public String getRole() {
            return role;
        }
    }

    public static class RegisterResponse {
        private Long userId;
        private String username;
        private String nickname;
        private String role;

        public RegisterResponse(Long userId, String username, String nickname, String role) {
            this.userId = userId;
            this.username = username;
            this.nickname = nickname;
            this.role = role;
        }

        public Long getUserId() {
            return userId;
        }

        public String getUsername() {
            return username;
        }

        public String getNickname() {
            return nickname;
        }

        public String getRole() {
            return role;
        }
    }

    public static class VerifyRequest {
        private Long userId;
        private String realName;
        private String idCard;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getRealName() {
            return realName;
        }

        public void setRealName(String realName) {
            this.realName = realName;
        }

        public String getIdCard() {
            return idCard;
        }

        public void setIdCard(String idCard) {
            this.idCard = idCard;
        }
    }
}
