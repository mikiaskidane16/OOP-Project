public class Organizer extends User {
    private String clubOrOffice;

    public Organizer(String userId, String name, String email, String clubOrOffice) {
        super(userId, name, email);
        this.clubOrOffice = clubOrOffice;
    }

    public String getClubOrOffice() { return clubOrOffice; }

    @Override
    public String getRole() { return "ORGANIZER"; }
}