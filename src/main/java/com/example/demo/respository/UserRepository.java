package com.example.demo.respository;

import com.example.demo.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByEmail(String email);
    //Optional dung khi query tra ve 1 object co the khong ton tai
    //List dung khi query tra ve nhieu object (kieu la nhieu doi tuong (user chang han))

    //kiểm tra email tồn tại chưa, nhanh hơn findByEmail
    boolean existsByEmail(String email);

}
