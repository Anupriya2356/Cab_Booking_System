public class Booking {
    int booking_id;
    Ride ride;
    User user;
    int total_seat;
    double total_fare;

    public Booking(int booking_id, Ride ride, User user, int total_seat, double total_fare) {
        this.booking_id = booking_id;
        this.ride = ride;
        this.user = user;
        this.total_seat = total_seat;
        this.total_fare = total_fare;
    }

    @Override
    public String toString() {
        return "Booking{" +
                "booking_id=" + booking_id +
                ", ride=" + ride +
                ", user=" + user +
                ", total_seat=" + total_seat +
                ", total_fare=" + total_fare +
                '}';
    }
}
