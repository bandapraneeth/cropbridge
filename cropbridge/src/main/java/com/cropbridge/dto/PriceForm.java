package com.cropbridge.dto;

import com.cropbridge.entity.DemandLevel;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PriceForm {

    @NotNull(message = "Choose a market")
    private Long marketId;

    @NotNull(message = "Choose a crop")
    private Long cropId;

    @NotNull(message = "Enter the price per quintal")
    @DecimalMin(value = "1.0", message = "Price must be at least 1")
    @DecimalMax(value = "1000000.0", message = "Price looks too high")
    private BigDecimal pricePerQuintal;

    @NotNull(message = "Choose the demand level")
    private DemandLevel demandLevel = DemandLevel.MEDIUM;

    @NotNull(message = "Choose the price date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate priceDate = LocalDate.now();

    public Long getMarketId() { return marketId; }
    public void setMarketId(Long marketId) { this.marketId = marketId; }
    public Long getCropId() { return cropId; }
    public void setCropId(Long cropId) { this.cropId = cropId; }
    public BigDecimal getPricePerQuintal() { return pricePerQuintal; }
    public void setPricePerQuintal(BigDecimal pricePerQuintal) { this.pricePerQuintal = pricePerQuintal; }
    public DemandLevel getDemandLevel() { return demandLevel; }
    public void setDemandLevel(DemandLevel demandLevel) { this.demandLevel = demandLevel; }
    public LocalDate getPriceDate() { return priceDate; }
    public void setPriceDate(LocalDate priceDate) { this.priceDate = priceDate; }
}
