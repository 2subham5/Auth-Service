package org.example.repository;

import org.example.entities.UserInfo;
import org.springframework.data.repository.CrudRepository;
import org.springframework.security.core.userdetails.User;

public interface UserRepository extends CrudRepository<UserInfo, Long> {
    // this will get the username from userinfo table
    public UserInfo findByUsername(String username);
}
