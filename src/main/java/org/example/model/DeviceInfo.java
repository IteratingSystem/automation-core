package org.example.model;

public class DeviceInfo {
    private String serialNumber;
    private String status;
    private String model;
    private String product;
    private int width;
    private int height;

    public DeviceInfo(String serialNumber, String status) {
        this.serialNumber = serialNumber;
        this.status = status;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    @Override
    public String toString() {
        return "DeviceInfo{" +
                "serialNumber='" + serialNumber + '\'' +
                ", status='" + status + '\'' +
                ", model='" + model + '\'' +
                ", width=" + width +
                ", height=" + height +
                '}';
    }
}
