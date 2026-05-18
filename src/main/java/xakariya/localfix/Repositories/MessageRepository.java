package xakariya.localfix.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import xakariya.localfix.Entity.Message;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("""
            select m from Message m
            where m.idSender = :userId or m.idReceiver = :userId
            order by m.time desc
            """)
    List<Message> findAllForUser(Long userId);

    @Query("""
            select m from Message m
            where (m.idSender = :firstUserId and m.idReceiver = :secondUserId)
               or (m.idSender = :secondUserId and m.idReceiver = :firstUserId)
            order by m.time asc
            """)
    List<Message> findConversation(Long firstUserId, Long secondUserId);
}
