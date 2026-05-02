package com.gestion.dto.request;

public class LoginRequest {

    private String login;
    private String password;
    private Long succursaleId;

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public Long getSuccursaleId() {
        return succursaleId;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setSuccursaleId(Long succursaleId) {
        this.succursaleId = succursaleId;
    }
}
