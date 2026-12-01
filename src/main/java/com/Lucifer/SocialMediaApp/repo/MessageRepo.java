package com.Lucifer.SocialMediaApp.repo;

import com.Lucifer.SocialMediaApp.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepo extends JpaRepository<Message, Integer> {

    @Modifying
    @Query(value = """
        DELETE FROM message
        WHERE user_id = :userId
        """, nativeQuery = true)
    void deleteMessagesByUserId(
            @Param("userId") Integer userId
    );

    public List<Message> findAllByChat_Id(Integer chatId);


}