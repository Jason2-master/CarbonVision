package kh.carbonvision.member.model.dto;

public class EnergyUsageDto {
    private String usageYm;
    private int energyTypeNo;
    private Double usageAmount;

    public EnergyUsageDto() {}

    public String getUsageYm() {
        return usageYm;
    }

    public void setUsageYm(String usageYm) {
        this.usageYm = usageYm;
    }

    public int getEnergyTypeNo() {
        return energyTypeNo;
    }

    public void setEnergyTypeNo(int energyTypeNo) {
        this.energyTypeNo = energyTypeNo;
    }

    public Double getUsageAmount() {
        return usageAmount;
    }

    public void setUsageAmount(Double usageAmount) {
        this.usageAmount = usageAmount;
    }
}