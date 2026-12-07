package com.alexispincowscy.crud.service;

import com.alexispincowscy.crud.dto.UserRequest;
import com.alexispincowscy.crud.dto.UserResponse;
import java.util.List;
import java.util.UUID;

public interface UserService {
    List<UserResponse> list();
    UserResponse get(UUID id);
    UserResponse create(UserRequest request);
    UserResponse update(UUID id, UserRequest request);
    void delete(UUID id);
}
