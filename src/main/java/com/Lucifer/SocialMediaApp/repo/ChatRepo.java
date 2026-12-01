
package com.Lucifer.SocialMediaApp.repo;

import com.Lucifer.SocialMediaApp.model.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatRepo extends JpaRepository<Chat, Integer> {


    @Modifying
    @Query(value = """
    DELETE FROM chat_users
    WHERE user_id = :userId
    """, nativeQuery = true)
    void deleteUserFromChats(@Param("userId") Integer userId);

    @Query("""
        SELECT c FROM Chat c
        JOIN c.users u
        WHERE u.id = :userId
    """)
    List<Chat> findByUserId(@Param("userId") Integer userId);


    @Query("""
        SELECT c FROM Chat c
        JOIN c.users u1
        JOIN c.users u2
        WHERE u1.id = :userId1
        AND u2.id = :userId2
        AND SIZE(c.users) = 2
    """)
    Chat findConversationBetweenUsers(
            @Param("userId1") Integer userId1,
            @Param("userId2") Integer userId2
    );
}
