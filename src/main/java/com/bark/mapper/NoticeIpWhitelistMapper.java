package com.bark.mapper;

import com.bark.domain.NoticeIpWhitelist;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 通知接口 IP 白名单 Mapper
 */
@Mapper
public interface NoticeIpWhitelistMapper {

    @Insert("INSERT INTO notice_ip_whitelist (cidr, remark, status, created_by) " +
            "VALUES (#{cidr}, #{remark}, #{status}, #{createdBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(NoticeIpWhitelist whitelist);

    @Select("SELECT id, cidr, remark, status, created_by, created_time, updated_time " +
            "FROM notice_ip_whitelist ORDER BY created_time DESC, id DESC")
    List<NoticeIpWhitelist> findAll();

    @Select("SELECT id, cidr, remark, status, created_by, created_time, updated_time " +
            "FROM notice_ip_whitelist WHERE status = 'ACTIVE'")
    List<NoticeIpWhitelist> findAllActive();

    @Select("SELECT id, cidr, remark, status, created_by, created_time, updated_time " +
            "FROM notice_ip_whitelist WHERE id = #{id} LIMIT 1")
    NoticeIpWhitelist findById(@Param("id") Long id);

    @Select("SELECT id, cidr, remark, status, created_by, created_time, updated_time " +
            "FROM notice_ip_whitelist WHERE cidr = #{cidr} LIMIT 1")
    NoticeIpWhitelist findByCidr(@Param("cidr") String cidr);

    @Update("UPDATE notice_ip_whitelist SET cidr = #{cidr}, remark = #{remark}, status = #{status} WHERE id = #{id}")
    int update(NoticeIpWhitelist whitelist);

    @Delete("DELETE FROM notice_ip_whitelist WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
