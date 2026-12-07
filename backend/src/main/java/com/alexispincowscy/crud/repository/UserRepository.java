package com.alexispincowscy.crud.repository;

import com.alexispincowscy.crud.model.RegisteredUser;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<RegisteredUser, UUID> {
}
