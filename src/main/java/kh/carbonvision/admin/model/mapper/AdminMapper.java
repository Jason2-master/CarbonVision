package kh.carbonvision.admin.model.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import kh.carbonvision.admin.model.dto.PendingBillDto;
import kh.carbonvision.admin.model.dto.PendingReportDto;

@Mapper
public interface AdminMapper {
    int selectPendingBillCount();

    List<PendingBillDto> selectPendingBillList();

    int selectPendingReportCount();

    List<PendingReportDto> selectPendingReportList();
}