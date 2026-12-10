package kh.carbonvision.rsbp.dto;

import java.util.Date;
import lombok.Data;

@Data
public class HomeHygrometerDto {
    private Long measurementNo;
    private Long memberNo;
    private Double temp;
    private Double humidity;
    private Date measurementTime;
    
    private Integer slotIndex;
}