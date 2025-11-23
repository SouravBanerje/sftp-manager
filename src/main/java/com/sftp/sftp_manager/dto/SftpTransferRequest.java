package com.sftp.sftp_manager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SftpTransferRequest {

    @NotBlank(message = "SFTP host is required")
    private String sftpHost;

    @NotNull(message = "SFTP port is required")
    private Integer sftpPort;

    @NotBlank(message = "SFTP user is required")
    private String sftpUser;

    @NotBlank(message = "SFTP password is required")
    private String sftpPassword;

    @NotBlank(message = "Remote path is required")
    private String remotePath;

    @NotBlank(message = "Local path is required")
    private String localPath;

    private String fileName;
}