package com.cropbridge.dto;

import com.cropbridge.entity.VehicleType;

/** Query parameters of the net-profit comparison page. */
public class CompareRequest {

    private Long cropId;
    private Double quantity;
    private VehicleType vehicle = VehicleType.PICKUP;
    private String district;
    private Double latitude;
    private Double longitude;
    private Integer maxDistance = 200;

    public Long getCropId() { return cropId; }
    public void setCropId(Long cropId) { this.cropId = cropId; }
    public Double getQuantity() { return quantity; }
    public void setQuantity(Double quantity) { this.quantity = quantity; }
    public VehicleType getVehicle() { return vehicle; }
    public void setVehicle(VehicleType vehicle) { this.vehicle = vehicle; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public Integer getMaxDistance() { return maxDistance; }
    public void setMaxDistance(Integer maxDistance) { this.maxDistance = maxDistance; }
}
