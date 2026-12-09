package kh.carbonvision.admin.model.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import kh.carbonvision.admin.model.dto.PendingBillDto;
import kh.carbonvision.admin.model.dto.PendingReportDto;
import kh.carbonvision.member.model.vo.Member;

@Mapper
public interface AdminMapper {
    int selectPendingBillCount();

    List<PendingBillDto> selectPendingBillList();

    int selectPendingReportCount();

    List<PendingReportDto> selectPendingReportList();
    
    int selectAdminMemberCount(
            @Param("role") String role,
            @Param("status") String status,
            @Param("keyword") String keyword);

    List<Member> selectAdminMemberList(
            @Param("role") String role,
            @Param("status") String status,
            @Param("keyword") String keyword,
            @Param("sort") String sort,
            @Param("startRow") int startRow,
            @Param("endRow") int endRow);

    String selectMemberStatusByNo(int memberNo);

    int updateMemberRole(
            @Param("memberNo") int memberNo,
            @Param("memberRole") String memberRole);

    int updateMemberStatus(
            @Param("memberNo") int memberNo,
            @Param("memberStatus") String memberStatus);
}