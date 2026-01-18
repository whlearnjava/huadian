package com.itheima.huadianchat.common.chat.service.impl;

import com.itheima.huadianchat.common.chat.dao.ContactDao;
import com.itheima.huadianchat.common.chat.dao.MessageDao;
import com.itheima.huadianchat.common.chat.domain.dto.MsgReadInfoDTO;
import com.itheima.huadianchat.common.chat.domain.entity.Contact;
import com.itheima.huadianchat.common.chat.service.ContactService;
import com.itheima.huadianchat.common.chat.service.adapter.ChatAdapter;
import com.itheima.huadianchat.common.common.utils.AssertUtil;
import lombok.extern.slf4j.Slf4j;

import com.itheima.huadianchat.common.chat.domain.entity.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * ClassName: ContactServiceImpl
 * Package: com.itheima.huadianchat.common.chat.service.impl
 * Description:
 *
 * @Author 看到风
 * @Create 2025/6/8 18:01
 * @Version 1.0
 */
@Service
@Slf4j
public class ContactServiceImpl implements ContactService {
    @Autowired
    private ContactDao contactDao;
    @Autowired
    private MessageDao messageDao;

    @Override
    public Contact createContact(Long uid, Long roomId) {
        Contact contact = contactDao.get(uid, roomId);
        if (Objects.isNull(contact)) {
            contact = ChatAdapter.buildContact(uid, roomId);
            contactDao.save(contact);
        }
        return contact;
    }

    @Override
    public Integer getMsgReadCount(Message message) {
        return contactDao.getReadCount(message);
    }

    @Override
    public Integer getMsgUnReadCount(Message message) {
        return contactDao.getUnReadCount(message);
    }

    @Override
    public Map<Long, MsgReadInfoDTO> getMsgReadInfo(List<Message> messages) {
        Map<Long, List<Message>> roomGroup = messages.stream().collect(Collectors.groupingBy(Message::getRoomId));
        AssertUtil.equal(roomGroup.size(), 1, "只能查相同房间下的消息");
        Long roomId = roomGroup.keySet().iterator().next();
        Integer totalCount = contactDao.getTotalCount(roomId);
        return messages.stream().map(message -> {
            MsgReadInfoDTO readInfoDTO = new MsgReadInfoDTO();
            readInfoDTO.setMsgId(message.getId());
            Integer readCount = contactDao.getReadCount(message);
            readInfoDTO.setReadCount(readCount);
            readInfoDTO.setUnReadCount(totalCount - readCount - 1);
            return readInfoDTO;
        }).collect(Collectors.toMap(MsgReadInfoDTO::getMsgId, Function.identity()));
    }
}
