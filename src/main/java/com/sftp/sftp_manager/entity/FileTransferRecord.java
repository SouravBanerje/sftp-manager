package com.sftp.sftp_manager.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "file_transfer_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileTransferRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String sourceLocation;

    @Column(nullable = false)
    private String destinationLocation;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TransferType transferType;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    @Column(nullable = false)
    private LocalDateTime transferDateTime;

    @Column(length = 1000)
    private String errorMessage;

    private String sftpHost;

    private Integer sftpPort;

    private String sftpUser;

    private Long fileSize;

    public enum TransferType {
        LOCAL_TO_SFTP,
        SFTP_TO_LOCAL
    }

    public enum TransferStatus {
        SUCCESS,
        FAILED,
        IN_PROGRESS
    }
}