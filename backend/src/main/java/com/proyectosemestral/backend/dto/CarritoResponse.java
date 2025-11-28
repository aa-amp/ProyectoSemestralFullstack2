package com.proyectosemestral.backend.dto;

import java.util.List;

public class CarritoResponse {
    private List<CarritoItemResponse> items;
    private int total;

    public CarritoResponse() {}

    public CarritoResponse(List<CarritoItemResponse> items, int total) {
        this.items = items;
        this.total = total;
    }

    public List<CarritoItemResponse> getItems() {
        return items;
    }

    public void setItems(List<CarritoItemResponse> items) {
        this.items = items;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }
}