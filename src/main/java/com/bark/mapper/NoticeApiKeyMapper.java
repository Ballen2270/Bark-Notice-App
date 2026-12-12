package com.bark.mapper;

import com.bark.domain.NoticeApiKey;
import org.apache.ibatis.annotations.*;

import java.util.Date;
import java.util.List;

/**
 * 通知接口 API Key Mapper
 */
@Mapper
public interface NoticeApiKeyMapper {

    @Insert("INSERT INTO notice_api_key (user_id, name, key_prefix, key_hash, status, expires_at) " +
            "VALUES (#{userId}, #{name}, #{keyPrefix}, #{keyHash}, #{status}, #{expiresAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(NoticeApiKey apiKey);

    @Select("SELECT id, user_id, name, key_prefix, key_hash, status, expires_at, last_used_at, last_used_ip, created_time, updated_time " +
            "FROM notice_api_key WHERE user_id = #{userId} ORDER BY created_time DESC, id DESC")
    List<NoticeApiKey> findByUserId(@Param("userId") Long userId);

    @Select("SELECT id, user_id, name, key_prefix, key_hash, status, expires_at, last_used_at, last_used_ip, created_time, updated_time " +
            "FROM notice_api_key WHERE key_hash = #{keyHash} LIMIT 1")
    NoticeApiKey findByKeyHash(@Param("keyHash") String keyHash);

    @Select("SELECT id, user_id, name, key_prefix, key_hash, status, expires_at, last_used_at, last_used_ip, created_time, updated_time " +
            "FROM notice_api_key WHERE id = #{id} AND user_id = #{userId} LIMIT 1")
    NoticeApiKey findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Update("UPDATE notice_api_key SET status = #{status} WHERE id = #{id} AND user_id = #{userId}")
    int updateStatusByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId, @Param("status") String status);

    @Update("UPDATE notice_api_key SET last_used_at = #{lastUsedAt}, last_used_ip = #{lastUsedIp} WHERE id = #{id}")
    int updateLastUsed(@Param("id") Long id, @Param("lastUsedAt") Date lastUsedAt, @Param("lastUsedIp") String lastUsedIp);

    @Delete("DELETE FROM notice_api_key WHERE id = #{id} AND user_id = #{userId}")
    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
