package com.sftp.sftp_manager.repository;

import com.sftp.sftp_manager.entity.FileTransferRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FileTransferRepository extends JpaRepository<FileTransferRecord, Long> {

    List<FileTransferRecord> findByTransferType(FileTransferRecord.TransferType transferType);

    List<FileTransferRecord> findByStatus(FileTransferRecord.TransferStatus status);

    List<FileTransferRecord> findByTransferDateTimeBetween(LocalDateTime start, LocalDateTime end);

    List<FileTransferRecord> findByFileNameContaining(String fileName);

    List<FileTransferRecord> findAllByOrderByTransferDateTimeDesc();
}