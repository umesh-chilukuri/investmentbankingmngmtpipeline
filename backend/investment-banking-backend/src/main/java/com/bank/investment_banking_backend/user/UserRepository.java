package com.bank.investment_banking_backend.user;

import com.bank.investment_banking_backend.user.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserRepository extends MongoRepository<User,String> {

    Optional<User> findByUsername(String username);
    Optional<User>  findByEmail(String Email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);


}
