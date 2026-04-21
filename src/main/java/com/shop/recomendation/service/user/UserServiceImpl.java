package com.shop.recomendation.service.user;

import com.shop.recomendation.db.model.User;
import com.shop.recomendation.db.repository.UserRepository;
import com.shop.recomendation.dto.UserRequest;
import com.shop.recomendation.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public UserResponse create(UserRequest userRequest) {
        User user = new User();
        user.setCity(userRequest.city());
        user.setName(userRequest.name());
        user = userRepository.save(user);

        return new UserResponse(user.getId(), user.getName(), user.getCity());
    }
}
