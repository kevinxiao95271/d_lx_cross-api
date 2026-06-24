package com.lx.cross.module.system.service;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lx.cross.common.MinioProperties;
import com.lx.cross.module.system.entity.SysFile;
import com.lx.cross.module.system.mapper.SysFileMapper;
import io.minio.*;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysFileService extends ServiceImpl<SysFileMapper, SysFile> {

    private final MinioClient minioClient;
    private final MinioProperties minioProps;

    @SneakyThrows
    public SysFile upload(MultipartFile file, Long userId, String platform) {
        byte[] bytes = file.getBytes();
        String md5 = DigestUtil.md5Hex(bytes);
        String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
        String objectName = platform + "/" + userId + "/" + IdUtil.fastSimpleUUID() + ext;

        String bucket = getBucket(platform);
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(bucket).object(objectName)
                .stream(new ByteArrayInputStream(bytes), bytes.length, -1)
                .contentType(file.getContentType()).build());

        SysFile sf = new SysFile();
        sf.setUserId(userId);
        sf.setFileName(file.getOriginalFilename());
        sf.setFileType(mapFileType(ext));
        sf.setFileExt(ext);
        sf.setFileSize(file.getSize());
        sf.setFilePath(objectName);
        sf.setFileUrl(minioProps.getEndpoint() + "/" + bucket + "/" + objectName);
        sf.setFileMd5(md5);
        sf.setPlatform(platform);
        save(sf);
        return sf;
    }

    // ===== 分片上传 =====

    /**
     * MD5秒传检查 - 如果已存在同MD5文件则直接返回
     */
    public Map<String, Object> checkMd5(String md5, Long userId) {
        SysFile exist = getOne(new LambdaQueryWrapper<SysFile>().eq(SysFile::getFileMd5, md5));
        if (exist != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("exist", true);
            result.put("fileId", exist.getId());
            result.put("fileUrl", exist.getFileUrl());
            return result;
        }
        Map<String, Object> result = new HashMap<>();
        result.put("exist", false);
        result.put("uploadId", IdUtil.fastSimpleUUID());
        return result;
    }

    /**
     * 上传分片到MinIO临时目录
     */
    @SneakyThrows
    public void uploadChunk(String uploadId, int chunkIndex, int totalChunks, MultipartFile chunk) {
        String bucket = getBucket("COMMON");
        String chunkPath = "chunks/" + uploadId + "/" + String.format("%05d", chunkIndex);
        byte[] bytes = chunk.getBytes();
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(bucket).object(chunkPath)
                .stream(new ByteArrayInputStream(bytes), bytes.length, -1)
                .contentType("application/octet-stream").build());
    }

    /**
     * 合并MinIO分片到最终文件（服务端拼接，绕过MinIO compose 5MB限制）
     */
    @SneakyThrows
    public SysFile mergeChunks(String uploadId, String fileName, Long userId, String platform, String md5) {
        String bucket = getBucket(platform);
        String chunkPrefix = "chunks/" + uploadId + "/";

        // 列出并排序所有分片
        Iterable<Result<Item>> results = minioClient.listObjects(ListObjectsArgs.builder()
                .bucket(bucket).prefix(chunkPrefix).build());
        List<String> chunkPaths = new ArrayList<>();
        for (Result<Item> r : results) {
            chunkPaths.add(r.get().objectName());
        }
        chunkPaths.sort(Comparator.naturalOrder());

        // 服务端拼接：逐个下载分片，追加写入 ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        for (String cp : chunkPaths) {
            InputStream is = minioClient.getObject(GetObjectArgs.builder()
                    .bucket(bucket).object(cp).build());
            IoUtil.copy(is, baos);
            is.close();
        }
        byte[] merged = baos.toByteArray();

        // 上传合并后的文件
        String ext = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf(".")) : "";
        String finalObject = platform + "/" + userId + "/" + IdUtil.fastSimpleUUID() + ext;
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(bucket).object(finalObject)
                .stream(new java.io.ByteArrayInputStream(merged), merged.length, -1)
                .contentType("application/octet-stream").build());

        // 清理分片
        for (String cp : chunkPaths) {
            minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(cp).build());
        }

        // 写入记录
        SysFile sf = new SysFile();
        sf.setUserId(userId);
        sf.setFileName(fileName);
        sf.setFileType(mapFileType(ext));
        sf.setFileExt(ext);
        sf.setFilePath(finalObject);
        sf.setFileUrl(minioProps.getEndpoint() + "/" + bucket + "/" + finalObject);
        sf.setFileMd5(md5);
        sf.setPlatform(platform);
        sf.setFileSize((long) merged.length);
        save(sf);
        return sf;
    }

    @SneakyThrows
    public byte[] download(Long fileId) {
        SysFile sf = getById(fileId);
        InputStream is = minioClient.getObject(GetObjectArgs.builder()
                .bucket(getBucket(sf.getPlatform())).object(sf.getFilePath()).build());
        return IoUtil.readBytes(is);
    }

    @SneakyThrows
    public void delete(Long fileId) {
        SysFile sf = getById(fileId);
        minioClient.removeObject(RemoveObjectArgs.builder()
                .bucket(getBucket(sf.getPlatform())).object(sf.getFilePath()).build());
        removeById(fileId);
    }

    private String getBucket(String platform) {
        switch (platform.toUpperCase()) {
            case "CODE": return minioProps.getBuckets().getCode();
            case "VIDEO": return minioProps.getBuckets().getVideo();
            case "CERT": return minioProps.getBuckets().getCert();
            case "WEBSITE": return minioProps.getBuckets().getWebsite();
            default: return minioProps.getBuckets().getFiles();
        }
    }

    private String mapFileType(String ext) {
        ext = ext.toLowerCase();
        if (ext.matches("\\.(jpg|jpeg|png|gif|bmp|webp)")) return "IMAGE";
        if (ext.matches("\\.(mp4|avi|mov|flv|mkv|wmv)")) return "VIDEO";
        if (ext.matches("\\.(pdf|doc|docx|xls|xlsx|ppt|pptx|txt)")) return "DOCUMENT";
        return "OTHER";
    }
}
