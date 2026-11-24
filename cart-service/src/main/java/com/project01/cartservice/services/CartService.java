package com.project01.cartservice.services;

import com.project01.cartservice.dto.request.CartItemRequest;
import com.project01.cartservice.dto.response.CartItemResponse;


import java.util.List;

public interface CartService {
    void addItemCart(CartItemRequest cart);
    List<CartItemResponse>  getItemFromCart(String userId);
    void deleteItemFromCart(List<Long> id,String userId);
}
