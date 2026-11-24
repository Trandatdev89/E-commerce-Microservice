package com.project01.cartservice.services.Impl;

import com.project01.cartservice.convertor.CartConvertor;
import com.project01.cartservice.dto.request.CartItemRequest;
import com.project01.cartservice.dto.response.CartItemResponse;
import com.project01.cartservice.entity.Cart;
import com.project01.cartservice.entity.CartItem;
import com.project01.cartservice.exception.ErrorCode;
import com.project01.cartservice.repository.CartItemRepository;
import com.project01.cartservice.repository.CartRepository;
import com.project01.cartservice.services.CartService;
import com.project01.cartservice.services.RedisService;
import com.project01.common.core.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final RedisService redisService;
    private final CartConvertor cartConvertor;

    @Override
    @Transactional
    public void addItemCart(CartItemRequest cartItemRequest) {
        if (cartItemRequest.quantity() == null || cartItemRequest.quantity() <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST);
        }
        Cart cart = cartRepository.findByUserId(cartItemRequest.userId())
                .orElseGet(() -> cartRepository.save(Cart.builder().userId(cartItemRequest.userId()).build()));

        CartItem item = cartItemRepository.findByCartIdAndSkuId(cart.getId(), cartItemRequest.skuId())
                .orElseGet(() -> CartItem.builder().cartId(cart.getId()).skuId(cartItemRequest.skuId()).build());
        item.setQuantity(cartItemRequest.quantity());
        cartItemRepository.save(item);

        redisService.deleteData(cacheKey(cartItemRequest.userId()));
    }

    @Override
    public List<CartItemResponse> getItemFromCart(String userId) {
        String key = cacheKey(userId);
        if (redisService.existsKey(key)) {
            return redisService.getData(key);
        }
        List<CartItem> items = cartRepository.findByUserId(userId)
                .map(cart -> cartItemRepository.findAllByCartIdOrderByAddedAtDesc(cart.getId()))
                .orElse(List.of());
        if (items.isEmpty()) {
            throw new BusinessException(ErrorCode.CART_EMPTY);
        }
        List<CartItemResponse> cartResponse = cartConvertor.toCartResponses(userId, items);
        redisService.saveData(key, cartResponse);
        return cartResponse;
    }

    @Override
    @Transactional
    public void deleteItemFromCart(List<Long> skuIds, String userId) {
        cartRepository.findByUserId(userId)
                .ifPresent(cart -> cartItemRepository.deleteByCartIdAndSkuIdIn(cart.getId(), skuIds));
        redisService.deleteData(cacheKey(userId));
    }

    private String cacheKey(String userId) {
        return "user:" + userId;
    }
}
