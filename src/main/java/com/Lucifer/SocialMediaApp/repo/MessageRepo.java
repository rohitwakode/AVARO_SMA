package com.Lucifer.SocialMediaApp.repo;

import com.Lucifer.SocialMediaApp.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepo extends JpaRepository<Message, Integer> {

    public List<Message> findAllByChat_Id(Integer chatId);


}