package com.lx.cross.module.code.service;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lx.cross.common.MinioProperties;
import com.lx.cross.module.code.entity.CodeFile;
import com.lx.cross.module.code.mapper.CodeFileMapper;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Slf4j
@Service
@RequiredArgsConstructor
public class CodeFileService extends ServiceImpl<CodeFileMapper, CodeFile> {

    private final MinioClient minioClient;
    private final MinioProperties minioProps;

    @Async
    @SneakyThrows
    public void encryptAsync(Long fileId) {
        CodeFile cf = getById(fileId);
        if (cf == null || cf.getEncryptStatus() != 0) return;

        // 1. 状态 → 加密中
        cf.setEncryptStatus(1);
        updateById(cf);

        try {
            String bucket = minioProps.getBuckets().getCode();
            String originalPath = cf.getOriginalPath();

            // 2. 从MinIO读取原始文件
            InputStream is = minioClient.getObject(GetObjectArgs.builder()
                    .bucket(bucket).object(originalPath).build());
            byte[] plain = IoUtil.readBytes(is);
            is.close();

            // 3. AES-256-CTR 加密（不依赖VI大小限制）
            KeyGenerator kg = KeyGenerator.getInstance("AES");
            kg.init(256);
            SecretKey key = kg.generateKey();
            byte[] iv = new byte[16];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/CTR/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
            byte[] encrypted = cipher.doFinal(plain);

            // 4. 写入MinIO（加密后文件）
            String objectName = "encrypted/" + cf.getUserId() + "/" + IdUtil.fastSimpleUUID() + ".enc";
            byte[] combined = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);

            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket).object(objectName)
                    .stream(new ByteArrayInputStream(combined), combined.length, -1)
                    .contentType("application/octet-stream").build());

            // 5. 更新记录
            cf.setEncryptedPath(objectName);
            cf.setEncryptStatus(2);
            cf.setEncryptAlg("AES-256-CTR");
            cf.setEncryptTime(LocalDateTime.now());
            cf.setDownloadKey(Base64.getEncoder().encodeToString(key.getEncoded()));
            updateById(cf);

            // 6. 删除原始文件
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucket).object(originalPath).build());

            log.info("Encrypt done: fileId={}, size={}", fileId, encrypted.length);

        } catch (Exception e) {
            cf.setEncryptStatus(3); // 失败
            updateById(cf);
            log.error("Encrypt failed: fileId={}", fileId, e);
        }
    }
}
