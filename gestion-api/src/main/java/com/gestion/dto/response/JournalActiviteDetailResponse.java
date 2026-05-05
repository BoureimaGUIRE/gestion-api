package com.gestion.dto.response;

public class JournalActiviteDetailResponse extends JournalActiviteResponse {

    private String ancienneValeur;
    private String nouvelleValeur;
    private String data;
    private String adresseIp;
    private String userAgent;
    private String sessionId;

    public String getAncienneValeur() { return ancienneValeur; }
    public String getNouvelleValeur() { return nouvelleValeur; }
    public String getData() { return data; }
    public String getAdresseIp() { return adresseIp; }
    public String getUserAgent() { return userAgent; }
    public String getSessionId() { return sessionId; }

    public void setAncienneValeur(String ancienneValeur) { this.ancienneValeur = ancienneValeur; }
    public void setNouvelleValeur(String nouvelleValeur) { this.nouvelleValeur = nouvelleValeur; }
    public void setData(String data) { this.data = data; }
    public void setAdresseIp(String adresseIp) { this.adresseIp = adresseIp; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}
