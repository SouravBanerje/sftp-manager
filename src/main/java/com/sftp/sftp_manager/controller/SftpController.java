package com.sftp.sftp_manager.controller;

import com.sftp.sftp_manager.dto.SftpTransferRequest;
import com.sftp.sftp_manager.entity.FileTransferRecord;
import com.sftp.sftp_manager.service.SftpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class SftpController {

    private final SftpService sftpService;

    @GetMapping("/")
    public String index(Model model) {
        List<FileTransferRecord> records = sftpService.getAllRecords();
        model.addAttribute("records", records);
        return "index";
    }

    @PostMapping("/api/upload")
    @ResponseBody
    public ResponseEntity<?> uploadToSftp(
            @RequestParam("file") MultipartFile file,
            @RequestParam("sftpHost") String sftpHost,
            @RequestParam("sftpPort") Integer sftpPort,
            @RequestParam("sftpUser") String sftpUser,
            @RequestParam("sftpPassword") String sftpPassword,
            @RequestParam("remotePath") String remotePath,
            @RequestParam("localPath") String localPath) {

        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("Please select a file to upload");
            }

            SftpTransferRequest request = new SftpTransferRequest();
            request.setSftpHost(sftpHost);
            request.setSftpPort(sftpPort);
            request.setSftpUser(sftpUser);
            request.setSftpPassword(sftpPassword);
            request.setRemotePath(remotePath);
            request.setLocalPath(localPath);

            FileTransferRecord record = sftpService.uploadToSftp(request, file);

            if (record.getStatus() == FileTransferRecord.TransferStatus.SUCCESS) {
                return ResponseEntity.ok(record);
            } else {
                return ResponseEntity.status(500).body(record);
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/api/download")
    @ResponseBody
    public ResponseEntity<?> downloadFromSftp(@Valid @RequestBody SftpTransferRequest request) {
        try {
            FileTransferRecord record = sftpService.downloadFromSftp(request);

            if (record.getStatus() == FileTransferRecord.TransferStatus.SUCCESS) {
                return ResponseEntity.ok(record);
            } else {
                return ResponseEntity.status(500).body(record);
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/api/records")
    @ResponseBody
    public ResponseEntity<List<FileTransferRecord>> getAllRecords() {
        return ResponseEntity.ok(sftpService.getAllRecords());
    }

    @GetMapping("/api/records/type/{type}")
    @ResponseBody
    public ResponseEntity<List<FileTransferRecord>> getRecordsByType(@PathVariable String type) {
        FileTransferRecord.TransferType transferType = FileTransferRecord.TransferType.valueOf(type.toUpperCase());
        return ResponseEntity.ok(sftpService.getRecordsByType(transferType));
    }

    @GetMapping("/api/records/status/{status}")
    @ResponseBody
    public ResponseEntity<List<FileTransferRecord>> getRecordsByStatus(@PathVariable String status) {
        FileTransferRecord.TransferStatus transferStatus = FileTransferRecord.TransferStatus.valueOf(status.toUpperCase());
        return ResponseEntity.ok(sftpService.getRecordsByStatus(transferStatus));
    }
}