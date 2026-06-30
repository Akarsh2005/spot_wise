package com.spotwise.booking.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class ExtraCostRequest {

    @NotNull(message = "Hours worked is required")
    private Double hoursWorked;

    @NotEmpty(message = "Extras list cannot be empty")
    private List<ExtraItem> extras;

    public ExtraCostRequest() {}

    public Double getHoursWorked() { return hoursWorked; }
    public void setHoursWorked(Double hoursWorked) { this.hoursWorked = hoursWorked; }

    public List<ExtraItem> getExtras() { return extras; }
    public void setExtras(List<ExtraItem> extras) { this.extras = extras; }

    public static class ExtraItem {
        @NotNull(message = "Extra name is required")
        private String name;

        @NotNull(message = "Extra price is required")
        private Double price;

        public ExtraItem() {}

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public Double getPrice() { return price; }
        public void setPrice(Double price) { this.price = price; }
    }
}
