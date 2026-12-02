public abstract class Person {
    private String name;
    private String contact;
    private String address;

    public Person(String name, String contact, String address) {
        this.name = name;
        this.contact = contact;
        this.address = address;
    }

    public String getName() { return name; }
    public String getContact() { return contact; }
    public String getAddress() { return address; }

    public abstract String getDetails();
}

class Renter extends Person {
    private String licenseNo;

    public Renter(String name, String contact, String address, String licenseNo) {
        super(name, contact, address);
        this.licenseNo = licenseNo;
    }

    public String getLicenseNo() { return licenseNo; }

    @Override
    public String getDetails() {
        return "Name: " + getName()
                + "\nContact No.: " + getContact()
                + "\nAddress: " + getAddress()
                + "\nLicense No.: " + licenseNo;
    }
}