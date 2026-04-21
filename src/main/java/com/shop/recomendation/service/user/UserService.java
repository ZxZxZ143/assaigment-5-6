package com.shop.recomendation.service.user;

import com.shop.recomendation.dto.UserRequest;
import com.shop.recomendation.dto.UserResponse;

public interface UserService {
    UserResponse create(UserRequest userRequest);
}
