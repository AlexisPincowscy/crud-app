package com.alexispincowscy.crud.service.impl;

import com.alexispincowscy.crud.dto.UserRequest;
import com.alexispincowscy.crud.dto.UserResponse;
import com.alexispincowscy.crud.model.RegisteredUser;
import com.alexispincowscy.crud.repository.UserRepository;
import com.alexispincowscy.crud.service.UserService;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    UserServiceImpl(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<UserResponse> list() {
        return repository.findAll(Sort.by("createdAt", "id")).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public UserResponse get(UUID id) {
        return toResponse(findUser(id));
    }

    @Transactional
    @Override
    public UserResponse create(UserRequest request) {
        if (request.password() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe a senha.");
        }

        var user = RegisteredUser.create();
        applyRequest(user, request, passwordEncoder.encode(request.password()));
        return toResponse(repository.save(user));
    }

    @Transactional
    @Override
    public UserResponse update(UUID id, UserRequest request) {
        var user = findUser(id);
        String passwordHash = request.password() == null ? null : passwordEncoder.encode(request.password());
        applyRequest(user, request, passwordHash);
        return toResponse(user);
    }

    @Transactional
    @Override
    public void delete(UUID id) {
        repository.delete(findUser(id));
    }

    private void applyRequest(RegisteredUser user, UserRequest request, String passwordHash) {
        var address = request.address();
        user.update(request.fullName(), request.birthDate(), request.email(),
                address.state(), address.street(), address.number(), passwordHash);
    }

    private UserResponse toResponse(RegisteredUser user) {
        var address = new UserRequest.Address(user.getState(), user.getStreet(), user.getStreetNumber());
        return new UserResponse(user.getId(), user.getFullName(), user.getBirthDate(), user.getEmail(),
                address, user.getCreatedAt(), user.getUpdatedAt());
    }

    private RegisteredUser findUser(UUID id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }
}
