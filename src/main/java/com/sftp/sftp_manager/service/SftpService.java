package com.sftp.sftp_manager.service;

import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.sftp.sftp_manager.dto.SftpTransferRequest;
import com.sftp.sftp_manager.entity.FileTransferRecord;
import com.sftp.sftp_manager.repository.FileTransferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SftpService {

    private final FileTransferRepository repository;

    public FileTransferRecord uploadToSftp(SftpTransferRequest request, MultipartFile file) {
        FileTransferRecord record = new FileTransferRecord();
        record.setFileName(file.getOriginalFilename());
        record.setSourceLocation(request.getLocalPath());
        record.setDestinationLocation(request.getRemotePath());
        record.setTransferType(FileTransferRecord.TransferType.LOCAL_TO_SFTP);
        record.setStatus(FileTransferRecord.TransferStatus.IN_PROGRESS);
        record.setTransferDateTime(LocalDateTime.now());
        record.setSftpHost(request.getSftpHost());
        record.setSftpPort(request.getSftpPort());
        record.setSftpUser(request.getSftpUser());
        record.setFileSize(file.getSize());

        record = repository.save(record);

        Session session = null;
        ChannelSftp sftpChannel = null;

        try {
            JSch jsch = new JSch();
            session = jsch.getSession(request.getSftpUser(), request.getSftpHost(), request.getSftpPort());
            session.setConfig("StrictHostKeyChecking", "no");
            session.setPassword(request.getSftpPassword());
            session.connect(30000);

            log.info("Session connected to SFTP server");

            Channel channel = session.openChannel("sftp");
            sftpChannel = (ChannelSftp) channel;
            sftpChannel.connect(30000);

            log.info("SFTP channel opened");

            // Create temporary file
            Path tempFile = Files.createTempFile("sftp_upload_", file.getOriginalFilename());
            file.transferTo(tempFile.toFile());

            // Upload file
            String remotePath = request.getRemotePath() + "/" + file.getOriginalFilename();
            sftpChannel.put(tempFile.toString(), remotePath);

            // Delete temporary file
            Files.deleteIfExists(tempFile);

            log.info("File uploaded successfully: {}", file.getOriginalFilename());

            record.setStatus(FileTransferRecord.TransferStatus.SUCCESS);

        } catch (Exception e) {
            log.error("Error uploading file to SFTP", e);
            record.setStatus(FileTransferRecord.TransferStatus.FAILED);
            record.setErrorMessage(e.getMessage());
        } finally {
            if (sftpChannel != null && sftpChannel.isConnected()) {
                sftpChannel.disconnect();
            }
            if (session != null && session.isConnected()) {
                session.disconnect();
            }
        }

        return repository.save(record);
    }

    public FileTransferRecord downloadFromSftp(SftpTransferRequest request) {
        FileTransferRecord record = new FileTransferRecord();
        record.setFileName(request.getFileName());
        record.setSourceLocation(request.getRemotePath());
        record.setDestinationLocation(request.getLocalPath());
        record.setTransferType(FileTransferRecord.TransferType.SFTP_TO_LOCAL);
        record.setStatus(FileTransferRecord.TransferStatus.IN_PROGRESS);
        record.setTransferDateTime(LocalDateTime.now());
        record.setSftpHost(request.getSftpHost());
        record.setSftpPort(request.getSftpPort());
        record.setSftpUser(request.getSftpUser());

        record = repository.save(record);

        Session session = null;
        ChannelSftp sftpChannel = null;

        try {
            JSch jsch = new JSch();
            session = jsch.getSession(request.getSftpUser(), request.getSftpHost(), request.getSftpPort());
            session.setConfig("StrictHostKeyChecking", "no");
            session.setPassword(request.getSftpPassword());
            session.connect(30000);

            log.info("Session connected to SFTP server");

            Channel channel = session.openChannel("sftp");
            sftpChannel = (ChannelSftp) channel;
            sftpChannel.connect(30000);

            log.info("SFTP channel opened");

            // Ensure local directory exists
            Path localDir = Paths.get(request.getLocalPath());
            if (!Files.exists(localDir)) {
                Files.createDirectories(localDir);
            }

            // Download file
            String remotePath = request.getRemotePath() + "/" + request.getFileName();
            String localPath = request.getLocalPath() + File.separator + request.getFileName();
            sftpChannel.get(remotePath, localPath);

            File downloadedFile = new File(localPath);
            record.setFileSize(downloadedFile.length());

            log.info("File downloaded successfully: {}", request.getFileName());

            record.setStatus(FileTransferRecord.TransferStatus.SUCCESS);

        } catch (Exception e) {
            log.error("Error downloading file from SFTP", e);
            record.setStatus(FileTransferRecord.TransferStatus.FAILED);
            record.setErrorMessage(e.getMessage());
        } finally {
            if (sftpChannel != null && sftpChannel.isConnected()) {
                sftpChannel.disconnect();
            }
            if (session != null && session.isConnected()) {
                session.disconnect();
            }
        }

        return repository.save(record);
    }

    public List<FileTransferRecord> getAllRecords() {
        return repository.findAllByOrderByTransferDateTimeDesc();
    }

    public List<FileTransferRecord> getRecordsByType(FileTransferRecord.TransferType type) {
        return repository.findByTransferType(type);
    }

    public List<FileTransferRecord> getRecordsByStatus(FileTransferRecord.TransferStatus status) {
        return repository.findByStatus(status);
    }
}