package com.session09_bai5;

import org.springframework.stereotype.Service;

@Service
public class OrderService {

    public void createOrder() {
        throw new RuntimeException("Đứt kết nối DB!");
    }
}
