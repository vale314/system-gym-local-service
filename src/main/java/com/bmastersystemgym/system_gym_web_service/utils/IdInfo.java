package com.bmastersystemgym.system_gym_web_service.utils;

public class IdInfo {
    private Integer id;
    private String route;

    public IdInfo(Integer id, String route) {
        this.id = id;
        this.route = route;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRoute() {
        return route;
    }

    public void setRoute(String route) {
        this.route = route;
    }

    @Override
    public String toString() {
        return "IdInfo{" +
                "id=" + id +
                ", route='" + route + '\'' +
                '}';
    }
}
