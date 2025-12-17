package com.meeting.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meeting.dto.ReservationDetailDTO;
import com.meeting.entity.MeetingReservation;
import com.meeting.entity.MeetingRoom;
import com.meeting.entity.User;
import com.meeting.mapper.MeetingReservationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 会议预约服务类
 */
@Service
public class MeetingReservationService extends ServiceImpl<MeetingReservationMapper, MeetingReservation> {

    @Autowired
    private MeetingRoomService meetingRoomService;
    
    @Autowired
    private UserService userService;

    /**
     * 创建会议预约
     */
    public void createReservation(MeetingReservation reservation) {
        // 检查会议室是否存在且可用
        MeetingRoom room = meetingRoomService.getRoomById(reservation.getRoomId());
        if (room == null || room.getStatus() != 1) {
            throw new RuntimeException("会议室不存在或不可用");
        }
        
        // 检查时间冲突
        if (hasTimeConflict(reservation)) {
            throw new RuntimeException("该时间段已被预约");
        }
        
        // 设置默认状态为待审核
        reservation.setStatus(0);
        
        this.save(reservation);
    }

    /**
     * 检查时间冲突
     */
    private boolean hasTimeConflict(MeetingReservation reservation) {
        QueryWrapper<MeetingReservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("room_id", reservation.getRoomId());
        queryWrapper.eq("status", 1); // 只检查已通过的预约
        queryWrapper.eq("deleted", 0);
        
        List<MeetingReservation> existingReservations = this.list(queryWrapper);
        
        for (MeetingReservation existing : existingReservations) {
            if (isTimeOverlap(reservation.getStartTime(), reservation.getEndTime(),
                    existing.getStartTime(), existing.getEndTime())) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * 检查时间是否重叠
     */
    private boolean isTimeOverlap(LocalDateTime start1, LocalDateTime end1,
                                LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && end1.isAfter(start2);
    }

    /**
     * 获取用户的预约列表
     */
    public List<MeetingReservation> getUserReservations(Long userId) {
        QueryWrapper<MeetingReservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("deleted", 0);
        queryWrapper.orderByDesc("create_time");
        return this.list(queryWrapper);
    }

    /**
     * 获取用户的预约详情列表（包含会议室信息）
     */
    public List<ReservationDetailDTO> getUserReservationDetails(Long userId) {
        List<MeetingReservation> reservations = getUserReservations(userId);
        
        return reservations.stream().map(reservation -> {
            ReservationDetailDTO dto = new ReservationDetailDTO();
            
            // 复制基本信息
            dto.setId(reservation.getId());
            dto.setRoomId(reservation.getRoomId());
            dto.setUserId(reservation.getUserId());
            dto.setTitle(reservation.getTitle());
            dto.setDescription(reservation.getDescription());
            dto.setStartTime(reservation.getStartTime());
            dto.setEndTime(reservation.getEndTime());
            dto.setAttendeeCount(reservation.getAttendeeCount());
            dto.setStatus(reservation.getStatus());
            dto.setAuditRemark(reservation.getAuditRemark());
            dto.setCreateTime(reservation.getCreateTime());
            dto.setUpdateTime(reservation.getUpdateTime());
            
            // 获取会议室名称
            try {
                MeetingRoom room = meetingRoomService.getRoomById(reservation.getRoomId());
                dto.setRoomName(room != null ? room.getRoomName() : "未知会议室");
            } catch (Exception e) {
                dto.setRoomName("未知会议室");
            }
            
            // 用户名称设为当前用户
            dto.setUserName("我");
            
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * 获取所有预约列表（管理员）
     */
    public List<MeetingReservation> getAllReservations() {
        QueryWrapper<MeetingReservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("deleted", 0);
        queryWrapper.orderByDesc("create_time");
        return this.list(queryWrapper);
    }

    /**
     * 获取所有预约详情列表（包含会议室和用户信息）
     */
    public List<ReservationDetailDTO> getAllReservationDetails() {
        List<MeetingReservation> reservations = getAllReservations();
        
        return reservations.stream().map(reservation -> {
            ReservationDetailDTO dto = new ReservationDetailDTO();
            
            // 复制基本信息
            dto.setId(reservation.getId());
            dto.setRoomId(reservation.getRoomId());
            dto.setUserId(reservation.getUserId());
            dto.setTitle(reservation.getTitle());
            dto.setDescription(reservation.getDescription());
            dto.setStartTime(reservation.getStartTime());
            dto.setEndTime(reservation.getEndTime());
            dto.setAttendeeCount(reservation.getAttendeeCount());
            dto.setStatus(reservation.getStatus());
            dto.setAuditRemark(reservation.getAuditRemark());
            dto.setCreateTime(reservation.getCreateTime());
            dto.setUpdateTime(reservation.getUpdateTime());
            
            // 获取会议室名称
            try {
                MeetingRoom room = meetingRoomService.getRoomById(reservation.getRoomId());
                dto.setRoomName(room != null ? room.getRoomName() : "未知会议室");
            } catch (Exception e) {
                dto.setRoomName("未知会议室");
            }
            
            // 获取用户名称
            try {
                User user = userService.getById(reservation.getUserId());
                dto.setUserName(user != null ? user.getRealName() : "未知用户");
            } catch (Exception e) {
                dto.setUserName("未知用户");
            }
            
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * 审核预约
     */
    public void auditReservation(Long id, Integer status, String remark) {
        MeetingReservation reservation = this.getById(id);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        
        reservation.setStatus(status);
        reservation.setAuditRemark(remark);
        this.updateById(reservation);
    }

    /**
     * 取消预约
     */
    public void cancelReservation(Long id, Long userId) {
        MeetingReservation reservation = this.getById(id);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        
        if (!reservation.getUserId().equals(userId)) {
            throw new RuntimeException("无权限取消此预约");
        }
        
        reservation.setStatus(3); // 已取消
        this.updateById(reservation);
    }
}
