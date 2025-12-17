package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.entity.MeetingRoom;
import com.meeting.service.MeetingRoomService;
import com.meeting.util.FileUploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.io.File;

/**
 * 会议室控制器
 */
@RestController
@RequestMapping("/api/room")
@CrossOrigin(origins = "*")
public class MeetingRoomController {

    @Autowired
    private MeetingRoomService meetingRoomService;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.access-path}")
    private String accessPath;

    /**
     * 获取所有可用会议室
     */
    @GetMapping("/list")
    public Result<List<MeetingRoom>> getAvailableRooms() {
        try {
            List<MeetingRoom> rooms = meetingRoomService.getAvailableRooms();
            return Result.success(rooms);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取所有会议室（包括禁用状态）
     */
    @GetMapping("/all")
    public Result<List<MeetingRoom>> getAllRooms() {
        try {
            List<MeetingRoom> rooms = meetingRoomService.getAllRooms();
            return Result.success(rooms);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID获取会议室详情
     */
    @GetMapping("/{id}")
    public Result<MeetingRoom> getRoomById(@PathVariable Long id) {
        try {
            MeetingRoom room = meetingRoomService.getRoomById(id);
            return Result.success(room);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建会议室（管理员）- 支持图片上传
     */
    @PostMapping("/create")
    public Result<String> createRoom(@RequestBody MeetingRoom room) {
        try {
            meetingRoomService.save(room);
            return Result.success("创建成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新会议室（管理员）- 支持图片上传
     */
    @PutMapping("/update")
    public Result<String> updateRoom(@RequestBody MeetingRoom room) {
        try {
            meetingRoomService.updateById(room);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除会议室（管理员）
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteRoom(@PathVariable Long id) {
        try {
            meetingRoomService.removeById(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 上传会议室图片
     */
    @PostMapping("/upload-image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            // 处理相对路径，确保路径正确
            String resolvedUploadPath = resolveUploadPath(uploadPath);

            // 上传文件
            String fileName = FileUploadUtil.uploadImage(file, resolvedUploadPath);

            // 构建文件访问URL - 使用相对路径
            String fileUrl = accessPath + "/" + fileName;

            return Result.success(fileUrl);
        } catch (Exception e) {
            return Result.error("图片上传失败: " + e.getMessage());
        }
    }

    /**
     * 解析上传路径，处理相对路径
     */
    private String resolveUploadPath(String path) {
        // 如果路径以./开头，转换为绝对路径
        if (path.startsWith("./")) {
            String currentDir = System.getProperty("user.dir");
            return currentDir + File.separator + path.substring(2);
        }
        // 如果路径已经是绝对路径，直接返回
        return path;
    }
}